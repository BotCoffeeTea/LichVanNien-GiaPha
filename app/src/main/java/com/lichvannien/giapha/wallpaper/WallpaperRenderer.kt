package com.lichvannien.giapha.wallpaper

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import com.lichvannien.giapha.core.calendar.DayInfo
import java.time.LocalTime
import java.util.Locale
import kotlin.math.max

data class WallpaperEvent(val title: String, val date: java.time.LocalDate)

/**
 * Draws live calendar data over the supplied, unmodified Vietnamese heritage
 * wallpaper template. Coordinates use a 1080x2400 design canvas and scale to
 * the requested output size.
 */
object WallpaperRenderer {
    private const val DESIGN_WIDTH = 1080f
    private const val DESIGN_HEIGHT = 2400f
    private const val NAVY = 0xFF102A45.toInt()
    private const val RED = 0xFFAD211D.toInt()
    private const val BROWN = 0xFF5C351F.toInt()
    private const val WHITE = 0xFFFFF5DC.toInt()

    fun render(
        template: Bitmap,
        dayInfo: DayInfo,
        upcomingEvents: List<WallpaperEvent>,
        daysUntilTet: Long,
        time: LocalTime = LocalTime.now(),
        width: Int = 1080,
        height: Int = 2400,
    ): Bitmap {
        require(width > 0 && height > 0) { "Kích thước ảnh không hợp lệ" }

        val output = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(
            template,
            null,
            RectF(0f, 0f, DESIGN_WIDTH, DESIGN_HEIGHT),
            paint,
        )
        canvas.save()
        canvas.scale(width / DESIGN_WIDTH, height / DESIGN_HEIGHT)

        val text = Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
            textAlign = Paint.Align.LEFT
            typeface = Typeface.create("serif", Typeface.NORMAL)
        }

        // Open upper area: brand, weekday, clock and solar month.
        text.color = RED
        text.typeface = Typeface.create("serif", Typeface.BOLD)
        text.textSize = 34f
        centered(canvas, "LỊCH VẠN NIÊN  ·  GIA PHẢ VIỆT", 540f, 158f, 800f, text, 25f)

        text.color = NAVY
        text.textSize = 48f
        centered(canvas, dayInfo.weekday.replaceFirstChar { it.uppercase() }, 540f, 275f, 850f, text, 32f)

        text.typeface = Typeface.create("sans-serif", Typeface.BOLD)
        text.textSize = 210f
        centered(
            canvas,
            String.format(Locale.ROOT, "%02d:%02d", time.hour, time.minute),
            540f, 545f, 900f, text, 120f,
        )

        text.color = BROWN
        text.typeface = Typeface.create("serif", Typeface.BOLD)
        text.textSize = 48f
        centered(canvas, "Tháng ${dayInfo.date.monthValue}  ·  ${dayInfo.date.year}", 540f, 650f, 850f, text, 30f)

        // Red title plaque and the two-column solar/lunar calendar panel.
        text.color = WHITE
        text.textSize = 57f
        centered(canvas, dayInfo.weekday.replaceFirstChar { it.uppercase() }, 540f, 790f, 600f, text, 34f)

        text.color = NAVY
        text.textSize = 43f
        centered(canvas, "Dương Lịch", 270f, 900f, 390f, text, 28f)
        text.color = RED
        centered(canvas, "Âm Lịch", 810f, 900f, 390f, text, 28f)

        text.typeface = Typeface.create("serif", Typeface.BOLD)
        text.textSize = 155f
        text.color = NAVY
        centered(canvas, dayInfo.date.dayOfMonth.toString(), 270f, 1055f, 390f, text, 90f)
        text.color = RED
        centered(canvas, dayInfo.lunar.day.toString(), 810f, 1055f, 390f, text, 90f)

