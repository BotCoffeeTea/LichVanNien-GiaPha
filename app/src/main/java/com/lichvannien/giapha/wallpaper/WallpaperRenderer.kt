package com.lichvannien.giapha.wallpaper

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.util.Base64
import com.caverock.androidsvg.SVG
import com.lichvannien.giapha.core.calendar.CalendarFormat
import com.lichvannien.giapha.core.calendar.DayInfo
import com.lichvannien.giapha.core.calendar.LunarCalendar
import com.lichvannien.giapha.core.calendar.LunarDate
import com.lichvannien.giapha.data.model.WallpaperTemplate
import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class WallpaperEvent(val title: String, val date: LocalDate)

/**
 * The wallpaper is a composition of repository-owned, static Vietnamese heritage artwork
 * and date-dependent information. The operating system draws its own clock/status controls.
 * Only the calendar/event text is rendered here, so daily refreshes never flatten or replace
 * the paper texture, temple illustration, clouds, plum blossoms, lotus flowers or borders.
 */
object WallpaperRenderer {
    private data class Palette(
        val ink: Int,
        val red: Int,
        val muted: Int,
        val cream: Int,
        val cardInk: Int,
    )

    private fun palette(template: WallpaperTemplate): Palette = when (template) {
        WallpaperTemplate.GIAY_DO -> Palette(
            ink = 0xFF102239.toInt(),
            red = 0xFFA52624.toInt(),
            muted = 0xFF76502F.toInt(),
            cream = 0xFFF8F0DC.toInt(),
            cardInk = 0xFF102239.toInt(),
        )
        WallpaperTemplate.HOANG_GIA -> Palette(
            ink = 0xFF102239.toInt(),
            red = 0xFF8E211E.toInt(),
            muted = 0xFF65451F.toInt(),
            cream = 0xFFFFF0CF.toInt(),
            cardInk = 0xFF102239.toInt(),
        )
        WallpaperTemplate.DONG_SON -> Palette(
            ink = 0xFFF8F0DC.toInt(),
            red = 0xFFE9C98E.toInt(),
            muted = 0xFFF0DDB8.toInt(),
            cream = 0xFFF8F0DC.toInt(),
            cardInk = 0xFF102239.toInt(),
        )
        WallpaperTemplate.TOI_GIAN -> Palette(
            ink = 0xFF102239.toInt(),
            red = 0xFFA52624.toInt(),
            muted = 0xFF76502F.toInt(),
            cream = 0xFFFFF8E6.toInt(),
            cardInk = 0xFF102239.toInt(),
        )
    }

    private fun assetFor(template: WallpaperTemplate): String = when (template) {
        WallpaperTemplate.GIAY_DO -> "wallpapers/giay-do-template.webp.b64"
        WallpaperTemplate.HOANG_GIA -> "wallpapers/royal.svg"
        WallpaperTemplate.DONG_SON -> "wallpapers/dong-son.svg"
        WallpaperTemplate.TOI_GIAN -> "wallpapers/minimal.svg"
    }

    fun render(
        context: Context,
        dayInfo: DayInfo,
        upcomingEvents: List<WallpaperEvent>,
        template: WallpaperTemplate = WallpaperTemplate.GIAY_DO,
        width: Int = 1080,
        height: Int = 2400,
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.scale(width / 1080f, height / 2400f)
        val colors = palette(template)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG)

        // Giấy dó uses the exact supplied raster artwork. Other themes retain their SVG assets.
        if (template == WallpaperTemplate.GIAY_DO) {
            val encoded = context.assets.open(assetFor(template)).bufferedReader().use { it.readText() }
            val bytes = Base64.decode(encoded, Base64.DEFAULT)
            val background = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                ?: error("Không thể giải mã ảnh nền Giấy dó")
            canvas.drawBitmap(background, null, RectF(0f, 0f, 1080f, 2400f), paint)
            background.recycle()
        } else {
            SVG.getFromAsset(context.assets, assetFor(template))
                .renderToCanvas(canvas, RectF(0f, 0f, 1080f, 2400f))
        }

        // Android owns the live lock-screen clock. No clock or date is painted into the top area.
        textCentered(canvas, dayInfo.weekday, 540f, 970f, 48f, colors.cream, true, paint, serif = true)

        // Solar and lunar date panel.
        textCentered(canvas, "DƯƠNG LỊCH", 292f, 1100f, 34f, colors.ink, true, paint, serif = true)
        textCentered(canvas, "ÂM LỊCH", 788f, 1100f, 34f, colors.ink, true, paint, serif = true)
        textCentered(canvas, dayInfo.date.dayOfMonth.toString(), 292f, 1260f, 150f, colors.red, true, paint, serif = true)
        textCentered(canvas, dayInfo.lunar.day.toString(), 788f, 1260f, 150f, colors.ink, true, paint, serif = true)
        textCentered(
            canvas,
            "Tháng ${dayInfo.date.monthValue} - ${dayInfo.date.year}",
            292f,
            1350f,
            31f,
            colors.muted,
            true,
            paint,
            serif = true,
        )
        val lunarMonth = "Tháng ${dayInfo.lunar.month}${if (dayInfo.lunar.isLeapMonth) " nhuận" else ""} - ${dayInfo.lunar.year}"
        textCentered(canvas, lunarMonth, 788f, 1350f, 30f, colors.muted, true, paint, serif = true)

