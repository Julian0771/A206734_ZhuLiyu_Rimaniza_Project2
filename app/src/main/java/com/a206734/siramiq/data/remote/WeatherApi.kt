package com.a206734.siramiq.data.remote

import com.google.gson.annotations.SerializedName
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

// ╔══════════════════════════════════════════════════════════════╗
//  PROJECT 2 · 支柱 2 —— 从互联网取数据（Retrofit + Open-Meteo）
//
//  为什么是 Open-Meteo？
//    - 完全免费、**不需要 API Key**，作业里把仓库交给讲师跑也不会
//      「Key 过期 / 欠费 / 泄露」；
//    - 返回的正是灌溉决策需要的东西：未来几天的降雨量和降雨概率；
//    - HTTPS + JSON，Retrofit 一行注解就能拉到。
//
//  接口形状（一次请求，4 天日预报）：
//    GET https://api.open-meteo.com/v1/forecast
//        ?latitude=3.12&longitude=101.55
//        &daily=precipitation_sum,precipitation_probability_max
//        &forecast_days=4&timezone=auto
//
//  ⭐ Live Q&A 必问：Retrofit 怎么把一个 URL 变成一个 Kotlin 函数？
//    -> @GET 声明动词和路径，@Query 把参数拼到问号后面，
//       返回类型是 suspend fun，Retrofit 内部用协程适配器在后台线程
//       发请求；GsonConverterFactory 负责 JSON -> data class。
//       主线程一次都没被阻塞。
// ╚══════════════════════════════════════════════════════════════╝

/** Retrofit 只看这个接口，不看实现 —— 实现是运行时用动态代理生成的。 */
interface OpenMeteoApi {

    @GET("v1/forecast")
    suspend fun dailyForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("daily") daily: String = "precipitation_sum,precipitation_probability_max",
        @Query("forecast_days") days: Int = 4,
        @Query("timezone") timezone: String = "auto"
    ): OpenMeteoResponse
}

/**
 * 响应体。
 *
 * ⚠️ 这里每个字段都可空、每个列表都可空，不是偷懒：
 *    Gson 用 Unsafe 造对象、直接写字段，**不走构造函数**，
 *    所以 data class 的默认值在反序列化时不会生效。服务器少给一个字段，
 *    非空类型就会在运行时变成 null，然后在别处炸出 NPE。
 *    可空 + orEmpty() 才是对「外部输入」的正确态度。
 */
data class OpenMeteoResponse(
    val latitude: Double? = null,
    val longitude: Double? = null,
    val timezone: String? = null,
    val daily: DailyBlock? = null
)

data class DailyBlock(
    val time: List<String>? = null,
    @SerializedName("precipitation_sum")
    val precipitationSum: List<Double>? = null,
    @SerializedName("precipitation_probability_max")
    val precipitationProbabilityMax: List<Int>? = null
)

/** 一天的降雨 —— 界面只认识这个，不认识 JSON。 */
data class DailyRain(
    val isoDate: String,
    val label: String,
    val millimetres: Double,
    val probability: Int
) {
    val mmText: String get() = String.format(java.util.Locale.US, "%.1f mm", millimetres)
    val probabilityText: String get() = "$probability%"
}

/**
 * 单例的 Retrofit 客户端。
 *
 * ⭐ 为什么 client 和 retrofit 要 static / object 级？
 *   OkHttpClient 内部有连接池和线程池，每次新建一个等于每次重开一个池，
 *   连接复用就废了。全 App 一个实例才是官方推荐做法。
 */
object WeatherService {

    private val client: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(
            HttpLoggingInterceptor().apply {
                // BASIC 只打「请求行 + 状态码 + 耗时」，够 VSR 里演示
                // 「这一行日志就是刚才那次网络请求」，又不会把整段 JSON 刷满 Logcat。
                level = HttpLoggingInterceptor.Level.BASIC
            }
        )
        // 移动网络比家里的宽带慢得多，10 秒在演示现场很容易「刚好超时」。
        // 20 秒是「用户还愿意等」和「不无限挂起」之间的折中。
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl("https://api.open-meteo.com/")
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val api: OpenMeteoApi = retrofit.create(OpenMeteoApi::class.java)
}
