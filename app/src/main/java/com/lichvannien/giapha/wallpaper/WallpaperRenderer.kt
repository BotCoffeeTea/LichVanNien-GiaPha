package com.lichvannien.giapha.wallpaper

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.util.Base64
import com.caverock.androidsvg.SVG
import com.lichvannien.giapha.core.calendar.DayInfo
import com.lichvannien.giapha.core.calendar.LunarCalendar
import com.lichvannien.giapha.core.calendar.LunarDate
import com.lichvannien.giapha.data.model.EventKind
import com.lichvannien.giapha.data.model.WallpaperTemplate
import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class WallpaperEvent(
    val title: String,
    val date: LocalDate,
    val kind: EventKind = EventKind.PERSONAL,
)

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
    )

    private fun palette(template: WallpaperTemplate): Palette = when (template) {
        WallpaperTemplate.CUSTOM, WallpaperTemplate.GIAY_DO -> Palette(
            ink = 0xFF102239.toInt(),
            red = 0xFFA52624.toInt(),
            muted = 0xFF76502F.toInt(),
            cream = 0xFFF8F0DC.toInt(),
        )
        WallpaperTemplate.HOANG_GIA -> Palette(
            ink = 0xFF102239.toInt(),
            red = 0xFF8E211E.toInt(),
            muted = 0xFF65451F.toInt(),
            cream = 0xFFFFF0CF.toInt(),
        )
        WallpaperTemplate.DONG_SON -> Palette(
            ink = 0xFF102239.toInt(),
            red = 0xFFA52624.toInt(),
            muted = 0xFF76502F.toInt(),
            cream = 0xFFF8F0DC.toInt(),
        )
        WallpaperTemplate.TOI_GIAN -> Palette(
            ink = 0xFF102239.toInt(),
            red = 0xFFA52624.toInt(),
            muted = 0xFF76502F.toInt(),
            cream = 0xFFFFF8E6.toInt(),
        )
    }

    private fun assetFor(template: WallpaperTemplate): String = when (template) {
        WallpaperTemplate.CUSTOM -> error("Custom artwork is stored locally")
        WallpaperTemplate.GIAY_DO -> "wallpapers/giay-do-template.webp.b64"
        WallpaperTemplate.HOANG_GIA -> "wallpapers/royal.svg"
        WallpaperTemplate.DONG_SON -> "wallpapers/dong-son.svg"
        WallpaperTemplate.TOI_GIAN -> "wallpapers/minimal.svg"
    }

    /** Geometry of the printable panels, measured against each artwork template. */
    private data class Layout(
        val brandBaseline: Float,
        val ornamentY: Float?,
        val plaque: Boolean,
        val plaqueCenterY: Float,
        val headingsBaseline: Float,
        val numbersBaseline: Float,
        val numbersSize: Float,
        val monthsBaseline: Float,
        val hoursBaseline1: Float,
        val hoursBaseline2: Float,
        val navyCenterY: Float,
        val leftPanelCenterX: Float,
        val rightPanelCenterX: Float,
        val leftColumnX: Float,
        val rightColumnX: Float,
        val iconLeft: Float,
        val titleLeft: Float,
        val countRight: Float,
        val eventsStartBaseline: Float,
        val eventsRowSpacing: Float,
        val rightStartBaseline: Float,
        val rightRowSpacing: Float,
        val bannerBaseline: Float,
    )

    /** Supplied raster Giấy dó artwork: its panels sit slightly higher than the vector themes. */
    private val rasterLayout = Layout(
        brandBaseline = 168f,
        ornamentY = 212f,
        plaque = true,
        plaqueCenterY = 756f,
        headingsBaseline = 880f,
        numbersBaseline = 1080f,
        numbersSize = 225f,
        monthsBaseline = 1148f,
        hoursBaseline1 = 1238f,
        hoursBaseline2 = 1288f,
        navyCenterY = 1416f,
        leftPanelCenterX = 310f,
        rightPanelCenterX = 836f,
        leftColumnX = 298f,
        rightColumnX = 788f,
        iconLeft = 120f,
        titleLeft = 168f,
        countRight = 500f,
        eventsStartBaseline = 1490f,
        eventsRowSpacing = 56f,
        rightStartBaseline = 1490f,
        rightRowSpacing = 58f,
        bannerBaseline = 1774f,
    )

    private val vectorLayout = Layout(
        brandBaseline = 232f,
        ornamentY = null,
        plaque = false,
        plaqueCenterY = 0f,
        headingsBaseline = 880f,
        numbersBaseline = 1075f,
        numbersSize = 210f,
        monthsBaseline = 1140f,
        hoursBaseline1 = 1248f,
        hoursBaseline2 = 1298f,
        navyCenterY = 1451f,
        leftPanelCenterX = 283f,
        rightPanelCenterX = 797f,
        leftColumnX = 298f,
        rightColumnX = 788f,
        iconLeft = 88f,
        titleLeft = 136f,
        countRight = 494f,
        eventsStartBaseline = 1530f,
        eventsRowSpacing = 60f,
        rightStartBaseline = 1532f,
        rightRowSpacing = 60f,
        bannerBaseline = 1849f,
    )

    fun render(
        context: Context,
        dayInfo: DayInfo,
        upcomingEvents: List<WallpaperEvent>,
        template: WallpaperTemplate = WallpaperTemplate.GIAY_DO,
        width: Int = 1080,
        height: Int = 2400,
    ): Bitmap {
        // Same 9:20 family (including the 270 x 600 template previews): draw directly.
        if (width.toLong() * 2400L == height.toLong() * 1080L) {
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            canvas.scale(width / 1080f, height / 2400f)
            drawPortraitComposition(
                context, canvas, newPaint(), dayInfo, upcomingEvents, template,
            )
            return bitmap
        }

        // Other frames compose from the canonical portrait artwork, scaled uniformly so
        // the background, seal and every text line keep their proportions.
        val base = Bitmap.createBitmap(1080, 2400, Bitmap.Config.ARGB_8888)
        drawPortraitComposition(
            context, Canvas(base), newPaint(), dayInfo, upcomingEvents, template,
        )
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = newPaint()
        val scaledHeight = 2400f * width / 1080f
        val backdrop = if (template == WallpaperTemplate.CUSTOM) WallpaperTemplate.GIAY_DO else template
        when {
            width > height -> {
                drawArtworkCover(context, canvas, paint, backdrop, width, height)
                val cardWidth = 1080f * height / 2400f
                val left = (width - cardWidth) / 2f
                canvas.drawBitmap(
                    base, null, RectF(left, 0f, left + cardWidth, height.toFloat()), paint,
                )
                drawCardBorder(canvas, paint, RectF(left + 2f, 2f, left + cardWidth - 2f, height - 2f))
            }
            scaledHeight >= height -> {
                canvas.drawBitmap(
                    base, null, RectF(0f, 0f, width.toFloat(), scaledHeight), paint,
                )
            }
            else -> {
                drawArtworkCover(context, canvas, paint, backdrop, width, height)
                val top = (height - scaledHeight) / 2f
                canvas.drawBitmap(
                    base, null, RectF(0f, top, width.toFloat(), top + scaledHeight), paint,
                )
                drawCardBorder(canvas, paint, RectF(2f, top + 2f, width - 2f, top + scaledHeight - 2f))
            }
        }
        base.recycle()
        return bitmap
    }

    private fun newPaint() = Paint(
        Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG or Paint.FILTER_BITMAP_FLAG,
    )

    private fun drawCardBorder(canvas: Canvas, paint: Paint, rect: RectF) {
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 4f
        paint.color = 0xFFA52624.toInt()
        canvas.drawRect(rect, paint)
        paint.style = Paint.Style.FILL
    }

    /** Draws the artwork scaled uniformly to cover an arbitrary frame, centered and cropped. */
    private fun drawArtworkCover(
        context: Context,
        canvas: Canvas,
        paint: Paint,
        template: WallpaperTemplate,
        width: Int,
        height: Int,
    ) {
        val scale = maxOf(width / 1080f, height / 2400f)
        val save = canvas.save()
        canvas.translate((width - 1080f * scale) / 2f, (height - 2400f * scale) / 2f)
        canvas.scale(scale, scale)
        paint.style = Paint.Style.FILL
        paint.alpha = 255
        paint.clearShadowLayer()
        drawArtwork(context, canvas, paint, template)
        canvas.restoreToCount(save)
    }

    /** Draws the full 1080 x 2400 composition in its canonical coordinates. */
    private fun drawPortraitComposition(
        context: Context,
        canvas: Canvas,
        paint: Paint,
        dayInfo: DayInfo,
        upcomingEvents: List<WallpaperEvent>,
        template: WallpaperTemplate,
    ) {
        if (template == WallpaperTemplate.CUSTOM) {
            val saved = PhotoStore.load(context)
            if (saved != null) {
                canvas.drawBitmap(saved.photo, null, RectF(0f, 0f, 1080f, 2400f), paint)
                drawLines(canvas, paint, lines(dayInfo, upcomingEvents), saved.styles, placeholders = false)
                return
            }
        }
        // A missing or unreadable photo falls back to the Giấy dó theme instead of failing.
        val theme = if (template == WallpaperTemplate.CUSTOM) WallpaperTemplate.GIAY_DO else template
        val colors = palette(theme)
        val layout = if (theme == WallpaperTemplate.GIAY_DO) rasterLayout else vectorLayout
        drawArtwork(context, canvas, paint, theme)

        // Leave room for the system clock.
        textCentered(
            canvas, "LỊCH VẠN NIÊN  ·  GIA PHẢ VIỆT", 540f, layout.brandBaseline, 34f,
            colors.red, true, paint, maxWidth = 820f,
        )
        layout.ornamentY?.let { drawLotusRule(canvas, paint, colors.red, it) }
        if (layout.plaque) {
            textCentered(
                canvas, dayInfo.weekday, 540f, layout.plaqueCenterY + 18f, 50f,
                colors.cream, true, paint, maxWidth = 480f,
            )
        }

        // Solar and lunar date panel.
        textCentered(canvas, "Dương Lịch", layout.leftColumnX, layout.headingsBaseline, 40f, colors.ink, true, paint)
        textCentered(canvas, "Âm Lịch", layout.rightColumnX, layout.headingsBaseline, 40f, colors.ink, true, paint)
        fitCentered(
            canvas, dayInfo.date.dayOfMonth.toString(), layout.leftColumnX, layout.numbersBaseline,
            400f, layout.numbersSize, colors.ink, true, paint,
        )
        fitCentered(
            canvas, dayInfo.lunar.day.toString(), layout.rightColumnX, layout.numbersBaseline,
            400f, layout.numbersSize, colors.red, true, paint,
        )
        textCentered(
            canvas, "Tháng ${dayInfo.date.monthValue} - ${dayInfo.date.year}", layout.leftColumnX,
            layout.monthsBaseline, 36f, colors.muted, true, paint, maxWidth = 430f,
        )
        val lunarMonth = "Tháng ${dayInfo.lunar.month}${if (dayInfo.lunar.isLeapMonth) " nhuận" else ""} - ${dayInfo.lunar.year}"
        textCentered(
            canvas, lunarMonth, layout.rightColumnX, layout.monthsBaseline, 36f,
            colors.muted, true, paint, maxWidth = 430f,
        )

        val hours = dayInfo.auspiciousHours.take(6).map { hour ->
            "${hour.branch} (${hour.startHour}-${hour.endHour}h)"
        }
        textCentered(
            canvas, hours.take(3).joinToString(", "), 540f, layout.hoursBaseline1, 28f,
            colors.ink, false, paint, serif = false, maxWidth = 880f,
        )
        textCentered(
            canvas, hours.drop(3).joinToString(", "), 540f, layout.hoursBaseline2, 28f,
            colors.ink, false, paint, serif = false, maxWidth = 880f,
        )

        // Upcoming family events: three rows, populated from EventRepository.
        textCentered(
            canvas, "Sự Kiện Sắp Tới", layout.leftPanelCenterX, layout.navyCenterY + 11f, 30f,
            colors.cream, true, paint, maxWidth = 330f,
        )
        textCentered(
            canvas, "Ngày ${dayInfo.dayCanChi}", layout.rightPanelCenterX, layout.navyCenterY + 11f,
            30f, colors.cream, true, paint, maxWidth = 320f,
        )

        val events = upcomingEvents.take(3)
        if (events.isEmpty()) {
            fitText(
                canvas, "Chưa có sự kiện", layout.titleLeft, layout.eventsStartBaseline, 300f, 28f,
                colors.ink, true, paint,
            )
            fitText(
                canvas, "Thêm ngày kỷ niệm gia đình", layout.iconLeft,
                layout.eventsStartBaseline + layout.eventsRowSpacing,
                layout.countRight - layout.iconLeft, 23f, colors.muted, false, paint,
            )
        } else {
            events.forEachIndexed { index, event ->
                val baseline = layout.eventsStartBaseline + index * layout.eventsRowSpacing
                drawEventIcon(
                    canvas, paint, event.kind, layout.iconLeft, baseline - 40f, 38f,
                    colors.red, colors.cream,
                )
                fitText(
                    canvas, event.title, layout.titleLeft, baseline,
                    layout.countRight - layout.titleLeft - 110f, 30f, colors.ink, true, paint,
                )
                val remaining = ChronoUnit.DAYS.between(dayInfo.date, event.date).coerceAtLeast(0)
                textRight(
                    canvas, "$remaining Ngày", layout.countRight, baseline, 26f,
                    colors.ink, false, paint, serif = false,
                )
            }
        }

        textCentered(
            canvas, "Tháng ${dayInfo.monthCanChi}", layout.rightPanelCenterX, layout.rightStartBaseline,
            32f, colors.ink, true, paint, maxWidth = 320f,
        )
        textCentered(
            canvas, "Năm ${dayInfo.yearCanChi}", layout.rightPanelCenterX,
            layout.rightStartBaseline + layout.rightRowSpacing, 32f, colors.ink, true, paint,
            maxWidth = 320f,
        )
        textCentered(
            canvas, "Tiết ${dayInfo.solarTerm}", layout.rightPanelCenterX,
            layout.rightStartBaseline + 2f * layout.rightRowSpacing, 30f, colors.red, true, paint,
            maxWidth = 320f,
        )

        // Countdown to the next lunar new year.
        fitCentered(
            canvas, tetText(dayInfo), 540f, layout.bannerBaseline, 700f, 38f,
            colors.cream, true, paint, italic = true,
        )
    }

    private fun tetText(dayInfo: DayInfo): String {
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
        return tetLabel
    }

    /** Text of every custom line for one day. Null means the line has no content that day. */
    fun lines(day: DayInfo, events: List<WallpaperEvent>): Map<WallpaperLine, String?> {
        val hours = day.auspiciousHours.take(6).map { "${it.branch} (${it.startHour}-${it.endHour}h)" }
        val leap = if (day.lunar.isLeapMonth) " nhuận" else ""
        return mapOf(
            WallpaperLine.WEEKDAY to day.weekday,
            WallpaperLine.SOLAR_LABEL to "Dương lịch",
            WallpaperLine.SOLAR_DAY to day.date.dayOfMonth.toString(),
            WallpaperLine.SOLAR_MONTH to "Tháng ${day.date.monthValue} · ${day.date.year}",
            WallpaperLine.LUNAR_LABEL to "Âm lịch",
            WallpaperLine.LUNAR_DAY to day.lunar.day.toString(),
            WallpaperLine.LUNAR_MONTH to "Tháng ${day.lunar.month}$leap · ${day.lunar.year}",
            WallpaperLine.HOURS_1 to hours.take(3).joinToString(" · ").takeIf { it.isNotEmpty() },
            WallpaperLine.HOURS_2 to hours.drop(3).joinToString(" · ").takeIf { it.isNotEmpty() },
            WallpaperLine.EVENTS_TITLE to "Sự kiện sắp tới",
            WallpaperLine.EVENT_1 to (eventLine(day, events.getOrNull(0)) ?: "Chưa có sự kiện"),
            WallpaperLine.EVENT_2 to eventLine(day, events.getOrNull(1)),
            WallpaperLine.EVENT_3 to eventLine(day, events.getOrNull(2)),
            WallpaperLine.STEMS_DAY to "Ngày ${day.dayCanChi}",
            WallpaperLine.STEMS_MONTH to "Tháng ${day.monthCanChi}",
            WallpaperLine.STEMS_YEAR to "Năm ${day.yearCanChi}",
            WallpaperLine.STEMS_TERM to "Tiết ${day.solarTerm}",
            WallpaperLine.TET to tetText(day),
        )
    }

    private fun eventLine(day: DayInfo, event: WallpaperEvent?): String? {
        if (event == null) return null
        val days = ChronoUnit.DAYS.between(day.date, event.date).coerceAtLeast(0)
        return "${event.title.take(48)} · $days ngày"
    }

    private data class LineBox(val left: Float, val baseline: Float, val width: Float)

    private fun measureLine(paint: Paint, text: String, line: WallpaperLine, style: LineStyle): LineBox {
        paint.color = style.color
        paint.typeface = Typeface.create("serif", Typeface.BOLD)
        paint.textSize = line.defaultSize * style.scale
        val measured = paint.measureText(text)
        if (measured > MAX_LINE_WIDTH) {
            paint.textSize = paint.textSize * MAX_LINE_WIDTH / measured
        }
        val width = paint.measureText(text)
        val metrics = paint.fontMetrics
        val left = (style.x - width / 2f).coerceIn(10f, 1070f - width)
        val baseline = (style.y - (metrics.ascent + metrics.descent) / 2f)
            .coerceIn(6f - metrics.ascent, 2394f - metrics.descent)
        return LineBox(left, baseline, width)
    }

    /** Bounds of a line in 1080 x 2400 coordinates, used for selecting and highlighting it. */
    fun lineBounds(paint: Paint, text: String, line: WallpaperLine, style: LineStyle): RectF {
        val box = measureLine(paint, text, line, style)
        val metrics = paint.fontMetrics
        return RectF(box.left, box.baseline + metrics.ascent, box.left + box.width, box.baseline + metrics.descent)
    }

    /**
     * Draws every enabled line of the custom layout. When [placeholders] is true lines without
     * data that day are drawn faintly with their label so the editor can still place them.
     */
    fun drawLines(
        canvas: Canvas,
        paint: Paint,
        texts: Map<WallpaperLine, String?>,
        styles: Map<WallpaperLine, LineStyle>,
        placeholders: Boolean,
    ) {
        WallpaperLine.entries.forEach { line ->
            val style = (styles[line] ?: line.defaultStyle).clamped()
            if (!style.enabled) return@forEach
            val text = texts[line] ?: if (placeholders) "(${line.label})" else return@forEach
            val box = measureLine(paint, text, line, style)
            paint.alpha = if (texts[line] == null) 110 else 255
            paint.setShadowLayer(8f, 0f, 3f, 0x99000000.toInt())
            canvas.drawText(text, box.left, box.baseline, paint)
            paint.clearShadowLayer()
        }
        paint.alpha = 255
    }

    private const val MAX_LINE_WIDTH = 1010f

        private fun drawArtwork(context: Context, canvas: Canvas, paint: Paint, template: WallpaperTemplate) {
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
    }

    /** Thin rules with a small lotus mark, echoing the header ornament of the heritage mockups. */
    private fun drawLotusRule(canvas: Canvas, paint: Paint, color: Int, y: Float) {
        paint.color = color
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 3f
        canvas.drawLine(350f, y, 484f, y, paint)
        canvas.drawLine(596f, y, 730f, y, paint)
        canvas.drawOval(RectF(531f, y - 18f, 549f, y - 2f), paint)
        canvas.drawOval(RectF(517f, y - 10f, 535f, y + 6f), paint)
        canvas.drawOval(RectF(545f, y - 10f, 563f, y + 6f), paint)
        paint.style = Paint.Style.FILL
    }


    private fun drawEventIcon(
        canvas: Canvas,
        paint: Paint,
        kind: EventKind,
        left: Float,
        top: Float,
        size: Float,
        color: Int,
        paper: Int,
    ) {
        val right = left + size
        val bottom = top + size
        paint.style = Paint.Style.FILL
        paint.color = color
        when (kind) {
            EventKind.PERSONAL -> {
                canvas.drawRoundRect(RectF(left + 2f, top + size * 0.55f, right - 2f, bottom), 4f, 4f, paint)
                canvas.drawRoundRect(RectF(left + 7f, top + size * 0.34f, right - 7f, top + size * 0.55f), 3f, 3f, paint)
                for (i in 0 until 3) {
                    val cx = left + size * (0.25f + 0.25f * i)
                    canvas.drawRect(cx - 1.5f, top + 4f, cx + 1.5f, top + size * 0.32f, paint)
                    canvas.drawOval(RectF(cx - 3f, top, cx + 3f, top + 7f), paint)
                }
            }
            EventKind.MEMORIAL -> {
                val roof = Path().apply {
                    moveTo(left, top + size * 0.42f)
                    lineTo(left + size / 2f, top)
                    lineTo(right, top + size * 0.42f)
                    close()
                }
                canvas.drawPath(roof, paint)
                canvas.drawRect(left + 3f, top + size * 0.44f, right - 3f, top + size * 0.58f, paint)
                for (i in 0 until 3) {
                    val cx = left + size * (0.22f + 0.28f * i)
                    canvas.drawRect(cx - 2.5f, top + size * 0.58f, cx + 2.5f, bottom - 3f, paint)
                }
                canvas.drawRect(left, bottom - 3f, right, bottom, paint)
            }
            EventKind.OTHER -> {
                canvas.drawRect(left + 3f, top + size * 0.34f, right - 3f, bottom, paint)
                canvas.drawRect(left + 1f, top + size * 0.24f, right - 1f, top + size * 0.4f, paint)
                paint.color = paper
                canvas.drawRect(left + size / 2f - 2f, top + size * 0.24f, left + size / 2f + 2f, bottom, paint)
                paint.color = color
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 3f
                canvas.drawOval(RectF(left + 4f, top, left + size / 2f, top + size * 0.26f), paint)
                canvas.drawOval(RectF(left + size / 2f, top, right - 4f, top + size * 0.26f), paint)
                paint.strokeWidth = 0f
                paint.style = Paint.Style.FILL
            }
        }
    }

    private fun textCentered(
        canvas: Canvas, value: String, center: Float, baseline: Float, size: Float,
        color: Int, bold: Boolean, paint: Paint, serif: Boolean = true,
        maxWidth: Float? = null, italic: Boolean = false,
    ) {
        configure(paint, size, color, bold, serif, italic)
        if (maxWidth != null && paint.measureText(value) > maxWidth) {
            paint.textSize = size * maxWidth / paint.measureText(value)
        }
        canvas.drawText(value, center - paint.measureText(value) / 2f, baseline, paint)
    }

    private fun textRight(
        canvas: Canvas, value: String, right: Float, baseline: Float, size: Float,
        color: Int, bold: Boolean, paint: Paint, serif: Boolean = true,
    ) {
        configure(paint, size, color, bold, serif)
        canvas.drawText(value, right - paint.measureText(value), baseline, paint)
    }

    private fun fitText(
        canvas: Canvas, value: String, x: Float, baseline: Float, maxWidth: Float, size: Float,
        color: Int, bold: Boolean, paint: Paint, serif: Boolean = true,
    ) {
        configure(paint, size, color, bold, serif)
        while (paint.measureText(value) > maxWidth && paint.textSize > 18f) paint.textSize -= 1f
        val shown = if (paint.measureText(value) <= maxWidth) value else {
            var end = value.length
            while (end > 1 && paint.measureText(value.substring(0, end) + "…") > maxWidth) end--
            value.substring(0, end).trimEnd() + "…"
        }
        canvas.drawText(shown, x, baseline, paint)
    }

    private fun fitCentered(
        canvas: Canvas, value: String, center: Float, baseline: Float, maxWidth: Float,
        size: Float, color: Int, bold: Boolean, paint: Paint, italic: Boolean = false,
    ) {
        configure(paint, size, color, bold, true, italic)
        while (paint.measureText(value) > maxWidth && paint.textSize > 18f) paint.textSize -= 1f
        canvas.drawText(value, center - paint.measureText(value) / 2f, baseline, paint)
    }

    private fun configure(
        paint: Paint,
        size: Float,
        color: Int,
        bold: Boolean,
        serif: Boolean,
        italic: Boolean = false,
    ) {
        paint.color = color
        paint.textSize = size
        val style = when {
            bold && italic -> Typeface.BOLD_ITALIC
            bold -> Typeface.BOLD
            italic -> Typeface.ITALIC
            else -> Typeface.NORMAL
        }
        paint.typeface = Typeface.create(if (serif) "serif" else "sans-serif", style)
    }
}
