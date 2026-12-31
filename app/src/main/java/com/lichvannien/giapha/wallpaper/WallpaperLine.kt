package com.lichvannien.giapha.wallpaper

/** Colours a custom wallpaper line can take. Kept to the Vietnamese heritage palette. */
enum class LineColor(val label: String, val argb: Int) {
    INK("Mực", 0xFF102239.toInt()),
    RED("Son", 0xFFA52624.toInt()),
    BROWN("Nâu", 0xFF76502F.toInt()),
    CREAM("Kem", 0xFFF8F0DC.toInt()),
    WHITE("Trắng", 0xFFFFFFFF.toInt()),
    GOLD("Vàng", 0xFFD9A441.toInt()),
}

/** Position is the centre of the line in the 1080 x 2400 wallpaper space. */
data class LineStyle(
    val x: Int,
    val y: Int,
    val enabled: Boolean = true,
    val color: Int = LineColor.INK.argb,
    val scale: Float = 1f,
) {
    fun clamped(): LineStyle = copy(
        x = x.coerceIn(0, 1080),
        y = y.coerceIn(0, 2400),
        scale = scale.coerceIn(0.4f, 2f),
    )
}

/** One independently placed line of the custom wallpaper. */
enum class WallpaperLine(
    val label: String,
    val defaultX: Int,
    val defaultY: Int,
    val defaultSize: Int,
    val defaultColor: LineColor,
) {
    WEEKDAY("Thứ trong tuần", 540, 760, 54, LineColor.RED),
    SOLAR_LABEL("Nhãn Dương lịch", 298, 866, 42, LineColor.INK),
    SOLAR_DAY("Ngày Dương lịch", 298, 1004, 205, LineColor.INK),
    SOLAR_MONTH("Tháng · năm dương", 298, 1136, 36, LineColor.BROWN),
    LUNAR_LABEL("Nhãn Âm lịch", 788, 866, 42, LineColor.INK),
    LUNAR_DAY("Ngày Âm lịch", 788, 1004, 205, LineColor.RED),
    LUNAR_MONTH("Tháng · năm âm", 788, 1136, 36, LineColor.BROWN),
    HOURS_1("Giờ hoàng đạo 1", 540, 1228, 30, LineColor.INK),
    HOURS_2("Giờ hoàng đạo 2", 540, 1278, 30, LineColor.INK),
    EVENTS_TITLE("Tiêu đề sự kiện", 310, 1416, 36, LineColor.RED),
    EVENT_1("Sự kiện 1", 310, 1478, 32, LineColor.INK),
    EVENT_2("Sự kiện 2", 310, 1534, 32, LineColor.INK),
    EVENT_3("Sự kiện 3", 310, 1590, 32, LineColor.INK),
    STEMS_DAY("Ngày Can Chi", 836, 1416, 36, LineColor.RED),
    STEMS_MONTH("Tháng Can Chi", 836, 1478, 34, LineColor.INK),
    STEMS_YEAR("Năm Can Chi", 836, 1536, 34, LineColor.INK),
    STEMS_TERM("Tiết khí", 836, 1594, 34, LineColor.RED),
    TET("Đếm ngược Tết", 540, 1760, 40, LineColor.RED);

    val defaultStyle: LineStyle
        get() = LineStyle(defaultX, defaultY, true, defaultColor.argb, 1f)
}

fun defaultLineStyles(): Map<WallpaperLine, LineStyle> =
    WallpaperLine.entries.associateWith { it.defaultStyle }
