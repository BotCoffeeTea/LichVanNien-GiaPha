package com.lichvannien.giapha.wallpaper

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.lichvannien.giapha.core.calendar.CalendarFormat
import com.lichvannien.giapha.core.calendar.DayInfo
import com.lichvannien.giapha.data.model.Event
import java.time.LocalDate

data class WallpaperEvent(val title: String, val date: LocalDate)

object WallpaperRenderer {
    private const val PAPER = 0xFFE8D5AE.toInt()
    private const val INK = 0xFF102239.toInt()
    private const val JADE = 0xFF172D49.toInt()
    private const val GOLD = 0xFFA52624.toInt()
    private const val MUTED = 0xFF76502F.toInt()

    private val quotes = listOf(
        "Mỗi ngày là một khởi đầu, an lành ở trong tâm.",
        "Sống chậm lại để nghe rõ hơn tiếng lòng.",
        "Gia đình là nơi ta luôn có thể trở về.",
        "Biết ơn điều nhỏ bé, ngày thường cũng đủ đầy.",
        "Tâm an thì ngày mới an.",
        "Giữ gìn điều đã qua, trân trọng điều đang có.",
        "Một lời hiếu kính, hơn ngàn lễ vật.",
    )

    fun render(
        dayInfo: DayInfo,
        upcomingEvent: WallpaperEvent?,
        width: Int = 1080,
        height: Int = 2400,
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val margin = width * 0.085f
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = INK
            typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        }

        canvas.drawColor(PAPER)
        paint.shader = RadialGradient(
            width * 0.86f,
            height * 0.12f,
            width * 0.60f,
            intArrayOf(0x1FD3B887, 0x00E8D5AE),
            null,
            Shader.TileMode.CLAMP,
        )
        canvas.drawCircle(width * 0.86f, height * 0.10f, width * 0.42f, paint)
        paint.shader = null

        paint.color = 0x1A76502F
        repeat(34) { index ->
            val y = 120f + index * (height - 240f) / 33f
            canvas.drawLine(margin, y, width - margin * 0.6f, y, paint)
        }
        paint.color = GOLD
        paint.alpha = 190
        canvas.drawRect(margin, 140f, margin + 3f, 2140f, paint)
        paint.alpha = 255

        drawSpacedLabel(canvas, "LỊCH VẠN NIÊN  ·  GIA PHẢ VIỆT", margin + 28f, 190f, width * 0.62f, textPaint)
        textPaint.color = JADE
        textPaint.textSize = 34f
        textPaint.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        canvas.drawText(dayInfo.weekday.uppercase(), margin + 28f, 300f, textPaint)

        val dayText = dayInfo.date.dayOfMonth.toString()
        textPaint.color = INK
        textPaint.typeface = Typeface.create("serif", Typeface.NORMAL)
        textPaint.textSize = 196f
        drawFittedText(canvas, dayText, margin + 22f, 530f, width - margin * 2f, textPaint, 150f, minOf(210f, width * 0.19f))

        textPaint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        textPaint.color = MUTED
        textPaint.textSize = 44f
        canvas.drawText("tháng ${dayInfo.date.monthValue}  ·  ${dayInfo.date.year}", margin + 30f, 602f, textPaint)

        textPaint.color = JADE
        textPaint.typeface = Typeface.create("serif", Typeface.NORMAL)
        textPaint.textSize = 52f
        val lunarText = "${dayInfo.lunar.day}/${dayInfo.lunar.month} âm"
        val lunarTextWidth = textPaint.measureText(lunarText)
        canvas.drawText(lunarText, margin + 30f, 728f, textPaint)
        if (dayInfo.lunar.isLeapMonth) {
            textPaint.textSize = 32f
            textPaint.color = GOLD
            canvas.drawText("tháng nhuận", margin + 30f + lunarTextWidth + 18f, 724f, textPaint)
        }

        textPaint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        textPaint.color = INK
        textPaint.textSize = 38f
        canvas.drawText("Ngày ${dayInfo.dayCanChi}  ·  Tháng ${dayInfo.monthCanChi}", margin + 30f, 810f, textPaint)
        textPaint.color = MUTED
        textPaint.textSize = 32f
        canvas.drawText("Năm ${dayInfo.yearCanChi}  ·  Tiết ${dayInfo.solarTerm}", margin + 30f, 862f, textPaint)

        val quote = quotes[dayInfo.date.dayOfYear % quotes.size]
        val holiday = dayInfo.holidays.firstOrNull()
        if (holiday != null) {
            val box = RectF(margin + 26f, 930f, width - margin * 0.65f, 1110f)
            paint.color = 0x14A52624
            canvas.drawRoundRect(box, 28f, 28f, paint)
            paint.color = 0x55D3B887
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 2f
            canvas.drawRoundRect(box, 28f, 28f, paint)
            paint.style = Paint.Style.FILL
            textPaint.color = GOLD
            textPaint.textSize = 25f
            textPaint.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            canvas.drawText("HÔM NAY", box.left + 26f, box.top + 40f, textPaint)
            textPaint.color = INK
            textPaint.textSize = 38f
            textPaint.typeface = Typeface.create("serif", Typeface.NORMAL)
            drawFittedText(canvas, holiday.name, box.left + 26f, box.top + 82f, box.width() - 52f, textPaint, 26f, 40f)
            if (holiday.note.isNotBlank()) {
                textPaint.color = MUTED
                textPaint.textSize = 26f
                textPaint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
                drawFittedText(canvas, holiday.note, box.left + 26f, box.top + 122f, box.width() - 52f, textPaint, 20f, 27f)
            }
        } else {
            drawQuoteBox(canvas, paint, textPaint, margin, width, 930f, quote)
        }

