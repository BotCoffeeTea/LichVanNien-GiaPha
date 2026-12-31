package com.lichvannien.giapha.wallpaper

enum class CalendarBlock(val w: Int, val h: Int, val left: Int, val top: Int) {
    WEEKDAY(480, 100, 300, 700),
    SOLAR(460, 340, 65, 830),
    LUNAR(460, 340, 555, 830),
    HOURS(950, 150, 65, 1200),
    EVENTS(460, 270, 65, 1380),
    STEMS(460, 270, 555, 1380),
    TET(950, 110, 65, 1680);

    fun position(x: Int = left, y: Int = top) = BlockPosition(
        x.coerceIn(0, 1080 - w), y.coerceIn(0, 2400 - h),
    )
}

data class BlockPosition(val x: Int, val y: Int)

fun initialPositions() = CalendarBlock.entries.associateWith { it.position() }
