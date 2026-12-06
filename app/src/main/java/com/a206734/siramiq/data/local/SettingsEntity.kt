package com.a206734.siramiq.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Project 2 · 支柱 1 的第二个表：单行设置。
 *
 * 为什么要给「一个数字」建一张表？
 *   周目标（Weekly goal）在 Project 1 里只活在 ViewModel 里，App 一关就
 *   回到 190 L。Project 2 的要求是「personal user data permanently on the
 *   device」，目标就是用户自己的数据 —— 所以它必须落盘。
 *
 *   id 固定为 0，永远只有一行：这是「单例表」的常见写法（也叫 singleton row）。
 *   用 REPLACE 写入，没有就插、有就覆盖，调用方不用判断存在与否。
 *
 * 顺带把「上一次定位到的地块坐标」也存进来：没开权限或者没信号时，
 * 天气屏还能用上一次的坐标，而不是一片空白。
 */
@Entity(tableName = "app_settings")
data class SettingsEntity(
    @PrimaryKey val id: Int = SINGLETON_ID,
    val goalLitres: Double = 190.0,
    val farmLatitude: Double? = null,
    val farmLongitude: Double? = null
) {
    companion object {
        const val SINGLETON_ID = 0
    }
}

@Dao
interface SettingsDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(settings: SettingsEntity)

    @Query("SELECT * FROM app_settings WHERE id = 0 LIMIT 1")
    fun observe(): Flow<SettingsEntity?>

    @Query("SELECT * FROM app_settings WHERE id = 0 LIMIT 1")
    suspend fun read(): SettingsEntity?
}
