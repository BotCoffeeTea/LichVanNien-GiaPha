package com.lichvannien.giapha.wallpaper

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import com.lichvannien.giapha.core.calendar.CalendarFormat
import com.lichvannien.giapha.core.calendar.DayInfo
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

data class WallpaperEvent(val title: String, val date: LocalDate)

/**
 * Lock-screen artwork renderer.
 *
 * Visual direction: warm Vietnamese heritage paper, navy/vermillion typography,
 * restrained gold details and a clear solar/lunar calendar panel. All displayed
 * calendar values are sourced from DayInfo; this class does not calculate dates.
 */
object WallpaperRenderer {
    private const val PAPER = 0xFFF4E8C8.toInt()
    private const val PAPER_HIGHLIGHT = 0xFFFFF8E6.toInt()
    private const val INK = 0xFF172D46.toInt()
    private const val RED = 0xFFB83A2D.toInt()
    private const val GOLD = 0xFFC17C22.toInt()
    private const val BROWN = 0xFF75543A.toInt()
    private const val PALE_GOLD = 0xFFE9D8AF.toInt()
    private const val WHITE = 0xFFFFF9E9.toInt()

    private val quotes = listOf(
        "Mỗi ngày là một khởi đầu, an lành ở trong tâm.",
        "Sống chậm lại để nghe rõ hơn tiếng lòng.",
        "Gia đình là nơi ta luôn có thể trở về.",
        "Biết ơn điều nhỏ bé, ngày thường cũng đủ đầy.",
        "Tâm an thì ngày mới an.",
        "Giữ gìn điều đã qua, trân trọng điều đang có.",
        "Một lời hiếu kính, hơn ngàn lễ vật."
    )

    fun render(
        dayInfo: DayInfo,
        upcomingEvent: WallpaperEvent?,
        width: Int = 1080,
        height: Int = 2400,
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val sx = width / 1080f
        val sy = height / 2400f
        canvas.save()
        canvas.scale(sx, sy)

        val p = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        val tp = Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG)
        canvas.drawColor(PAPER)
        drawPaper(canvas, p)
        drawFrame(canvas, p)

        // Brand header
        drawSeal(canvas, p, 104f, 122f)
        tp.color = RED
        tp.typeface = sans(true)
        tp.textSize = 31f
        drawFit(canvas, "LỊCH VẠN NIÊN  ·  GIA PHẢ VIỆT", 170f, 133f, 820f, tp, 23f)
        tp.color = BROWN
        tp.typeface = serif(false)
        tp.textSize = 27f
        drawCentered(canvas, dayInfo.weekday.replaceFirstChar { it.uppercase() }, 540f, 220f, tp)

        // Oversized lock-screen clock; OS status and lock controls remain native.
        tp.color = INK
        tp.typeface = sans(true)
        tp.textSize = 190f
        drawCentered(canvas, "%02d:%02d".format(
            java.time.LocalTime.now().hour,
            java.time.LocalTime.now().minute
        ), 540f, 430f, tp)

        tp.color = BROWN
        tp.typeface = serif(false)
        tp.textSize = 40f
        drawCentered(canvas, CalendarFormat.solar(dayInfo.date), 540f, 505f, tp)
        drawRule(canvas, p, 130f, 548f, 950f, GOLD, 2.5f)

        // Main dual calendar panel
        val panel = RectF(48f, 600f, 1032f, 1265f)
        drawPanel(canvas, p, panel, RED)
        tp.color = INK
        tp.typeface = serif(true)
        tp.textSize = 47f
        drawCentered(canvas, dayInfo.weekday.replaceFirstChar { it.uppercase() }, 540f, 680f, tp)

        p.color = GOLD
        p.strokeWidth = 2.5f
        canvas.drawLine(540f, 730f, 540f, 1085f, p)

        tp.color = INK
        tp.typeface = sans(true)
        tp.textSize = 34f
        drawCentered(canvas, "DƯƠNG LỊCH", 292f, 760f, tp)
        drawCentered(canvas, "ÂM LỊCH", 788f, 760f, tp)

        tp.color = RED
        tp.typeface = serif(true)
        tp.textSize = 160f
        drawCentered(canvas, dayInfo.date.dayOfMonth.toString(), 292f, 930f, tp)
        tp.color = INK
        drawCentered(canvas, dayInfo.lunar.day.toString(), 788f, 930f, tp)

