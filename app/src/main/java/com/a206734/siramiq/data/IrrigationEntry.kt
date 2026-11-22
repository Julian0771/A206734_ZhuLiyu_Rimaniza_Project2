package com.a206734.siramiq.data

// ╔══════════════════════════════════════════════════════════════╗
//  PROJECT 1 · Part 3 —— DATA MODEL
//
//  一个 data class 描述「一条浇水记录」，另一个描述「一块地的合计」。
//  两个都在这一层，因为它们都是「数据长什么样」，和界面无关。
//
//  ⭐ 讲师 Live Q&A 很可能从这里开始问，答案都写在下面：
//
//    Q: 「你的 data class 有几个字段？为什么是这几个？」
//    -> IrrigationEntry 5 个：id 给导航当参数，plotName + millilitres
//       是业务核心，note 和 loggedAt 是展示用。
//
//    Q: 「为什么用 data class 而不是普通 class？」
//    -> data class 自动生成 equals / hashCode / copy。Compose 判断
//       「数据变没变、要不要重绘」靠的是 equals；普通 class 比内存
//       地址，永远不相等，界面就不会刷新。
//
//    Q: 「PlotTotal 为什么不直接存在 ViewModel 里当字段？」
//    -> 它是「算出来的」，不是「存下来的」。存一份就会和 entries
//       不同步 —— 加了记录忘了更新合计，界面就骗人。
//       所以它是 val + get()，每次读的时候现场算。
// ╚══════════════════════════════════════════════════════════════╝

data class IrrigationEntry(
    val id: String,
    val plotName: String,
    val millilitres: Int,
    val note: String,
    val loggedAt: String
) {
    /** 界面上统一显示成 "0.25 L" 这种形式。Formatted for the UI. */
    val litresText: String
        get() = String.format(java.util.Locale.US, "%.2f", millilitres / 1000.0)

    companion object {
        /**
         * 三块地 —— 全 App 只在这里定义一次。
         * 表单屏用它做选项，汇总屏用它做分组，两边不会对不上。
         */
        val PLOTS = listOf("Plot A — Paddy", "Plot B — Chilli", "Plot C — Corn")

        /** 新用户打开 App 时的三条初始记录，让列表不是空的。 */
        fun seed(): List<IrrigationEntry> = listOf(
            IrrigationEntry("seed-1", "Plot A — Paddy", 2500, "Morning cycle", "07 Nov · 06:30"),
            IrrigationEntry("seed-2", "Plot B — Chilli", 1800, "Soil was dry", "06 Nov · 18:05"),
            IrrigationEntry("seed-3", "Plot C — Corn", 3200, "After fertiliser", "06 Nov · 07:10")
        )
    }
}

/**
 * 一块地的合计 —— 由 ViewModel 现场算出来，不单独保存。
 *
 * @param millilitres 这块地一共浇了多少毫升
 * @param entries     这块地记了几笔
 * @param share       占总记录水量的比例，0f..1f，画条形图用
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
