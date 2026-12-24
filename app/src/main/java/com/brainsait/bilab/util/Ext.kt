package com.brainsait.bilab.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.view.View
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.brainsait.bilab.BilabApp
import com.brainsait.bilab.MainActivity
import com.brainsait.bilab.R
import com.brainsait.bilab.data.Lang
import com.brainsait.bilab.data.ProgressRepository
import com.brainsait.bilab.worker.ReminderWorker
import com.google.android.material.snackbar.Snackbar
import java.util.concurrent.TimeUnit

const val ORCID_URL = "https://orcid.org/0009-0003-7485-3575"
const val WEBSITE_URL = "https://fadil369.github.io/bilab/programs/"
const val TELEGRAM_URL = "https://t.me/hack_369_bot?start=lab"

const val REMINDER_CHANNEL = "reminders"
const val REMINDER_WORK = "daily-practice-reminder"
const val REMINDER_NOTIFICATION_ID = 1001

val Context.repo: ProgressRepository
    get() = (applicationContext as BilabApp).repository

fun Context.currentLang(): Lang {
    val locales = resources.configuration.locales
    val language = if (locales.isEmpty) "en" else locales[0].language
    return if (language == "ar") Lang.AR else Lang.EN
}

fun Context.dp(value: Int): Int =
    (value * resources.displayMetrics.density).toInt()

fun scheduleReminder(ctx: Context) {
    val daily = PeriodicWorkRequestBuilder<ReminderWorker>(1, TimeUnit.DAYS).build()
    WorkManager.getInstance(ctx)
        .enqueueUniquePeriodicWork(REMINDER_WORK, ExistingPeriodicWorkPolicy.REPLACE, daily)
}

fun cancelReminder(ctx: Context) {
    WorkManager.getInstance(ctx).cancelUniqueWork(REMINDER_WORK)
}

fun Context.showReminderNotification() {
    if (Build.VERSION.SDK_INT >= 26) {
        val manager = getSystemService(NotificationManager::class.java)
        if (manager.getNotificationChannel(REMINDER_CHANNEL) == null) {
            manager.createNotificationChannel(
                NotificationChannel(
                    REMINDER_CHANNEL,
                    getString(R.string.reminder_channel),
                    NotificationManager.IMPORTANCE_DEFAULT,
                )
            )
        }
    }
    val open = Intent(this, MainActivity::class.java)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
    val pending = PendingIntent.getActivity(
        this, 0, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    val notification = NotificationCompat.Builder(this, REMINDER_CHANNEL)
        .setSmallIcon(R.drawable.ic_check)
        .setContentTitle(getString(R.string.reminder_title))
        .setContentText(getString(R.string.reminder_text))
        .setAutoCancel(true)
        .setContentIntent(pending)
        .build()
    // No-ops when the user denied POST_NOTIFICATIONS; never throws.
    NotificationManagerCompat.from(this).notify(REMINDER_NOTIFICATION_ID, notification)
}

fun Context.openUrl(url: String) {
    runCatching {
        startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse(url))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }
}

fun View.snack(text: String, anchor: View? = null) {
    val bar = Snackbar.make(this, text, Snackbar.LENGTH_SHORT)
    if (anchor != null) bar.anchorView = anchor
    bar.show()
}
