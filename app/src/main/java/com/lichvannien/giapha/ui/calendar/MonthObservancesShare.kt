package com.lichvannien.giapha.ui.calendar

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import com.lichvannien.giapha.core.calendar.MonthObservances
import com.lichvannien.giapha.core.calendar.MonthObservancesText

/** Opens the Android text share sheet for the currently viewed month's observances. */
object MonthObservancesShare {
    sealed interface Outcome {
        data object Opened : Outcome
        data object NoReceiver : Outcome
        data object Failed : Outcome
    }

    fun share(context: Context, observances: MonthObservances): Outcome = try {
        val subject = MonthObservancesText.title(observances.month)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, MonthObservancesText.build(observances))
        }
        val targets = context.packageManager.queryIntentActivities(
            send,
            PackageManager.MATCH_DEFAULT_ONLY,
        )
        if (targets.isEmpty()) {
            Outcome.NoReceiver
        } else {
            val chooser = Intent.createChooser(send, subject)
            if (context !is Activity) chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
            Outcome.Opened
        }
    } catch (e: ActivityNotFoundException) {
        Outcome.NoReceiver
    } catch (e: Exception) {
        Outcome.Failed
    }
}
