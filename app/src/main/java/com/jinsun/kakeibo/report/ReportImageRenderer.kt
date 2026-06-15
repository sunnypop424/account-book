package com.jinsun.kakeibo.report

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.core.content.res.ResourcesCompat
import com.jinsun.kakeibo.R

/**
 * 월간 리포트 공유 이미지 — 통계 화면의 "카테고리 구성 + 사용처 TOP 5"만 담는다.
 * 상세 품목이 필요하면 텍스트 공유를 쓴다 (역할 분담).
 * 스타일은 DESIGN.md 토큰 + 통계 화면 차트 팔레트(식비 green / 생활비 orange).
 */
object ReportImageRenderer {

    // DESIGN.md 토큰 (3x 스케일: 1dp = 3px, 기준 폭 360dp)
    private const val SCALE = 3f
    private const val WIDTH = (360 * SCALE).toInt()
    private val PAD = 20 * SCALE

    private const val CHARCOAL = 0xFF191F28.toInt()   // grey900
    private const val BODY = 0xFF6B7684.toInt()       // grey600
    private const val CAPTION = 0xFF8B95A1.toInt()    // grey500
    private const val GREY400 = 0xFFB0B8C1.toInt()
    private const val GREY300 = 0xFFD1D6DB.toInt()
    private const val GREY100 = 0xFFF2F4F6.toInt()
    private const val BLUE = 0xFF3182F6.toInt()
    // 차트 팔레트 — 통계 화면과 동일
    private const val CHART_FOOD = 0xFF03B26C.toInt()
    private const val CHART_LIVING = 0xFFFE9800.toInt()
    private const val CHART_OTHER = 0xFF8B95A1.toInt()

