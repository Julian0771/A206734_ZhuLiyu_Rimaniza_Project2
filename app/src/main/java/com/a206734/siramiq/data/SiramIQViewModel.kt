package com.a206734.siramiq.data

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.a206734.siramiq.data.location.LocationProvider
import com.a206734.siramiq.data.local.SiramIQDatabase
import com.a206734.siramiq.data.remote.CommunityPost
import com.a206734.siramiq.data.remote.CommunityRepository
import com.a206734.siramiq.data.remote.DailyRain
import com.a206734.siramiq.data.remote.IrrigationAdvice
import com.a206734.siramiq.data.remote.RainVerdict
import com.a206734.siramiq.data.remote.WeatherRepository
import com.a206734.siramiq.data.remote.buildAdvice
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ╔══════════════════════════════════════════════════════════════╗
//  PROJECT 2 · VIEWMODEL —— 四个支柱在这里汇合
//
//  Project 1 的 ViewModel 只持有一份内存列表；Project 2 的它变成
//  「四个来源的汇合点」：
//
//     Room（本地）      repository.entries   -> entries
//    Open-Meteo（网络） WeatherRepository    -> weatherDays / advice
//    Firestore（云端）  CommunityRepository  -> communityPosts
//    GPS（硬件）        LocationProvider     -> latitude / longitude
//
//  ⭐ Live Q&A 高频问题与答案：
//
//    Q「现在数据到底听谁的？」
//    -> 单一数据源（single source of truth）是 Room。界面不自己存
//       列表，只显示 ViewModel 从 DAO 的 Flow 收下来的那一份。
//       写入也是先写库，再由库推回来 —— 界面永远显示「库里有什么」。
//
//    Q「为什么 collect 要放在 viewModelScope？」
//    -> 页面销毁时 viewModelScope 自动取消，Flow 收集停止，
//       DAO 的游标和 Firestore 的监听一起释放，不会泄漏。
//
//    Q「网络失败为什么不让 App 崩？」
//    -> 外部输入（网络、定位、云端）默认认为会失败。
//       每一路都有 loading / error / empty 三个状态。
//
//    Q「现场改一个数字」→ 改 goalLitres 初值或 buildAdvice 的阈值，
//       首页百分比 / 天气建议立刻变。
// ╚══════════════════════════════════════════════════════════════╝

class SiramIQViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: SiramIQRepository
    private val weatherRepository = WeatherRepository()
    private val communityRepository: CommunityRepository
    private val locationProvider: LocationProvider

    // ============================================================
    //  ① Room：本地记录
    // ============================================================
    var entries by mutableStateOf<List<IrrigationEntry>>(emptyList())
        private set

    // ============================================================
    //  ② 表单草稿（含本次拿到的坐标）
    // ============================================================
    var draftPlot by mutableStateOf(IrrigationEntry.PLOTS.first())
        private set
    var draftAmount by mutableStateOf("")
        private set
    var draftNote by mutableStateOf("")
        private set
    var draftError by mutableStateOf<String?>(null)
        private set

    var draftLatitude by mutableStateOf<Double?>(null)
        private set
    var draftLongitude by mutableStateOf<Double?>(null)
        private set
    var draftLocating by mutableStateOf(false)
        private set

    // ============================================================
    //  ③ 周目标（存 Room 的单行设置表）
    // ============================================================
    var goalLitres by mutableStateOf(190.0)
        private set

    // ============================================================
    //  ④ 天气（支柱 2 + 4 的交点）
    // ============================================================
    var weatherDays by mutableStateOf<List<DailyRain>>(emptyList())
        private set
    var weatherAdvice by mutableStateOf<IrrigationAdvice?>(null)
        private set
    var weatherLoading by mutableStateOf(false)
        private set
    var weatherError by mutableStateOf<String?>(null)
        private set
    var weatherCoordsText by mutableStateOf("")
        private set
    var weatherUpdatedText by mutableStateOf("")
        private set

    /** 上一次定位到的地块坐标（来自 Room 的 settings 表）。 */
    var farmLatitude by mutableStateOf<Double?>(null)
        private set
    var farmLongitude by mutableStateOf<Double?>(null)
        private set

    // ============================================================
    //  ⑤ 社区水源墙（支柱 3）
    // ============================================================
    var communityConfigured by mutableStateOf(false)
        private set
    var communityPosts by mutableStateOf<List<CommunityPost>>(emptyList())
        private set
    var communityLoading by mutableStateOf(true)
        private set
    var communityError by mutableStateOf<String?>(null)
        private set
    var communityPublishing by mutableStateOf(false)
        private set
    var communityNotice by mutableStateOf<String?>(null)
        private set

    private var communityJob: Job? = null
    private var weatherAutoLoaded = false

    // ============================================================
    //  登录（仍是本地演示校验，没有后端）
    // ============================================================
    var isLoggedIn by mutableStateOf(false)
        private set
    var loginError by mutableStateOf<String?>(null)
        private set

    // ============================================================
    init {
        val database = SiramIQDatabase.get(application)
        repository = SiramIQRepository(database.entryDao(), database.settingsDao())
        communityRepository = CommunityRepository(application)
        locationProvider = LocationProvider(application)

        // ---- 先铺种子，再开始听 Room。顺序很重要：
        //      先听会导致「空列表闪一下」，先铺会重复插入。 ----
        viewModelScope.launch {
            repository.seedIfEmpty()
            repository.entries.collect { rows -> entries = rows }
        }

        viewModelScope.launch {
            repository.settings.collect { settings ->
                if (settings != null) {
                    goalLitres = settings.goalLitres
                    farmLatitude = settings.farmLatitude
                    farmLongitude = settings.farmLongitude
                    // 有上次的坐标就先拉一次天气，进天气屏时不用白等
                    if (!weatherAutoLoaded &&
                        settings.farmLatitude != null &&
                        settings.farmLongitude != null
                    ) {
                        weatherAutoLoaded = true
                        fetchWeather(settings.farmLatitude, settings.farmLongitude)
                    }
                }
            }
        }

        communityConfigured = communityRepository.isConfigured
        if (communityConfigured) observeCommunity()
        else communityLoading = false
    }

    // ============================================================
    //  派生值 —— 全部现场算，不存字段
    // ============================================================

    val loggedMl: Int get() = entries.sumOf { it.millilitres }

    val weekTotalMl: Int get() = loggedMl

    val weekTotalLitresText: String
        get() = String.format(Locale.US, "%.2f", weekTotalMl / 1000.0)

    val loggedLitresText: String
        get() = String.format(Locale.US, "%.2f", loggedMl / 1000.0)

    val goalText: String get() = String.format(Locale.US, "%.0f", goalLitres)

    val goalPercent: Int
        get() = ((weekTotalMl / 1000.0) / goalLitres * 100).toInt().coerceIn(0, 100)

    val goalProgress: Float
        get() = (weekTotalMl / 1000.0 / goalLitres).toFloat().coerceIn(0f, 1f)

    val remainingLitresText: String
        get() = String.format(
            Locale.US, "%.1f",
            ((goalLitres - weekTotalMl / 1000.0).coerceAtLeast(0.0))
        )

    val entryCount: Int get() = entries.size

    val averageLitresText: String
        get() = if (entries.isEmpty()) "0.00"
        else String.format(Locale.US, "%.2f", loggedMl / 1000.0 / entries.size)

    val perPlotTotals: List<PlotTotal>
        get() {
            val total = loggedMl.coerceAtLeast(1)
            return IrrigationEntry.PLOTS.map { plot ->
                val mine = entries.filter { it.plotName == plot }
                val ml = mine.sumOf { it.millilitres }
                PlotTotal(
                    plotName = plot,
                    millilitres = ml,
                    entries = mine.size,
                    share = ml.toFloat() / total
                )
            }
        }

    val heaviestPlot: PlotTotal?
        get() = perPlotTotals.filter { it.millilitres > 0 }.maxByOrNull { it.millilitres }

    val topPlotLabel: String
        get() = heaviestPlot?.plotName?.substringBefore(" —") ?: "—"

    /** 首页天气小卡用的一行摘要。 */
    val weatherHeadline: String
        get() = weatherAdvice?.headline ?: "Tap to check rain"

    // ============================================================
    //  表单
    // ============================================================

    fun setPlot(plot: String) {
        draftPlot = plot
        draftError = null
    }

    fun setAmount(text: String) {
        if (text.length <= 6 && text.all { it.isDigit() }) {
            draftAmount = text
            draftError = null
        }
    }

    fun setNote(text: String) {
        if (text.length <= 60) draftNote = text
    }

    fun setGoal(litres: Double) {
        val clamped = (Math.round(litres * 10) / 10.0).coerceIn(50.0, 500.0)
        goalLitres = clamped
        viewModelScope.launch { repository.setGoal(clamped) }
    }

    /** 表单屏的「Tag this entry with my location」按钮。 */
    fun tagDraftWithLocation() {
        draftLocating = true
        viewModelScope.launch {
            val location = locationProvider.current()
            if (location != null) {
                draftLatitude = location.latitude
                draftLongitude = location.longitude
                repository.saveFarmLocation(location.latitude, location.longitude)
            }
            draftLocating = false
        }
    }

    fun clearDraftLocation() {
        draftLatitude = null
        draftLongitude = null
    }

    fun saveDraft(): String? {
        val ml = draftAmount.toIntOrNull()
        if (ml == null || ml <= 0) {
            draftError = "Type a number of millilitres first."
            return null
        }
        val id = "entry-" + System.currentTimeMillis()
        val time = SimpleDateFormat("dd MMM · HH:mm", Locale.US).format(Date())
        val entry = IrrigationEntry(
            id = id,
            plotName = draftPlot,
            millilitres = ml,
            note = draftNote.ifBlank { "No note" },
            loggedAt = time,
            latitude = draftLatitude,
            longitude = draftLongitude
        )
        // 先写库，界面等 Room 推回来 —— 不在内存里加一份「影子列表」。
        viewModelScope.launch { repository.add(entry) }
        resetDraft()
        return id
    }

    fun deleteEntry(id: String): Boolean {
        val exists = entries.any { it.id == id }
        if (exists) viewModelScope.launch { repository.delete(id) }
        return exists
    }

    fun resetDraft() {
        draftPlot = IrrigationEntry.PLOTS.first()
        draftAmount = ""
        draftNote = ""
        draftError = null
        draftLatitude = null
        draftLongitude = null
    }

    fun entryById(id: String): IrrigationEntry? = entries.firstOrNull { it.id == id }

    // ============================================================
    //  天气
    // ============================================================

    /**
     * 天气屏的刷新入口：先要 GPS，再拿坐标去查天气。
     * 定位失败时退回 Room 里存的上次坐标；两个都没有才报错。
     */
    fun refreshWeather() {
        if (weatherLoading) return
        weatherLoading = true
        weatherError = null

        viewModelScope.launch {
            val location = locationProvider.current()
            if (location != null) {
                repository.saveFarmLocation(location.latitude, location.longitude)
                fetchWeather(location.latitude, location.longitude)
            } else {
                val lat = farmLatitude
                val lon = farmLongitude
                if (lat != null && lon != null) {
                    fetchWeather(lat, lon)
                } else {
                    weatherLoading = false
                    weatherError =
                        "No location yet. Allow location access, then tap refresh again."
                }
            }
        }
    }

    private suspend fun fetchWeather(latitude: Double, longitude: Double) {
        weatherLoading = true
        weatherError = null
        try {
            val days = weatherRepository.forecast(latitude, longitude)
            weatherDays = days
            weatherAdvice = if (days.isEmpty()) {
                IrrigationAdvice(
                    RainVerdict.UNKNOWN,
                    "No forecast returned",
                    "The API answered but sent no daily values. Try refresh."
                )
            } else {
                buildAdvice(days)
            }
            weatherCoordsText = String.format(Locale.US, "%.4f, %.4f", latitude, longitude)
            weatherUpdatedText =
                SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        } catch (t: Throwable) {
            weatherError = "Could not reach Open-Meteo: ${t.message ?: t::class.simpleName}"
        } finally {
            weatherLoading = false
        }
    }

    // ============================================================
    //  社区（Firestore）
    // ============================================================

    fun observeCommunity() {
        if (!communityConfigured) {
            communityLoading = false
            return
        }
        if (communityJob?.isActive == true) return
        communityJob = viewModelScope.launch {
            communityLoading = true
            try {
                communityRepository.observePosts().collect { posts ->
                    communityPosts = posts
                    communityError = null
                    communityLoading = false
                }
            } catch (t: Throwable) {
                communityError = t.message ?: "Firestore listener failed"
                communityLoading = false
            }
        }
    }

    /**
     * 发一条社区上报。坐标在发布时现取 —— 这样「漏在哪块地」
     * 是真的地理坐标，而不是一句文字描述。
     */
    fun publishCommunityPost(kind: String, millilitres: Int, message: String) {
        if (!communityConfigured || communityPublishing) return
        communityPublishing = true
        communityNotice = null

        viewModelScope.launch {
            try {
                val location = locationProvider.current()
                communityRepository.publish(
                    CommunityPost(
                        author = "A206734",
                        kind = kind,
                        millilitres = millilitres,
                        message = message.trim(),
                        latitude = location?.latitude ?: farmLatitude,
                        longitude = location?.longitude ?: farmLongitude
                    )
                )
                communityNotice = "Posted to the community wall."
            } catch (t: Throwable) {
                communityError = t.message ?: "Publish failed"
            } finally {
                communityPublishing = false
            }
        }
    }

    fun clearCommunityNotice() {
        communityNotice = null
        communityError = null
    }

    // ============================================================
    //  登录
    // ============================================================

    fun login(username: String, password: String): Boolean {
        val ok = username.trim() == "admin" && password == "123456"
        if (ok) {
            isLoggedIn = true
            loginError = null
        } else {
            loginError = "Wrong username or password."
        }
        return ok
    }

    fun logout() {
        isLoggedIn = false
        loginError = null
    }
}