        val hours = dayInfo.auspiciousHours.take(6).map { hour ->
            val end = if (hour.endHour == 0) "00" else "%02d".format(hour.endHour)
            "${hour.branch} (${hour.startHour.toString().padStart(2, '0')}-${end}h)"
        }
        textCentered(canvas, hours.take(3).joinToString("   "), 540f, 1535f, 27f, colors.ink, false, paint)
        textCentered(canvas, hours.drop(3).joinToString("   "), 540f, 1600f, 27f, colors.ink, false, paint)

        // Upcoming family events: three rows, populated from EventRepository.
        textCentered(canvas, "Sự Kiện Sắp Tới", 283f, 1770f, 32f, colors.cream, true, paint, serif = true)
        textCentered(canvas, "Thông Tin Ngày", 797f, 1770f, 32f, colors.cream, true, paint, serif = true)

        if (upcomingEvents.isEmpty()) {
            fitText(canvas, "Chưa có sự kiện", 82f, 1890f, 420f, 29f, colors.ink, true, paint, serif = true)
            fitText(canvas, "Thêm ngày kỷ niệm gia đình", 82f, 1960f, 420f, 23f, colors.muted, false, paint)
        } else {
            upcomingEvents.take(3).forEachIndexed { index, event ->
                val baseline = 1890f + index * 65f
                val remaining = ChronoUnit.DAYS.between(dayInfo.date, event.date).coerceAtLeast(0)
                fitText(canvas, event.title, 82f, baseline, 315f, 27f, colors.ink, true, paint, serif = true)
                textRight(canvas, "${remaining} ngày", 490f, baseline, 25f, colors.ink, true, paint)
            }
        }

        textCentered(canvas, "Ngày ${dayInfo.dayCanChi}", 797f, 1890f, 29f, colors.ink, true, paint, serif = true)
        textCentered(canvas, "Tháng ${dayInfo.monthCanChi}", 797f, 1960f, 27f, colors.ink, false, paint, serif = true)
        textCentered(canvas, "Năm ${dayInfo.yearCanChi}", 797f, 2020f, 27f, colors.ink, false, paint, serif = true)
        fitCentered(canvas, "Tiết ${dayInfo.solarTerm}", 797f, 2070f, 410f, 25f, colors.red, true, paint, serif = true)

        // Countdown to the next lunar new year.
        val nextTet = runCatching {
            val thisYearTet = LunarCalendar.lunarToSolar(LunarDate(dayInfo.lunar.year, 1, 1, false))
            if (thisYearTet.isBefore(dayInfo.date)) {
                LunarCalendar.lunarToSolar(LunarDate(dayInfo.lunar.year + 1, 1, 1, false))
            } else {
                thisYearTet
            }
        }.getOrNull()
        val daysToTet = nextTet?.let { ChronoUnit.DAYS.between(dayInfo.date, it).coerceAtLeast(0) }
        val tetLabel = when (daysToTet) {
            0L -> "CHÚC MỪNG NĂM MỚI"
            null -> "AN KHANG  ·  SUM VẦY  ·  HẠNH PHÚC"
            else -> "Còn $daysToTet ngày nữa tới Tết Nguyên Đán"
        }
        fitCentered(canvas, tetLabel, 540f, 2205f, 825f, 34f, colors.cream, true, paint, serif = true)

        return bitmap
    }

    private fun text(
        canvas: Canvas, value: String, x: Float, y: Float, size: Float,
        color: Int, bold: Boolean, paint: Paint, serif: Boolean = false,
    ) {
        configure(paint, size, color, bold, serif)
        canvas.drawText(value, x, y, paint)
    }

    private fun textCentered(
        canvas: Canvas, value: String, center: Float, y: Float, size: Float,
        color: Int, bold: Boolean, paint: Paint, serif: Boolean = false,
    ) {
        configure(paint, size, color, bold, serif)
        canvas.drawText(value, center - paint.measureText(value) / 2f, y, paint)
    }

    private fun textRight(
        canvas: Canvas, value: String, right: Float, y: Float, size: Float,
        color: Int, bold: Boolean, paint: Paint,
    ) {
        configure(paint, size, color, bold, false)
        canvas.drawText(value, right - paint.measureText(value), y, paint)
    }

    private fun fitText(
        canvas: Canvas, value: String, x: Float, y: Float, maxWidth: Float, size: Float,
        color: Int, bold: Boolean, paint: Paint, serif: Boolean = false,
    ) {
        configure(paint, size, color, bold, serif)
        while (paint.measureText(value) > maxWidth && paint.textSize > 18f) paint.textSize -= 1f
        val shown = if (paint.measureText(value) <= maxWidth) value else {
            var end = value.length
            while (end > 1 && paint.measureText(value.substring(0, end) + "…") > maxWidth) end--
            value.substring(0, end).trimEnd() + "…"
        }
        canvas.drawText(shown, x, y, paint)
    }

    private fun fitCentered(
        canvas: Canvas, value: String, center: Float, y: Float, maxWidth: Float, size: Float,
        color: Int, bold: Boolean, paint: Paint, serif: Boolean = false,
    ) {
        configure(paint, size, color, bold, serif)
        while (paint.measureText(value) > maxWidth && paint.textSize > 18f) paint.textSize -= 1f
        canvas.drawText(value, center - paint.measureText(value) / 2f, y, paint)
    }

    private fun configure(paint: Paint, size: Float, color: Int, bold: Boolean, serif: Boolean) {
        paint.color = color
        paint.textSize = size
        paint.typeface = Typeface.create(
            if (serif) "serif" else "sans-serif",
            if (bold) Typeface.BOLD else Typeface.NORMAL,
        )
    }
}
