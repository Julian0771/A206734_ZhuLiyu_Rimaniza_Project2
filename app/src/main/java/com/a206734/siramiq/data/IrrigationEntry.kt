package com.a206734.siramiq.data

// ╔══════════════════════════════════════════════════════════════╗
//  PROJECT 2 · 数据模型（从 Project 1 继承，新增两项 GPS 坐标）
//
//  Project 1 时这个类只活在内存里；Project 2 起它同时是 Room 表的
//  对端模型 —— 真正的持久化在 data/local/ 那一层，这里仍然只描述
//  「一条浇水记录长什么样」，不认识 SQLite，也不认识 Firebase。
//
//  ⭐ Live Q&A 可能问：为什么模型的字段和数据库的字段要分成两个类？
//    -> 表结构会变（加列、改索引），界面需要的形状不一定跟着变。
//       分两个类，中间用 toDomain() / toEntity() 映射，
//       改表就不会把 Compose 一起拽下水。
//
//  ⭐ 新增的 latitude / longitude 是可空的：
//     不是每次浇水都开了定位（权限被拒、室内没信号）。
//     可空 = 诚实地表示「这次没有坐标」，而不是塞一个 0,0 假装有。
// ╚══════════════════════════════════════════════════════════════╝

data class IrrigationEntry(
    val id: String,
    val plotName: String,
    val millilitres: Int,
    val note: String,
    val loggedAt: String,
    /** 录入时手机所在纬度；null 表示这次没取到定位。 */
    val latitude: Double? = null,
    /** 录入时手机所在经度；null 表示这次没取到定位。 */
    val longitude: Double? = null
) {
    /** 界面上统一显示成 "0.25 L" 这种形式。 */
    val litresText: String
        get() = String.format(java.util.Locale.US, "%.2f", millilitres / 1000.0)

    val hasLocation: Boolean
        get() = latitude != null && longitude != null

    /** "3.1234, 101.5678" —— 详情屏和社区卡都用这一种写法。 */
    val coordsText: String
        get() = if (hasLocation) {
            String.format(java.util.Locale.US, "%.4f, %.4f", latitude, longitude)
        } else {
            "No location"
        }

    companion object {
        /** 三块地 —— 全 App 只在这里定义一次。 */
        val PLOTS = listOf("Plot A — Paddy", "Plot B — Chilli", "Plot C — Corn")

        /** 首次启动写进 Room 的三条示例记录（只在表为空时插一次）。 */
        fun seed(): List<IrrigationEntry> = listOf(
            IrrigationEntry("seed-1", "Plot A — Paddy", 42000, "Morning cycle", "07 Nov · 06:30"),
            IrrigationEntry("seed-2", "Plot B — Chilli", 38500, "Soil was dry", "06 Nov · 18:05"),
            IrrigationEntry("seed-3", "Plot C — Corn", 51000, "After fertiliser", "06 Nov · 07:10")
        )
    }
}

/**
 * 一块地的合计 —— 由 ViewModel 现场算出来，不单独存表。
 * 存一份就要在增删记录时同步维护，忘一次界面就骗人。
 */
data class PlotTotal(
    val plotName: String,
    val millilitres: Int,
    val entries: Int,
    val share: Float
) {
    val litresText: String
        get() = String.format(java.util.Locale.US, "%.2f", millilitres / 1000.0)

    val percentText: String
        get() = "${(share * 100).toInt()}%"
}