        text.typeface = Typeface.create("serif", Typeface.BOLD)
        text.textSize = 38f
        text.color = BROWN
        centered(canvas, "Tháng ${dayInfo.date.monthValue} - ${dayInfo.date.year}", 270f, 1120f, 430f, text, 24f)
        val lunarMonth = buildString {
            append("Tháng ${dayInfo.lunar.month} - ${dayInfo.lunar.year}")
            if (dayInfo.lunar.isLeapMonth) append(" (nhuận)")
        }
        centered(canvas, lunarMonth, 810f, 1120f, 430f, text, 23f)

        text.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        text.textSize = 29f
        text.color = NAVY
        val hours = dayInfo.auspiciousHours.take(6).map {
            "${it.branch} (${it.startHour}-${it.endHour}h)"
        }
        centered(canvas, hours.take(3).joinToString("   "), 540f, 1245f, 930f, text, 20f)
        centered(canvas, hours.drop(3).joinToString("   "), 540f, 1290f, 930f, text, 20f)

        // The two navy plaques and their information columns.
        text.color = WHITE
        text.typeface = Typeface.create("serif", Typeface.BOLD)
        text.textSize = 31f
        centered(canvas, "SỰ KIỆN SẮP TỚI", 300f, 1425f, 440f, text, 20f)
        centered(canvas, "THÔNG TIN NGÀY", 820f, 1425f, 400f, text, 20f)

        text.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        text.textSize = 29f
        text.color = NAVY
        val events = upcomingEvents.take(3)
        if (events.isEmpty()) {
            centered(canvas, "Chưa có sự kiện", 300f, 1535f, 430f, text, 22f)
        } else {
            events.forEachIndexed { index, event ->
                val baseline = 1515f + index * 68f
                val remaining = java.time.temporal.ChronoUnit.DAYS.between(dayInfo.date, event.date)
                    .coerceAtLeast(0)
                fitted(canvas, event.title, 92f, baseline, 300f, text, 19f)
                text.textAlign = Paint.Align.RIGHT
                fitted(canvas, "${remaining} ngày", 520f, baseline, 145f, text, 17f)
                text.textAlign = Paint.Align.LEFT
            }
        }

        text.color = NAVY
        text.textSize = 29f
        centered(canvas, "Ngày ${dayInfo.dayCanChi}", 820f, 1515f, 390f, text, 22f)
        centered(canvas, "Tháng ${dayInfo.monthCanChi}", 820f, 1575f, 390f, text, 22f)
        centered(canvas, "Năm ${dayInfo.yearCanChi}", 820f, 1635f, 390f, text, 22f)
        text.color = RED
        centered(canvas, "Tiết ${dayInfo.solarTerm}", 820f, 1690f, 390f, text, 22f)

        // Countdown ribbon.
        text.color = WHITE
        text.typeface = Typeface.create("serif", Typeface.BOLD)
        text.textSize = 39f
        val tetMessage = if (daysUntilTet == 0L) {
            "Hôm nay là Tết Nguyên Đán"
        } else {
            "Còn $daysUntilTet ngày nữa tới Tết Nguyên Đán"
        }
        centered(canvas, tetMessage, 540f, 1770f, 820f, text, 23f)

        canvas.restore()
        return output
    }

    private fun centered(
        canvas: Canvas,
        value: String,
        centerX: Float,
        baseline: Float,
        maxWidth: Float,
        paint: Paint,
        minSize: Float,
    ) {
        val previousAlign = paint.textAlign
        paint.textAlign = Paint.Align.CENTER
        val previousSize = paint.textSize
        if (paint.measureText(value) > maxWidth) {
            paint.textSize = max(minSize, previousSize * maxWidth / paint.measureText(value))
        }
        canvas.drawText(value, centerX, baseline, paint)
        paint.textSize = previousSize
        paint.textAlign = previousAlign
    }

    private fun fitted(
        canvas: Canvas,
        value: String,
        x: Float,
        baseline: Float,
        maxWidth: Float,
        paint: Paint,
        minSize: Float,
    ) {
        val previousSize = paint.textSize
        if (paint.measureText(value) > maxWidth) {
            paint.textSize = max(minSize, previousSize * maxWidth / paint.measureText(value))
        }
        canvas.drawText(value, x, baseline, paint)
        paint.textSize = previousSize
    }
}