        tp.color = BROWN
        tp.typeface = sans(false)
        tp.textSize = 31f
        drawCentered(canvas, "Tháng ${dayInfo.date.monthValue} - ${dayInfo.date.year}", 292f, 1000f, tp)
        drawCentered(canvas, "Tháng ${dayInfo.lunar.month} - ${dayInfo.lunar.year}", 788f, 1000f, tp)
        if (dayInfo.lunar.isLeapMonth) {
            tp.color = RED
            tp.textSize = 23f
            drawCentered(canvas, "THÁNG NHUẬN", 788f, 1038f, tp)
        }

        drawRule(canvas, p, 95f, 1065f, 985f, GOLD, 2f)
        tp.color = INK
        tp.typeface = sans(false)
        tp.textSize = 25f
        val hours = dayInfo.auspiciousHours.take(6).map {
            "${it.branch} (${it.startHour}-${it.endHour}h)"
        }
        drawCentered(canvas, hours.take(3).joinToString("   "), 540f, 1110f, tp)
        drawCentered(canvas, hours.drop(3).joinToString("   "), 540f, 1150f, tp)
        tp.color = BROWN
        tp.textSize = 25f
        drawCentered(canvas, "Ngày ${dayInfo.dayCanChi}  ·  Tháng ${dayInfo.monthCanChi}", 540f, 1210f, tp)

        // Two balanced information blocks
        val left = RectF(48f, 1310f, 520f, 1635f)
        val right = RectF(560f, 1310f, 1032f, 1635f)
        drawInfoPanel(canvas, p, left, "SỰ KIỆN SẮP TỚI")
        drawInfoPanel(canvas, p, right, "THÔNG TIN NGÀY")

        tp.color = INK
        tp.typeface = serif(true)
        tp.textSize = 31f
        val eventTitle = upcomingEvent?.title ?: "Chưa có sự kiện"
        drawFit(canvas, eventTitle, left.left + 25f, 1450f, left.width() - 50f, tp, 21f)
        tp.color = BROWN
        tp.typeface = sans(false)
        tp.textSize = 26f
        val eventSubtitle = upcomingEvent?.let {
            val remaining = ChronoUnit.DAYS.between(dayInfo.date, it.date).toInt()
            when {
                remaining < 0 -> "Ngày kỷ niệm đã qua"
                remaining == 0 -> "Diễn ra hôm nay"
                else -> "Còn $remaining ngày"
            }
        } ?: "Thêm ngày kỷ niệm gia đình"
        drawFit(canvas, eventSubtitle, left.left + 25f, 1515f, left.width() - 50f, tp, 20f)
        upcomingEvent?.let {
            tp.textSize = 24f
            drawFit(canvas, CalendarFormat.solar(it.date), left.left + 25f, 1570f, left.width() - 50f, tp, 19f)
        }

        tp.color = INK
        tp.typeface = serif(true)
        tp.textSize = 28f
        drawCentered(canvas, "Ngày ${dayInfo.dayCanChi}", right.centerX(), 1445f, tp)
        tp.typeface = sans(false)
        tp.textSize = 25f
        drawCentered(canvas, "Tháng ${dayInfo.monthCanChi}", right.centerX(), 1505f, tp)
        drawCentered(canvas, "Năm ${dayInfo.yearCanChi}", right.centerX(), 1560f, tp)
        tp.color = RED
        tp.textSize = 24f
        drawCentered(canvas, "Tiết ${dayInfo.solarTerm}", right.centerX(), 1605f, tp)

        // Holiday or daily message, with consistent content hierarchy
        val message = dayInfo.holidays.firstOrNull()?.name
            ?: quotes[dayInfo.date.dayOfYear % quotes.size]
        drawMessageRibbon(canvas, p, message, 1680f)

        // Quiet Vietnamese heritage illustration in the lower third
        drawLandscape(canvas, p, 1810f)

        tp.color = BROWN
        tp.typeface = sans(true)
        tp.textSize = 23f
        drawCentered(canvas, "LỊCH VẠN NIÊN & GIA PHẢ VIỆT", 540f, 2350f, tp)

