package com.a206734.siramiq.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Project 2 · 支柱 1（Room）第 2 步：DAO。
 *
 * 全 App 只有这里允许写 SQL。Room 在编译期（KSP）读这些注解，
 * 生成实现类，包括每条 @Query 背后的 SQLite 语句 —— 写错了
 * 是**编译期**报错，不是运行时崩。
 *
 * 返回类型的分工：
 *   suspend fun   -> 一次性写入，Room 自己在 IO 线程池上跑
 *   Flow<...>     -> 数据流。表一变，Room 重跑查询并推一个新列表，
 *                    界面不用轮询，也不用手动刷新
 */
@Dao
interface IrrigationEntryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: IrrigationEntryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<IrrigationEntryEntity>)

    /** 最新在前 —— 历史屏就靠这一条。 */
    @Query("SELECT * FROM irrigation_entries ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<IrrigationEntryEntity>>

    /** 详情屏拿到路由里的 id 后，用这个取那一条。 */
    @Query("SELECT * FROM irrigation_entries WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<IrrigationEntryEntity?>

    @Query("SELECT COUNT(*) FROM irrigation_entries")
    suspend fun count(): Int

    @Query("DELETE FROM irrigation_entries WHERE id = :id")
    suspend fun deleteById(id: String): Int

    @Delete
    suspend fun delete(entry: IrrigationEntryEntity)
}
