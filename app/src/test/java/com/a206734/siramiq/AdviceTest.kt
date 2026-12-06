package com.a206734.siramiq

import com.a206734.siramiq.data.remote.DailyRain
import com.a206734.siramiq.data.remote.IrrigationAdvice
import com.a206734.siramiq.data.remote.RainVerdict
import com.a206734.siramiq.data.remote.buildAdvice
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Project 2 · 纯函数测试。
 *
 * `buildAdvice()` 是 App 里唯一「由数据生成一句人话」的地方，
 * 也是天气屏的全部智能所在。把它做成纯函数（输入一组降雨、输出一个建议），
 * 就能在没有模拟器、没有网络的情况下把每条判据钉死 —— 这几个测试
 * 就是那几个阈值的说明书。
 *
 * 跑法：`gradlew test`（不需要设备）。
 */
class AdviceTest {

    private fun day(mm: Double, probability: Int = 50) =
        DailyRain(isoDate = "2026-12-07", label = "d", millimetres = mm, probability = probability)

    private fun verdictOf(vararg millimetres: Double): IrrigationAdvice =
        buildAdvice(millimetres.mapIndexed { index, mm -> day(mm, 40 + index) })

    @Test
    fun emptyForecast_isUnknown() {
        val advice = buildAdvice(emptyList())
        assertEquals(RainVerdict.UNKNOWN, advice.verdict)
        assertEquals("No forecast yet", advice.headline)
    }

    @Test
    fun heavyRainTomorrow_skipsTheCycle() {
        val advice = verdictOf(0.0, 10.0, 0.0, 0.0)
        assertEquals(RainVerdict.SKIP, advice.verdict)
        assertEquals("Skip tomorrow's watering", advice.headline)
        // 10 mm × 10 m² = 100 L，这个数字是从降雨量算出来的，不是写死的
        assertTrue(advice.detail.contains("100 L"))
    }

    @Test
    fun lightRainTomorrow_watersHalf() {
        val advice = verdictOf(0.0, 3.0, 0.0, 0.0)
        assertEquals(RainVerdict.HALF, advice.verdict)
        assertEquals("Water at half rate tomorrow", advice.headline)
    }

    @Test
    fun rainOnlyToday_checksTheSoilFirst() {
        val advice = verdictOf(6.0, 0.0, 0.0, 0.0)
        assertEquals(RainVerdict.HALF, advice.verdict)
        assertEquals("Soil already has water", advice.headline)
    }

    @Test
    fun dryWeek_irrigatesAsPlanned() {
        val advice = verdictOf(0.0, 0.0, 0.3, 0.2)
        assertEquals(RainVerdict.IRRIGATE, advice.verdict)
        assertEquals("No rain in the next four days", advice.headline)
    }

    @Test
    fun thresholdsAreOrderedTomorrowWinsOverToday() {
        // 明天 9 mm、今天 9 mm —— 必须走 SKIP 分支，因为明天的雨才是
        // 决定「今晚要不要开泵」的那一条。
        assertEquals(RainVerdict.SKIP, verdictOf(9.0, 9.0, 0.0, 0.0).verdict)
    }
}
