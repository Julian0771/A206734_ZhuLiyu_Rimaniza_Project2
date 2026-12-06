package com.a206734.siramiq.data.remote

import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Project 2 · 支柱 2 的「业务翻译层」。
 *
 * Retrofit 只负责把 JSON 拿回来；「明天到底该不该浇」不属于网络层，
 * 也不该散落在 Composable 里。放在这里有两个好处：
 *   ① 它是纯函数 —— 给一组降雨数据就能算出建议，好测、好讲；
 *   ② 界面和网络彻底解耦，换 API 不用改一句 UI 代码。
 */
class WeatherRepository(
    private val api: OpenMeteoApi = WeatherService.api
) {

    /**
     * 拉取未来 4 天的降雨。
     * 失败时抛异常，由 ViewModel 决定怎么显示 —— 这一层不吞错。
     */
    suspend fun forecast(latitude: Double, longitude: Double): List<DailyRain> {
        val response = api.dailyForecast(latitude = latitude, longitude = longitude)
        val daily = response.daily ?: return emptyList()

        val dates = daily.time.orEmpty()
        val sums = daily.precipitationSum.orEmpty()
        val probs = daily.precipitationProbabilityMax.orEmpty()

        // 三个列表按同一个下标对齐；长度不一致时以最短的为准，
        // 宁可少显示一天，也不要抛 IndexOutOfBounds。
        val size = minOf(dates.size, sums.size, probs.size)
        return (0 until size).map { i ->
            DailyRain(
                isoDate = dates[i],
                label = dayLabel(dates[i], i),
                millimetres = sums[i].coerceAtLeast(0.0),
                probability = probs[i].coerceIn(0, 100)
            )
        }
    }

    /** "2026-12-07" -> "Sun 07 Dec"；第一天额外标 Today。 */
    private fun dayLabel(iso: String, index: Int): String {
        val readable = try {
            val inFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val outFmt = SimpleDateFormat("EEE dd MMM", Locale.US)
            outFmt.format(inFmt.parse(iso)!!)
        } catch (t: Throwable) {
            iso
        }
        return if (index == 0) "Today · $readable" else readable
    }
}

/** 建议的强弱 —— 界面用不同配色表达，而不是只靠一句文字。 */
enum class RainVerdict { SKIP, HALF, IRRIGATE, UNKNOWN }

data class IrrigationAdvice(
    val verdict: RainVerdict,
    val headline: String,
    val detail: String
)

/**
 * 由数据生成建议 —— 这是「not written by hand」的关键：
 * 换一个坐标、换一天，句子就跟着变。
 *
 * 判据（写在这里，讲的时候照着念就行）：
 *   明天降雨 >= 8 mm          -> SKIP      这两天的水可以省下来
 *   明天降雨 2~8 mm           -> HALF      只浇一半，让雨补足
 *   今天已经下过 >= 5 mm      -> HALF      土壤还有墒
 *   未来四天都 < 2 mm         -> IRRIGATE  没雨，按计划浇
 */
fun buildAdvice(days: List<DailyRain>): IrrigationAdvice {
    if (days.isEmpty()) {
        return IrrigationAdvice(
            RainVerdict.UNKNOWN,
            "No forecast yet",
            "Tap refresh once location is available."
        )
    }

    val today = days.getOrNull(0)?.millimetres ?: 0.0
    val tomorrow = days.getOrNull(1)?.millimetres ?: 0.0
    val nextFour = days.take(4).sumOf { it.millimetres }
    // 1 mm 降在 1 m² 上 = 1 L。地块面积未知，所以按 10 m² 折算，明确写出单位。
    val savedLitres = (tomorrow * 10).toInt()

    return when {
        tomorrow >= 8.0 -> IrrigationAdvice(
            RainVerdict.SKIP,
            "Skip tomorrow's watering",
            String.format(
                Locale.US,
                "%.1f mm of rain is forecast tomorrow (%d%% chance). " +
                    "That is about %d L over 10 m² you do not have to pump.",
                tomorrow, days[1].probability, savedLitres
            )
        )

        tomorrow >= 2.0 -> IrrigationAdvice(
            RainVerdict.HALF,
            "Water at half rate tomorrow",
            String.format(
                Locale.US,
                "%.1f mm is expected (%d%% chance). Let the rain top up the rest " +
                    "and log about half your usual amount.",
                tomorrow, days[1].probability
            )
        )

        today >= 5.0 -> IrrigationAdvice(
            RainVerdict.HALF,
            "Soil already has water",
            String.format(
                Locale.US,
                "%.1f mm fell today. Check the soil before adding more — " +
                    "over-watering washes fertiliser into the drain.",
                today
            )
        )

        nextFour < 2.0 -> IrrigationAdvice(
            RainVerdict.IRRIGATE,
            "No rain in the next four days",
            String.format(
                Locale.US,
                "Only %.1f mm expected over four days. Irrigate as planned and " +
                    "watch the weekly goal on Home.",
                nextFour
            )
        )

        else -> IrrigationAdvice(
            RainVerdict.IRRIGATE,
            "Irrigate as planned",
            String.format(
                Locale.US,
                "%.1f mm spread over four days — not enough to skip a cycle.",
                nextFour
            )
        )
    }
}