        drawAuspiciousHours(canvas, paint, textPaint, dayInfo, margin, width, 1210f)

        val event = upcomingEvent
        if (event != null) {
            textPaint.color = GOLD
            textPaint.textSize = 25f
            textPaint.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            canvas.drawText("SẮP TỚI", margin + 30f, 1775f, textPaint)
            textPaint.color = INK
            textPaint.textSize = 40f
            textPaint.typeface = Typeface.create("serif", Typeface.NORMAL)
            drawFittedText(canvas, event.title, margin + 30f, 1830f, width - margin * 2f - 40f, textPaint, 28f, 42f)
            textPaint.color = MUTED
            textPaint.textSize = 30f
            textPaint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
            canvas.drawText(CalendarFormat.solar(event.date), margin + 30f, 1872f, textPaint)
        }

        textPaint.color = MUTED
        textPaint.typeface = Typeface.create("serif", Typeface.ITALIC)
        textPaint.textSize = 32f
        drawParagraph(
            canvas,
            quote,
            margin + 28f,
            2020f,
            width - margin * 2f - 20f,
            textPaint,
            3,
        )

        textPaint.color = JADE
        textPaint.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        textPaint.textSize = 25f
        canvas.drawText("Lịch Vạn Niên & Gia Phả Việt", margin + 28f, height - 72f, textPaint)
        textPaint.color = MUTED
        textPaint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        textPaint.textSize = 24f
        canvas.drawText(CalendarFormat.solar(dayInfo.date), width - margin * 2f - 80f, height - 72f, textPaint)
        return bitmap
    }

    private fun drawSpacedLabel(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        maxWidth: Float,
        paint: Paint,
    ) {
        paint.color = GOLD
        paint.textSize = 26f
        paint.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        drawFittedText(canvas, text, x, y, maxWidth, paint, 18f, 28f)
    }

    private fun drawQuoteBox(
        canvas: Canvas,
        paint: Paint,
        textPaint: Paint,
        margin: Float,
        width: Int,
        top: Float,
        quote: String,
    ) {
        val box = RectF(margin + 26f, top, width - margin * 0.65f, top + 150f)
        paint.color = 0x1F172D49
        canvas.drawRoundRect(box, 28f, 28f, paint)
        textPaint.color = GOLD
        textPaint.textSize = 25f
        textPaint.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        canvas.drawText("LỜI NHẮN", box.left + 26f, box.top + 38f, textPaint)
        textPaint.color = INK
        textPaint.textSize = 30f
        textPaint.typeface = Typeface.create("serif", Typeface.ITALIC)
        drawParagraph(canvas, quote, box.left + 26f, box.top + 64f, box.width() - 52f, textPaint, 2)
    }

    private fun drawAuspiciousHours(
        canvas: Canvas,
        paint: Paint,
        textPaint: Paint,
        dayInfo: DayInfo,
        margin: Float,
        width: Int,
        top: Float,
    ) {
        textPaint.color = JADE
        textPaint.textSize = 25f
        textPaint.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        canvas.drawText("GIỜ HOÀNG ĐẠO", margin + 30f, top, textPaint)
        val gap = 12f
        val chipWidth = (width - margin * 2f - gap * 2f) / 3f
        val chipHeight = 64f
        dayInfo.auspiciousHours.forEachIndexed { index, hour ->
            val row = index / 3
            val col = index % 3
            val left = margin + col * (chipWidth + gap)
            val chipTop = top + 22f + row * (chipHeight + 10f)
            val box = RectF(left, chipTop, left + chipWidth - 4f, chipTop + chipHeight)
            paint.color = 0x14102239
            canvas.drawRoundRect(box, 18f, 18f, paint)
            textPaint.color = INK
            textPaint.textSize = 27f
            textPaint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
            val label = "${hour.branch}  ${shortHour(hour.startHour)}–${shortHour(hour.endHour)}"
            drawFittedText(canvas, label, box.left + 16f, box.top + 40f, box.width() - 28f, textPaint, 18f, 28f)
        }
    }

    private fun shortHour(hour: Int): String = "%02d".format(hour)

    private fun drawFittedText(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        maxWidth: Float,
        paint: Paint,
        minSize: Float,
        preferredSize: Float,
    ) {
        paint.textSize = preferredSize
        if (paint.measureText(text) > maxWidth) {
            val ratio = maxWidth / paint.measureText(text)
            paint.textSize = maxOf(minSize, preferredSize * ratio)
        }
        canvas.drawText(text, x, y, paint)
    }

    private fun drawParagraph(
        canvas: Canvas,
        text: String,
        x: Float,
        top: Float,
        maxWidth: Float,
        paint: Paint,
        maxLines: Int,
    ) {
        val words = text.split(" ")
        var line = ""
        var y = top + paint.textSize
        var lines = 0
        for (word in words) {
            val candidate = if (line.isEmpty()) word else "$line $word"
            if (paint.measureText(candidate) <= maxWidth) {
                line = candidate
            } else {
                canvas.drawText(line, x, y, paint)
                lines += 1
                if (lines >= maxLines) return
                line = word
                y += paint.textSize + 8f
            }
        }
        if (line.isNotEmpty() && lines < maxLines) {
            canvas.drawText(line, x, y, paint)
        }
    }
}
