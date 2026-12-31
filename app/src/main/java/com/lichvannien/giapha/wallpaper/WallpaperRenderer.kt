package com.lichvannien.giapha.wallpaper

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import com.caverock.androidsvg.SVG
import com.lichvannien.giapha.core.calendar.CalendarFormat
import com.lichvannien.giapha.core.calendar.DayInfo
import com.lichvannien.giapha.data.model.WallpaperTemplate
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.max

data class WallpaperEvent(val title: String, val date: LocalDate)

/**
 * Composes a wallpaper from a static SVG artwork and live calendar data.
 * SVG assets own the paper, borders, panels and decorative illustration.
 * This renderer only paints text/data, so daily changes never disturb artwork.
 */
object WallpaperRenderer {
    private data class Style(val ink: Int, val accent: Int, val muted: Int, val white: Int)

    private fun style(template: WallpaperTemplate) = when (template) {
        WallpaperTemplate.GIAY_DO -> Style(0xFF102239.toInt(), 0xFFA52624.toInt(), 0xFF76502F.toInt(), 0xFFF8F0DC.toInt())
        WallpaperTemplate.HOANG_GIA -> Style(0xFF3E2A10.toInt(), 0xFF801D1C.toInt(), 0xFF4E3412.toInt(), 0xFFF8F0DC.toInt())
        WallpaperTemplate.DONG_SON -> Style(0xFFF8F0DC.toInt(), 0xFFE8D5AE.toInt(), 0xFFE8D5AE.toInt(), 0xFF801D1C.toInt())
        WallpaperTemplate.TOI_GIAN -> Style(0xFF102239.toInt(), 0xFFA52624.toInt(), 0xFF76502F.toInt(), 0xFFFFF8E6.toInt())
    }

    private fun assetFor(template: WallpaperTemplate) = when (template) {
        WallpaperTemplate.GIAY_DO -> "wallpapers/paper-do.svg"
        WallpaperTemplate.HOANG_GIA -> "wallpapers/royal.svg"
        WallpaperTemplate.DONG_SON -> "wallpapers/dong-son.svg"
        WallpaperTemplate.TOI_GIAN -> "wallpapers/minimal.svg"
    }

    fun render(
        context: Context,
        dayInfo: DayInfo,
        upcomingEvent: WallpaperEvent?,
        template: WallpaperTemplate = WallpaperTemplate.GIAY_DO,
        width: Int = 1080,
        height: Int = 2400,
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.scale(width / 1080f, height / 2400f)
        val colors = style(template)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG)

        // Static illustration/template is a real repository asset, not hand-drawn UI.
        SVG.getFromAsset(context.assets, assetFor(template))
            .renderToCanvas(canvas, RectF(0f, 0f, 1080f, 2400f))

        // Brand line and native-clock safe area. Android owns its live lock-screen clock.
        text(canvas, "LỊCH VẠN NIÊN  ·  GIA PHẢ VIỆT", 92f, 128f, 30f, colors.accent, true, paint)
        textCentered(canvas, dayInfo.weekday.uppercase(), 540f, 620f, 38f, colors.ink, true, paint)

        // Solar/lunar calendar card: positions match the four approved template variants.
        textCentered(canvas, "DƯƠNG LỊCH", 292f, 805f, 31f, colors.ink, true, paint)
        textCentered(canvas, "ÂM LỊCH", 788f, 805f, 31f, colors.ink, true, paint)
        textCentered(canvas, dayInfo.date.dayOfMonth.toString(), 292f, 1010f, 158f, colors.accent, true, paint, serif = true)
        textCentered(canvas, dayInfo.lunar.day.toString(), 788f, 1010f, 158f, colors.ink, true, paint, serif = true)
        textCentered(canvas, "Tháng ${dayInfo.date.monthValue} - ${dayInfo.date.year}", 292f, 1082f, 30f, colors.muted, false, paint)
        textCentered(canvas, "Tháng ${dayInfo.lunar.month} - ${dayInfo.lunar.year}", 788f, 1082f, 30f, colors.muted, false, paint)
        if (dayInfo.lunar.isLeapMonth) {
            textCentered(canvas, "THÁNG NHUẬN", 788f, 1120f, 20f, colors.accent, true, paint)
        }

        val hours = dayInfo.auspiciousHours.take(6).map {
            "${it.branch} (${it.startHour}-${it.endHour}h)"
        }
        textCentered(canvas, hours.take(3).joinToString("   "), 540f, 1230f, 24f, colors.ink, false, paint)
        textCentered(canvas, hours.drop(3).joinToString("   "), 540f, 1270f, 24f, colors.ink, false, paint)

