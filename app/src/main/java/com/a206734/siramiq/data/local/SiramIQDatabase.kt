package com.a206734.siramiq.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Project 2 · 支柱 1（Room）第 3 步：DATABASE。
 *
 * 这个类持有 SQLite 文件。文件在
 *   /data/data/com.a206734.siramiq/databases/siramiq_p2.db
 * 也就是**磁盘上、进程之外**。App 被杀掉、手机重启，行还在 ——
 * 这正是「offline accessible」和 Project 1「进程一死就回到 seed」的区别。
 *
 * ⭐ 为什么库名是 siramiq_p2.db 而不是沿用 Lab 5 的 siramiq.db？
 *    Project 2 是独立提交物，可以和 Lab 5 装在同一台手机上（applicationId 相同）。
 *    如果沿用同名文件，旧库是 version 1 且没有 app_settings 表，
 *    新版打开就会撞上「no such table」。换一个文件名 = 旧库原样留着、
 *    新库从空开始，两边互不干扰，也不需要写迁移。
 *    真实产品里升级要写 Migration；这里是**故意的取舍**，讲的时候要说清楚。
 *
 * INSTANCE 是双重检查的单例：建库要打开文件、生成 DAO，
 * 全 App 共用一个实例。
 */
@Database(
    entities = [IrrigationEntryEntity::class, SettingsEntity::class],
    version = 1,
    exportSchema = false
)
abstract class SiramIQDatabase : RoomDatabase() {

    abstract fun entryDao(): IrrigationEntryDao

    abstract fun settingsDao(): SettingsDao

    companion object {
        @Volatile
        private var INSTANCE: SiramIQDatabase? = null

        fun get(context: Context): SiramIQDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SiramIQDatabase::class.java,
                    "siramiq_p2.db"
                ).build().also { INSTANCE = it }
            }
    }
}
