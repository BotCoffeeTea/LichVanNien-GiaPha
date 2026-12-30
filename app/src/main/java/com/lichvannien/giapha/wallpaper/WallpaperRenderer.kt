package com.lichvannien.giapha.wallpaper

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.lichvannien.giapha.core.calendar.CalendarFormat
import com.lichvannien.giapha.core.calendar.DayInfo
import com.lichvannien.giapha.data.model.WallpaperTemplate
import java.time.LocalDate

data class WallpaperEvent(val title: String, val date: LocalDate)

object WallpaperRenderer {
    private data class Palette(
        val bg: Int,
        val ink: Int,
        val accent: Int,
        val strong: Int,
        val muted: Int,
        val glow: Int,
        val glowClear: Int,
        val grain: Int,
        val boxFill: Int,
        val boxStroke: Int,
        val chipFill: Int,
        val quoteFill: Int,
        val rule: Int,
        val frame: Boolean = false,
        val watermark: Boolean = false,
    )

    private fun paletteFor(template: WallpaperTemplate): Palette = when (template) {
        WallpaperTemplate.GIAY_DO -> Palette(
            bg = 0xFFE8D5AE.toInt(), ink = 0xFF102239.toInt(), accent = 0xFF172D49.toInt(),
            strong = 0xFFA52624.toInt(), muted = 0xFF76502F.toInt(),
            glow = 0x1FD3B887, glowClear = 0x00E8D5AE, grain = 0x1A76502F,
            boxFill = 0x14A52624, boxStroke = 0x55D3B887, chipFill = 0x14102239,
            quoteFill = 0x1F172D49, rule = 0xFFA52624.toInt(),
        )
        WallpaperTemplate.HOANG_GIA -> Palette(
            bg = 0xFFC79B52.toInt(), ink = 0xFF3E2A10.toInt(), accent = 0xFF801D1C.toInt(),
            strong = 0xFF801D1C.toInt(), muted = 0xFF4E3412.toInt(),
            glow = 0x33F8F0DC, glowClear = 0x00C79B52, grain = 0x1F4E3412,
            boxFill = 0xCCF8F0DC.toInt(), boxStroke = 0x99A52624.toInt(), chipFill = 0x33F8F0DC,
            quoteFill = 0x33F8F0DC, rule = 0xFF801D1C.toInt(), frame = true,
        )
        WallpaperTemplate.DONG_SON -> Palette(
            bg = 0xFFA52624.toInt(), ink = 0xFFF8F0DC.toInt(), accent = 0xFFE8D5AE.toInt(),
            strong = 0xFFE8D5AE.toInt(), muted = 0xFFE8D5AE.toInt(),
            glow = 0x33F8F0DC, glowClear = 0x00A52624, grain = 0x1A000000,
            boxFill = 0x22F8F0DC, boxStroke = 0x88E8D5AE.toInt(), chipFill = 0x22F8F0DC,
            quoteFill = 0x33E8D5AE, rule = 0xFFE8D5AE.toInt(), watermark = true,
        )
        WallpaperTemplate.TOI_GIAN -> Palette(
            bg = 0xFFF3E7CA.toInt(), ink = 0xFF102239.toInt(), accent = 0xFF172D49.toInt(),
            strong = 0xFFA52624.toInt(), muted = 0xFF76502F.toInt(),
            glow = 0x1FD3B887, glowClear = 0x00F3E7CA, grain = 0x1276502F,
            boxFill = 0x14A52624, boxStroke = 0x55BDA77D, chipFill = 0x14102239,
            quoteFill = 0x14102239, rule = 0xFFA52624.toInt(),
        )
    }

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
        template: WallpaperTemplate = WallpaperTemplate.GIAY_DO,
        width: Int = 1080,
        height: Int = 2400,
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        // Draw in the 1080x2400 design space, scaled to any requested output size.
        val w = 1080f
        val h = 2400f
        canvas.scale(width / w, height / h)
        val p = paletteFor(template)
        val margin = w * 0.085f
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = p.ink
            typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        }

        canvas.drawColor(p.bg)
        if (p.watermark) {
            paint.style = Paint.Style.STROKE
            paint.color = (p.accent and 0x00FFFFFF) or 0x30000000
            paint.strokeWidth = 14f
            canvas.drawCircle(w * 0.5f, h * 0.5f, w * 0.42f, paint)
            paint.strokeWidth = 4f
            canvas.drawCircle(w * 0.5f, h * 0.5f, w * 0.36f, paint)
            canvas.drawCircle(w * 0.5f, h * 0.5f, w * 0.24f, paint)
            paint.style = Paint.Style.FILL
        }
        if (p.frame) {
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 6f
            paint.color = (p.rule and 0x00FFFFFF) or 0x66000000
            canvas.drawRect(margin * 0.45f, margin * 0.45f, w - margin * 0.45f, h - margin * 0.45f, paint)
            paint.strokeWidth = 2f
            canvas.drawRect(margin * 0.62f, margin * 0.62f, w - margin * 0.62f, h - margin * 0.62f, paint)
            paint.style = Paint.Style.FILL
        }
        paint.shader = RadialGradient(
            w * 0.86f,
            h * 0.12f,
            w * 0.60f,
            intArrayOf(p.glow, p.glowClear),
            null,
            Shader.TileMode.CLAMP,
        )
        canvas.drawCircle(w * 0.86f, h * 0.10f, w * 0.42f, paint)
        paint.shader = null

        paint.color = p.grain
        repeat(34) { index ->
            val y = 120f + index * (h - 240f) / 33f
            canvas.drawLine(margin, y, w - margin * 0.6f, y, paint)
        }
        paint.color = p.rule
        paint.alpha = 190
        canvas.drawRect(margin, 140f, margin + 3f, 2140f, paint)
        paint.alpha = 255

        drawSpacedLabel(canvas, "LỊCH VẠN NIÊN  ·  GIA PHẢ VIỆT", margin + 28f, 190f, w * 0.62f, textPaint, p)
        textPaint.color = p.accent
        textPaint.textSize = 34f
        textPaint.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        canvas.drawText(dayInfo.weekday.uppercase(), margin + 28f, 300f, textPaint)

        val dayText = dayInfo.date.dayOfMonth.toString()
        textPaint.color = p.ink
        textPaint.typeface = Typeface.create("serif", Typeface.NORMAL)
        textPaint.textSize = 196f
        drawFittedText(canvas, dayText, margin + 22f, 530f, w - margin * 2f, textPaint, 150f, minOf(210f, w * 0.19f))

        textPaint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        textPaint.color = p.muted
        textPaint.textSize = 44f
        canvas.drawText("tháng ${dayInfo.date.monthValue}  ·  ${dayInfo.date.year}", margin + 30f, 602f, textPaint)

        textPaint.color = p.accent
        textPaint.typeface = Typeface.create("serif", Typeface.NORMAL)
        textPaint.textSize = 52f
        val lunarText = "${dayInfo.lunar.day}/${dayInfo.lunar.month} âm"
        val lunarTextWidth = textPaint.measureText(lunarText)
        canvas.drawText(lunarText, margin + 30f, 728f, textPaint)
        if (dayInfo.lunar.isLeapMonth) {
            textPaint.textSize = 32f
            textPaint.color = p.strong
            canvas.drawText("tháng nhuận", margin + 30f + lunarTextWidth + 18f, 724f, textPaint)
        }

        textPaint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        textPaint.color = p.ink
        textPaint.textSize = 38f
        canvas.drawText("Ngày ${dayInfo.dayCanChi}  ·  Tháng ${dayInfo.monthCanChi}", margin + 30f, 810f, textPaint)
        textPaint.color = p.muted
        textPaint.textSize = 32f
        canvas.drawText("Năm ${dayInfo.yearCanChi}  ·  Tiết ${dayInfo.solarTerm}", margin + 30f, 862f, textPaint)

        val quote = quotes[dayInfo.date.dayOfYear % quotes.size]
        val holiday = dayInfo.holidays.firstOrNull()
        if (holiday != null) {
            val box = RectF(margin + 26f, 930f, w - margin * 0.65f, 1110f)
            paint.color = p.boxFill
            canvas.drawRoundRect(box, 28f, 28f, paint)
            paint.color = p.boxStroke
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 2f
            canvas.drawRoundRect(box, 28f, 28f, paint)
            paint.style = Paint.Style.FILL
            textPaint.color = p.strong
            textPaint.textSize = 25f
            textPaint.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            canvas.drawText("HÔM NAY", box.left + 26f, box.top + 40f, textPaint)
            textPaint.color = p.ink
            textPaint.textSize = 38f
            textPaint.typeface = Typeface.create("serif", Typeface.NORMAL)
            drawFittedText(canvas, holiday.name, box.left + 26f, box.top + 82f, box.width() - 52f, textPaint, 26f, 40f)
            if (holiday.note.isNotBlank()) {
                textPaint.color = p.muted
                textPaint.textSize = 26f
                textPaint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
                drawFittedText(canvas, holiday.note, box.left + 26f, box.top + 122f, box.width() - 52f, textPaint, 20f, 27f)
            }
        } else {
            drawQuoteBox(canvas, paint, textPaint, margin, w, 930f, quote, p)
        }

        drawAuspiciousHours(canvas, paint, textPaint, dayInfo, margin, w, 1210f, p)

        val event = upcomingEvent
        if (event != null) {
            textPaint.color = p.strong
            textPaint.textSize = 25f
            textPaint.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            canvas.drawText("SẮP TỚI", margin + 30f, 1775f, textPaint)
            textPaint.color = p.ink
            textPaint.textSize = 40f
            textPaint.typeface = Typeface.create("serif", Typeface.NORMAL)
            drawFittedText(canvas, event.title, margin + 30f, 1830f, w - margin * 2f - 40f, textPaint, 28f, 42f)
            textPaint.color = p.muted
            textPaint.textSize = 30f
            textPaint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
            canvas.drawText(CalendarFormat.solar(event.date), margin + 30f, 1872f, textPaint)
        }

        if (holiday != null) {
            textPaint.color = p.muted
            textPaint.typeface = Typeface.create("serif", Typeface.ITALIC)
            textPaint.textSize = 32f
            drawParagraph(
                canvas,
                quote,
                margin + 28f,
                2020f,
                w - margin * 2f - 20f,
                textPaint,
                3,
            )
        }

        textPaint.color = p.accent
        textPaint.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        textPaint.textSize = 25f
        canvas.drawText("Lịch Vạn Niên & Gia Phả Việt", margin + 28f, h - 72f, textPaint)
        textPaint.color = p.muted
        textPaint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        textPaint.textSize = 24f
        canvas.drawText(CalendarFormat.solar(dayInfo.date), w - margin * 2f - 80f, h - 72f, textPaint)
        return bitmap
    }

    private fun drawSpacedLabel(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        maxWidth: Float,
        paint: Paint,
        p: Palette,
    ) {
        paint.color = p.strong
        paint.textSize = 26f
        paint.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        drawFittedText(canvas, text, x, y, maxWidth, paint, 18f, 28f)
    }

    private fun drawQuoteBox(
        canvas: Canvas,
        paint: Paint,
        textPaint: Paint,
        margin: Float,
        width: Float,
        top: Float,
        quote: String,
        p: Palette,
    ) {
        val box = RectF(margin + 26f, top, width - margin * 0.65f, top + 150f)
        paint.color = p.quoteFill
        canvas.drawRoundRect(box, 28f, 28f, paint)
        textPaint.color = p.strong
        textPaint.textSize = 25f
        textPaint.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        canvas.drawText("LỜI NHẮN", box.left + 26f, box.top + 38f, textPaint)
        textPaint.color = p.ink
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
        width: Float,
        top: Float,
        p: Palette,
    ) {
        textPaint.color = p.accent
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
            paint.color = p.chipFill
            canvas.drawRoundRect(box, 18f, 18f, paint)
            textPaint.color = p.ink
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
        val full = paint.measureText(text)
        if (full > maxWidth) {
            paint.textSize = maxOf(minSize, preferredSize * maxWidth / full)
        }
        canvas.drawText(ellipsize(text, paint, maxWidth), x, y, paint)
    }

    /** Keeps text inside [maxWidth] even when the smallest allowed size is still too wide. */
    private fun ellipsize(text: String, paint: Paint, maxWidth: Float): String {
        if (paint.measureText(text) <= maxWidth) return text
        var end = text.length
        while (end > 1 && paint.measureText(text.substring(0, end) + "…") > maxWidth) {
            end -= 1
        }
        return text.substring(0, end).trimEnd() + "…"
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
                if (line.isNotEmpty()) {
                    canvas.drawText(ellipsize(line, paint, maxWidth), x, y, paint)
                    lines += 1
                    if (lines >= maxLines) return
                    y += paint.textSize + 8f
                }
                line = word
            }
        }
        if (line.isNotEmpty() && lines < maxLines) {
            canvas.drawText(ellipsize(line, paint, maxWidth), x, y, paint)
        }
    }
}