        // Two live information cards.
        textCentered(canvas, "SỰ KIỆN SẮP TỚI", 290f, 1465f, 25f, colors.white, true, paint)
        textCentered(canvas, "THÔNG TIN NGÀY", 790f, 1465f, 25f, colors.white, true, paint)
        val eventTitle = upcomingEvent?.title ?: "Chưa có sự kiện"
        fitText(canvas, eventTitle, 82f, 1565f, 415f, 31f, colors.ink, true, paint)
        val eventDescription = upcomingEvent?.let {
            val remaining = ChronoUnit.DAYS.between(dayInfo.date, it.date).toInt()
            when {
                remaining < 0 -> "Ngày kỷ niệm đã qua"
                remaining == 0 -> "Diễn ra hôm nay"
                else -> "Còn $remaining ngày"
            }
        } ?: "Thêm ngày kỷ niệm gia đình"
        fitText(canvas, eventDescription, 82f, 1630f, 415f, 25f, colors.muted, false, paint)
        upcomingEvent?.let {
            fitText(canvas, CalendarFormat.solar(it.date), 82f, 1685f, 415f, 23f, colors.muted, false, paint)
        }

        textCentered(canvas, "Ngày ${dayInfo.dayCanChi}", 790f, 1555f, 27f, colors.ink, true, paint)
        textCentered(canvas, "Tháng ${dayInfo.monthCanChi}", 790f, 1615f, 25f, colors.ink, false, paint)
        textCentered(canvas, "Năm ${dayInfo.yearCanChi}", 790f, 1670f, 25f, colors.ink, false, paint)
        textCentered(canvas, "Tiết ${dayInfo.solarTerm}", 790f, 1710f, 23f, colors.accent, true, paint)

        val tetDate = runCatching {
            var next = com.lichvannien.giapha.core.calendar.LunarCalendar.lunarToSolar(
                com.lichvannien.giapha.core.calendar.LunarDate(dayInfo.lunar.year, 1, 1, false)
            )
            if (next.isBefore(dayInfo.date)) {
                next = com.lichvannien.giapha.core.calendar.LunarCalendar.lunarToSolar(
                    com.lichvannien.giapha.core.calendar.LunarDate(dayInfo.lunar.year + 1, 1, 1, false)
                )
            }
            next
        }.getOrNull()
        val daysToTet = tetDate?.let { max(0, ChronoUnit.DAYS.between(dayInfo.date, it).toInt()) }
        val tetText = daysToTet?.let { if (it == 0) "CHÚC MỪNG NĂM MỚI" else "CÒN $it NGÀY NỮA TỚI TẾT NGUYÊN ĐÁN" }
            ?: "AN KHANG · SUM VẦY · HẠNH PHÚC"
        fitCentered(canvas, tetText, 540f, 1845f, 830f, 34f, colors.white, true, paint)

        val quote = listOf(
            "Gia đình là nơi ta luôn có thể trở về.",
            "Sống chậm lại để nghe rõ hơn tiếng lòng.",
            "Mỗi ngày là một khởi đầu an lành.",
            "Gìn giữ truyền thống, kết nối các thế hệ."
        )[dayInfo.date.dayOfYear % 4]
        textCentered(canvas, quote, 540f, 2050f, 29f, colors.muted, false, paint, serif = true, italic = true)
        text(canvas, "LỊCH VẠN NIÊN & GIA PHẢ VIỆT", 90f, 2310f, 25f, colors.ink, true, paint)
        text(canvas, CalendarFormat.solar(dayInfo.date), 790f, 2310f, 24f, colors.muted, false, paint)
        return bitmap
    }

    private fun text(c: Canvas, value: String, x: Float, y: Float, size: Float, color: Int, bold: Boolean, p: Paint) {
        p.color = color; p.textSize = size; p.typeface = Typeface.create("sans-serif", if (bold) Typeface.BOLD else Typeface.NORMAL)
        c.drawText(value, x, y, p)
    }

    private fun textCentered(c: Canvas, value: String, center: Float, y: Float, size: Float, color: Int, bold: Boolean, p: Paint, serif: Boolean = false, italic: Boolean = false) {
        p.color = color; p.textSize = size
        val family = if (serif) "serif" else "sans-serif"
        val style = (if (bold) Typeface.BOLD else Typeface.NORMAL) or (if (italic) Typeface.ITALIC else 0)
        p.typeface = Typeface.create(family, style)
        c.drawText(value, center - p.measureText(value) / 2f, y, p)
    }

    private fun fitText(c: Canvas, value: String, x: Float, y: Float, maxWidth: Float, size: Float, color: Int, bold: Boolean, p: Paint) {
        p.color = color; p.textSize = size; p.typeface = Typeface.create("sans-serif", if (bold) Typeface.BOLD else Typeface.NORMAL)
        while (p.measureText(value) > maxWidth && p.textSize > 18f) p.textSize -= 1f
        val shown = if (p.measureText(value) <= maxWidth) value else {
            var end = value.length
            while (end > 1 && p.measureText(value.substring(0, end) + "…") > maxWidth) end--
            value.substring(0, end).trimEnd() + "…"
        }
        c.drawText(shown, x, y, p)
    }

    private fun fitCentered(c: Canvas, value: String, center: Float, y: Float, maxWidth: Float, size: Float, color: Int, bold: Boolean, p: Paint) {
        p.color = color; p.textSize = size; p.typeface = Typeface.create("sans-serif", if (bold) Typeface.BOLD else Typeface.NORMAL)
        while (p.measureText(value) > maxWidth && p.textSize > 19f) p.textSize -= 1f
        c.drawText(value, center - p.measureText(value) / 2f, y, p)
    }
}
