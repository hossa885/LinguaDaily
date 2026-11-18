package language.learning.notify

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import language.learning.MainActivity
import language.learning.R
import language.learning.data.Catalog
import language.learning.data.DailyWord
import language.learning.data.Store
import java.time.LocalDate
import java.util.Calendar

object Reminders {
    const val CHANNEL = "daily_lessons"
    private val HOURS = listOf(10, 18) // morning and evening

    fun scheduleAll(ctx: Context) = HOURS.forEach { schedule(ctx, it) }

    /** Inexact alarm (no special permission); Android may shift it by a few minutes - "around" 10:00 / 18:00. */
    fun schedule(ctx: Context, hour: Int) {
        val triggerAt = nextTrigger(System.currentTimeMillis(), hour)
        val pi = PendingIntent.getBroadcast(
            ctx, hour,
            Intent(ctx, ReminderReceiver::class.java).putExtra("hour", hour),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
    }

    /** Next time (epoch millis) at `hour`:00 that is more than a second after `now`. */
    internal fun nextTrigger(now: Long, hour: Int): Long =
        Calendar.getInstance().apply {
            timeInMillis = now
            set(Calendar.HOUR_OF_DAY, hour); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= now + 1000) add(Calendar.DAY_OF_YEAR, 1)
        }.timeInMillis

    fun notifyLesson(ctx: Context, hour: Int) {
        val store = Store(ctx)
        if (store.language == null) return // user has not picked a language yet

        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL, "Daily lessons", NotificationManager.IMPORTANCE_HIGH)
        )
        val open = PendingIntent.getActivity(
            ctx, 0,
            Intent(ctx, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        // One new word per day: the evening reminder shows the same word as the morning one.
        val word = Catalog.textFor(DailyWord.forDate(store, LocalDate.now()), store.register).first
        val title = if (hour < 12) "Good morning! Your new word is ready" else "Good evening! Time to practise today's word"
        val n = NotificationCompat.Builder(ctx, CHANNEL)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText("Today's word: \"$word\" - tap to hear it in your language.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        if (ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
            NotificationManagerCompat.from(ctx).notify(hour, n)
        }
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        val hour = intent.getIntExtra("hour", 10)
        // Re-arm first: if showing the notification fails, tomorrow's reminder must still be scheduled.
        Reminders.schedule(ctx, hour)
        Reminders.notifyLesson(ctx, hour)
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            Reminders.scheduleAll(ctx)
        }
    }
}