    private fun textPaint(sizeDp: Float, color: Int, typeface: Typeface) =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = sizeDp * SCALE
            this.color = color
            this.typeface = typeface
        }

    fun render(context: Context, report: MonthlyReport): Bitmap {
        val regular = ResourcesCompat.getFont(context, R.font.pretendard_regular)
            ?: Typeface.SANS_SERIF
        val bold = ResourcesCompat.getFont(context, R.font.pretendard_bold)
            ?: Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        val semibold = ResourcesCompat.getFont(context, R.font.pretendard_semibold) ?: bold

        val title = textPaint(20f, CHARCOAL, bold)
        val totalPaint = textPaint(30f, CHARCOAL, bold)
        val caption = textPaint(12f, CAPTION, regular)
        val section = textPaint(13f, CAPTION, regular)
        val legendName = textPaint(13f, 0xFF4E5968.toInt(), regular)
        val legendPct = textPaint(12f, GREY400, regular)
        val legendAmt = textPaint(13f, CHARCOAL, semibold)
        val topName = textPaint(14f, CHARCOAL, semibold)
        val topCount = textPaint(11f, GREY400, regular)
        val topAmt = textPaint(14f, CHARCOAL, semibold)
        val rankPaint = textPaint(14f, GREY400, bold)
        val centerTop = textPaint(11f, CAPTION, regular)
        val centerBottom = textPaint(14f, CHARCOAL, bold)

        val topRowH = 40 * SCALE
        val headerH = 118 * SCALE
        val donutBlockH = 150 * SCALE
        val topHeaderH = 34 * SCALE
        val topBlockH = topHeaderH + report.topMerchants.size * topRowH
        val height = (headerH + donutBlockH + topBlockH + 32 * SCALE).toInt()

        val bmp = Bitmap.createBitmap(WIDTH, height, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(Color.WHITE)

        // ── 헤더
        var y = 38 * SCALE
        c.drawText("${report.month.year}년 ${report.month.monthValue}월 가계부", PAD, y, title)
        y += 22 * SCALE
        c.drawText("공동 지출 합계", PAD, y, caption)
        y += 32 * SCALE
        c.drawText(ReportFormatter.won(report.total), PAD, y, totalPaint)
        y += 30 * SCALE

        // ── 카테고리 구성 (도넛 + 범례)
        c.drawText("카테고리 구성", PAD, y, section)
        y += 14 * SCALE
        val donutSize = 104 * SCALE
        val stroke = 13 * SCALE
        val donutLeft = PAD + stroke / 2
        val donutTop = y + stroke / 2
        val rect = RectF(donutLeft, donutTop, donutLeft + donutSize - stroke, donutTop + donutSize - stroke)
        val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = stroke
        }
        val segments = listOf(
            CHART_FOOD to report.foodTotal,
            CHART_LIVING to report.livingTotal,
            CHART_OTHER to report.otherTotal
        )
        val segTotal = segments.sumOf { it.second }
        if (segTotal <= 0) {
            arcPaint.color = GREY100
            c.drawArc(rect, 0f, 360f, false, arcPaint)
        } else {
            var start = -90f
            segments.forEach { (color, value) ->
                if (value > 0) {
                    val sweep = value.toFloat() / segTotal * 360f
                    arcPaint.color = color
                    c.drawArc(rect, start, sweep, false, arcPaint)
                    start += sweep
                }
            }
        }
        // 도넛 중앙
        val cx = donutLeft + (donutSize - stroke) / 2
        val cyArc = donutTop + (donutSize - stroke) / 2
        c.drawText("공동", cx - centerTop.measureText("공동") / 2, cyArc - 4 * SCALE, centerTop)
        val shortTotal = shortWon(report.total)
        c.drawText(shortTotal, cx - centerBottom.measureText(shortTotal) / 2, cyArc + 14 * SCALE, centerBottom)

        // 범례 (우측)
        var ly = y + 22 * SCALE
        val legendX = PAD + donutSize + 24 * SCALE
        val rightEdge = WIDTH - PAD
        fun legend(color: Int, name: String, amount: Long) {
            if (amount <= 0 && name == "기타") return
            val dot = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
            c.drawCircle(legendX + 5 * SCALE, ly - 4 * SCALE, 5 * SCALE, dot)
            c.drawText(name, legendX + 16 * SCALE, ly, legendName)
            val amt = ReportFormatter.won(amount)
            val amtW = legendAmt.measureText(amt)
            c.drawText(amt, rightEdge - amtW, ly, legendAmt)
            val pct = if (segTotal > 0) "${amount * 100 / segTotal}%" else "0%"
            c.drawText(pct, rightEdge - amtW - legendPct.measureText(pct) - 8 * SCALE, ly, legendPct)
            ly += 26 * SCALE
        }
        legend(CHART_FOOD, "식비", report.foodTotal)
        legend(CHART_LIVING, "생활비", report.livingTotal)
        legend(CHART_OTHER, "기타", report.otherTotal)
        y += donutBlockH - 14 * SCALE

        // ── 사용처 TOP 5
        c.drawText("사용처 TOP 5", PAD, y, section)
        y += 8 * SCALE
        val maxAmt = report.topMerchants.firstOrNull()?.amount ?: 1L
        report.topMerchants.forEachIndexed { i, top ->
            y += 24 * SCALE
            // 순위
            rankPaint.color = if (i == 0) BLUE else GREY400
            c.drawText("${i + 1}", PAD, y, rankPaint)
            // 이름 + 건수
            val nameX = PAD + 18 * SCALE
            c.drawText(top.name, nameX, y, topName)
            c.drawText(
                "${top.count}건",
                nameX + topName.measureText(top.name) + 6 * SCALE, y, topCount
            )
            // 금액 (우측)
            val amt = ReportFormatter.won(top.amount)
            c.drawText(amt, WIDTH - PAD - topAmt.measureText(amt), y, topAmt)
            // 비중 바
            val barY = y + 7 * SCALE
            val barW = WIDTH - PAD - nameX
            val track = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = GREY100 }
            c.drawRoundRect(
                RectF(nameX, barY, nameX + barW, barY + 4 * SCALE),
                2 * SCALE, 2 * SCALE, track
            )
            val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (i == 0) BLUE else GREY300
            }
            c.drawRoundRect(
                RectF(nameX, barY, nameX + barW * (top.amount.toFloat() / maxAmt), barY + 4 * SCALE),
                2 * SCALE, 2 * SCALE, fill
            )
            y += topRowH - 24 * SCALE
        }

        return bmp
    }

    private fun shortWon(amount: Long): String = when {
        amount >= 100_000_000 -> "%.1f억".format(amount / 100_000_000.0)
        amount >= 10_000 -> "%,d만".format(amount / 10_000)
        else -> "%,d".format(amount)
    }
}