        canvas.restore()
        return bitmap
    }

    private fun drawPaper(c: Canvas, p: Paint) {
        val random = Random(20261231)
        repeat(14500) {
            p.color = if (it % 4 == 0) 0x22A66F2C else 0x16B18A48
            p.alpha = random.nextInt(5, 23)
            val x = random.nextFloat() * 1080f
            val y = random.nextFloat() * 2400f
            c.drawCircle(x, y, random.nextFloat() * 1.8f + .3f, p)
        }
        p.alpha = 255
        p.color = 0x20A87838
        p.strokeWidth = 1f
        repeat(39) { i ->
            val y = 40f + i * 60f
            c.drawLine(42f, y, 1038f, y + (i % 2), p)
        }
    }

    private fun drawFrame(c: Canvas, p: Paint) {
        p.style = Paint.Style.STROKE
        p.color = BROWN
        p.strokeWidth = 3f
        c.drawRoundRect(RectF(18f, 18f, 1062f, 2382f), 42f, 42f, p)
        p.color = GOLD
        p.strokeWidth = 1.5f
        c.drawRoundRect(RectF(30f, 30f, 1050f, 2370f), 34f, 34f, p)
        p.style = Paint.Style.FILL
    }

    private fun drawPanel(c: Canvas, p: Paint, r: RectF, accent: Int) {
        p.color = PAPER_HIGHLIGHT
        c.drawRoundRect(r, 30f, 30f, p)
        p.style = Paint.Style.STROKE
        p.color = accent
        p.strokeWidth = 5f
        c.drawRoundRect(r, 30f, 30f, p)
        p.color = GOLD
        p.strokeWidth = 1.5f
        c.drawRoundRect(RectF(r.left + 10f, r.top + 10f, r.right - 10f, r.bottom - 10f), 23f, 23f, p)
        p.style = Paint.Style.FILL
        listOf(
            r.left + 27f to r.top + 27f, r.right - 27f to r.top + 27f,
            r.left + 27f to r.bottom - 27f, r.right - 27f to r.bottom - 27f
        ).forEach { (x, y) ->
            p.color = GOLD
            c.drawCircle(x, y, 4f, p)
        }
    }

    private fun drawInfoPanel(c: Canvas, p: Paint, r: RectF, title: String) {
        p.color = 0xFFFFF4D8.toInt()
        c.drawRoundRect(r, 22f, 22f, p)
        p.style = Paint.Style.STROKE
        p.color = 0xFFB99A65.toInt()
        p.strokeWidth = 2f
        c.drawRoundRect(r, 22f, 22f, p)
        p.style = Paint.Style.FILL
        p.color = INK
        c.drawRoundRect(RectF(r.left, r.top, r.right, r.top + 67f), 20f, 20f, p)
        c.drawRect(r.left, r.top + 32f, r.right, r.top + 67f, p)
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = WHITE
            typeface = sans(true)
            textSize = 25f
        }
        drawCentered(c, title, r.centerX(), r.top + 44f, titlePaint)
    }

    private fun drawMessageRibbon(c: Canvas, p: Paint, message: String, top: Float) {
        val r = RectF(72f, top, 1008f, top + 92f)
        p.color = 0xFFEBD5A8.toInt()
        c.drawRoundRect(r, 24f, 24f, p)
        p.style = Paint.Style.STROKE
        p.color = GOLD
        p.strokeWidth = 2f
        c.drawRoundRect(r, 24f, 24f, p)
        p.style = Paint.Style.FILL
        val t = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = RED
            typeface = serif(true)
            textSize = 29f
        }
        drawFit(c, message, r.left + 25f, r.centerY() + 10f, r.width() - 50f, t, 19f)
    }

    private fun drawLandscape(c: Canvas, p: Paint, top: Float) {
        // Layered hills
        p.color = 0xFFDDC99E.toInt()
        val hills = Path().apply {
            moveTo(0f, top + 340f)
            cubicTo(180f, top + 170f, 300f, top + 270f, 470f, top + 220f)
            cubicTo(680f, top + 120f, 850f, top + 260f, 1080f, top + 155f)
            lineTo(1080f, 560f); lineTo(0f, 560f); close()
        }
        c.drawPath(hills, p)
        p.color = 0xFFBBA77F.toInt()
        val farHill = Path().apply {
            moveTo(0f, top + 420f)
            cubicTo(230f, top + 290f, 390f, top + 390f, 570f, top + 330f)
            cubicTo(780f, top + 240f, 930f, top + 370f, 1080f, top + 300f)
            lineTo(1080f, 560f); lineTo(0f, 560f); close()
        }
        c.drawPath(farHill, p)

        // Small traditional pavilion silhouette, intentionally subtle.
        p.color = BROWN
        p.strokeWidth = 7f
        p.style = Paint.Style.STROKE
        c.drawLine(390f, top + 360f, 690f, top + 360f, p)
        c.drawRect(RectF(430f, top + 365f, 650f, top + 500f), p)
        val roof = Path().apply {
            moveTo(365f, top + 365f); lineTo(470f, top + 295f)
            lineTo(610f, top + 295f); lineTo(715f, top + 365f)
            lineTo(650f, top + 348f); lineTo(430f, top + 348f); close()
        }
        c.drawPath(roof, p)
        c.drawLine(470f, top + 295f, 450f, top + 275f, p)
        c.drawLine(610f, top + 295f, 630f, top + 275f, p)
        c.drawLine(500f, top + 405f, 500f, top + 500f, p)
        c.drawLine(580f, top + 405f, 580f, top + 500f, p)
        p.style = Paint.Style.FILL

        // Pine/lotus silhouettes and gentle water strokes
        p.color = 0xFF526052.toInt()
        repeat(5) { i ->
            val x = 115f + i * 42f
            c.drawCircle(x, top + 390f - (i % 2) * 22f, 34f, p)
            c.drawRect(x - 5f, top + 405f, x + 5f, top + 490f, p)
        }
        repeat(5) { i ->
            val x = 830f + i * 38f
            c.drawCircle(x, top + 385f - (i % 3) * 18f, 32f, p)
            c.drawRect(x - 5f, top + 405f, x + 5f, top + 490f, p)
        }
        p.color = 0xFF8E8064.toInt()
        p.strokeWidth = 3f
        p.style = Paint.Style.STROKE
        repeat(4) { i ->
            val y = top + 520f + i * 12f
            val wave = Path().apply {
                moveTo(80f, y)
                cubicTo(270f, y - 18f, 370f, y + 18f, 540f, y)
                cubicTo(720f, y - 18f, 850f, y + 18f, 1000f, y)
            }
            c.drawPath(wave, p)
        }
        p.style = Paint.Style.FILL
    }

    private fun drawSeal(c: Canvas, p: Paint, x: Float, y: Float) {
        p.color = RED
        c.drawCircle(x, y, 38f, p)
        p.color = PAPER_HIGHLIGHT
        p.style = Paint.Style.STROKE
        p.strokeWidth = 2f
        c.drawCircle(x, y, 30f, p)
        c.drawLine(x - 14f, y - 12f, x + 14f, y + 12f, p)
        c.drawLine(x + 14f, y - 12f, x - 14f, y + 12f, p)
        p.style = Paint.Style.FILL
    }

    private fun drawRule(c: Canvas, p: Paint, x1: Float, y: Float, x2: Float, color: Int, stroke: Float) {
        p.color = color
        p.strokeWidth = stroke
        c.drawLine(x1, y, x2, y, p)
        c.drawCircle((x1 + x2) / 2f, y, 5f, p)
    }

    private fun drawCentered(c: Canvas, text: String, centerX: Float, baseline: Float, p: Paint) {
        c.drawText(text, centerX - p.measureText(text) / 2f, baseline, p)
    }

    private fun drawFit(c: Canvas, text: String, x: Float, baseline: Float, maxWidth: Float, p: Paint, minSize: Float) {
        val original = p.textSize
        if (p.measureText(text) > maxWidth) {
            p.textSize = max(minSize, original * maxWidth / p.measureText(text))
        }
        c.drawText(text, x, baseline, p)
        p.textSize = original
    }

    private fun serif(bold: Boolean) =
        Typeface.create("serif", if (bold) Typeface.BOLD else Typeface.NORMAL)

    private fun sans(bold: Boolean) =
        Typeface.create("sans-serif", if (bold) Typeface.BOLD else Typeface.NORMAL)
}
