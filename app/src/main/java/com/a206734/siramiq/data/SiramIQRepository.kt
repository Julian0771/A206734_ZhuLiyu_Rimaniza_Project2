package com.a206734.siramiq.data

import com.a206734.siramiq.data.local.IrrigationEntryDao
import com.a206734.siramiq.data.local.SettingsDao
import com.a206734.siramiq.data.local.SettingsEntity
import com.a206734.siramiq.data.local.toDomain
import com.a206734.siramiq.data.local.toEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Project 2 · 支柱 1 第 4 步：REPOSITORY（仓库层）。
 *
 *   ViewModel  <--  本类  -->  DAO  -->  SQLite
 *
 * 分工：
 *   - ViewModel 不该知道 SQLite 存在；
 *   - DAO 不该知道界面想要什么形状；
 *   - 转换（Entity <-> 界面模型）和「首次启动铺种子数据」都放在这里。
 *
 * 这一层就是 Live Q&A 里被问「你的数据从哪来到哪去」时的标准答案图。
 */
class SiramIQRepository(
    private val entryDao: IrrigationEntryDao,
    private val settingsDao: SettingsDao
) {

    /** 全 App 共用一条数据流：任何一次写入，Room 都会重推一份新列表。 */
    val entries: Flow<List<IrrigationEntry>> =
        entryDao.observeAll().map { rows -> rows.map { it.toDomain() } }

    /** 单行设置。没写过时会是 null，ViewModel 负责补默认值。 */
    val settings: Flow<SettingsEntity?> = settingsDao.observe()

    fun observeEntry(id: String): Flow<IrrigationEntry?> =
        entryDao.observeById(id).map { row -> row?.toDomain() }

    suspend fun add(entry: IrrigationEntry) = entryDao.insert(entry.toEntity())

    suspend fun delete(id: String) {
        entryDao.deleteById(id)
    }

    suspend fun setGoal(litres: Double) {
        val current = settingsDao.read() ?: SettingsEntity()
        settingsDao.save(current.copy(goalLitres = litres))
    }

    /** 存「上一次定位到的地块坐标」，天气屏在没有新定位时用它兜底。 */
    suspend fun saveFarmLocation(latitude: Double, longitude: Double) {
        val current = settingsDao.read() ?: SettingsEntity()
        settingsDao.save(current.copy(farmLatitude = latitude, farmLongitude = longitude))
    }

    /**
     * 首次启动才有作用：表空了才铺三条示例，否则什么都不做。
     * 判断依据是 SQLite 里的行数，不是内存里的布尔值 ——
     * 所以「装完→关掉→再打开」也不会重复插入。
     */
    suspend fun seedIfEmpty() {
        if (entryDao.count() > 0) return
        val now = System.currentTimeMillis()
        entryDao.insertAll(
            IrrigationEntry.seed().mapIndexed { index, entry ->
                entry.toEntity(createdAt = now - index)
            }
        )
    }
}
