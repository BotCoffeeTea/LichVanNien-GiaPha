package com.lichvannien.giapha.data.model

/** Output frame for the lock-screen calendar image. Sizes follow the ratio as written. */
enum class WallpaperAspect(
    val label: String,
    val width: Int,
    val height: Int,
) {
    RATIO_9_20("9:20", 1080, 2400),
    RATIO_9_16("9:16", 1080, 1920),
    RATIO_19_5_9("19.5:9", 2340, 1080),
    RATIO_20_9("20:9", 2400, 1080),
    ;

    val isLandscape: Boolean get() = width > height
    val sizeLabel: String get() = "$width × $height px"

    companion object {
        val DEFAULT = RATIO_9_20

        fun fromName(raw: String?): WallpaperAspect =
            entries.firstOrNull { it.name == raw } ?: DEFAULT
    }
}
