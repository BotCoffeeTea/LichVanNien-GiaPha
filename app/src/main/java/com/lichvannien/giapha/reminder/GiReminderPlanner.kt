package com.lichvannien.giapha.reminder

import com.lichvannien.giapha.data.AnniversaryItem
import com.lichvannien.giapha.data.GiaPhaHelpers
import java.util.Calendar

data class GiReminderMessage(
    val notificationId: Int,
    val title: String,
    val text: String,
)

/**
 * Pure planning of giỗ reminder notifications for one day. Kept separate from the broadcast
 * receiver so notification wording, precedence and stable ids can be unit-tested on the JVM.
 */
object GiReminderPlanner {
    fun plan(
        items: List<AnniversaryItem>,
        today: Calendar,
        notifyDays: List<Int>,
    ): List<GiReminderMessage> {
        val selectedDays = notifyDays.toSet()
        val messages = ArrayList<GiReminderMessage>()
        for (item in items) {
            val occurrence = GiaPhaHelpers.resolveOccurrence(item, today) ?: continue
            val lunar = "Âm lịch ${item.lunarDay}/${item.lunarMonth}"
            val solar = "${occurrence.solarDay}/${occurrence.solarMonth}/${occurrence.solarYear}"
            // Stable per item so each day's reminder replaces the previous one instead of piling up.
            val notificationId = item.id.hashCode()
            when {
                occurrence.tienDaysRemaining == 0 -> messages.add(
                    GiReminderMessage(
                        notificationId = notificationId,
                        title = "🕯️ Hôm nay lễ Cáo Giỗ (Tiên Thường): ${item.title}",
                        text = "Ngày mai là chính giỗ $solar ($lunar).",
                    ),
                )
                occurrence.daysRemaining in selectedDays -> {
                    val title = if (occurrence.daysRemaining == 0) {
                        "🕯️ Hôm nay là ngày giỗ: ${item.title}"
                    } else {
                        "⏳ Còn ${occurrence.daysRemaining} ngày tới giỗ: ${item.title}"
                    }
                    messages.add(
                        GiReminderMessage(
                            notificationId = notificationId,
                            title = title,
                            text = "Ngày giỗ $solar ($lunar)",
                        ),
                    )
                }
            }
        }
        return messages
    }
}
