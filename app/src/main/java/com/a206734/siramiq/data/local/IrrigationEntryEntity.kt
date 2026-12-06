package com.a206734.siramiq.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.a206734.siramiq.data.IrrigationEntry

/**
 * Project 2 · 支柱 1（Room）第 1 步：ENTITY。
 *
 * 一个 @Entity 就是一张表。构造函数里每个属性 = 一列，所以这个类就是：
 *
 *   CREATE TABLE irrigation_entries (
 *       id TEXT NOT NULL PRIMARY KEY,
 *       plotName TEXT NOT NULL,
 *       millilitres INTEGER NOT NULL,
 *       note TEXT NOT NULL,
 *       loggedAt TEXT NOT NULL,
 *       createdAt INTEGER NOT NULL,
 *       latitude REAL,
 *       longitude REAL
 *   )
 *
 * `createdAt` 不显示在界面上，只用来 ORDER BY —— 不靠 rowid，
 * 因为 rowid 会因为 REPLACE 而变。
 *
 * `latitude` / `longitude` 是 REAL 且可为 NULL：没取到定位时就是 NULL，
 * 不是 0。这一点在 Live Q&A 里值得主动说，它说明「没有数据」和
 * 「数据是零」是两件事。
 */
@Entity(tableName = "irrigation_entries")
data class IrrigationEntryEntity(
    @PrimaryKey val id: String,
    val plotName: String,
    val millilitres: Int,
    val note: String,
    val loggedAt: String,
    val createdAt: Long,
    val latitude: Double? = null,
    val longitude: Double? = null
)

/** 表行 -> 界面模型（把 Room 的类型挡在 Compose 外面）。 */
fun IrrigationEntryEntity.toDomain(): IrrigationEntry = IrrigationEntry(
    id = id,
    plotName = plotName,
    millilitres = millilitres,
    note = note,
    loggedAt = loggedAt,
    latitude = latitude,
    longitude = longitude
)

/** 界面模型 -> 表行。 */
fun IrrigationEntry.toEntity(createdAt: Long = System.currentTimeMillis()): IrrigationEntryEntity =
    IrrigationEntryEntity(
        id = id,
        plotName = plotName,
        millilitres = millilitres,
        note = note,
        loggedAt = loggedAt,
        createdAt = createdAt,
        latitude = latitude,
        longitude = longitude
    )
