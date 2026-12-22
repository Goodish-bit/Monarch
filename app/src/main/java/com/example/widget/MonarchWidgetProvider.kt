package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R

class MonarchWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val rating = prefs.getInt(KEY_RATING, 1200)
        val streak = prefs.getInt(KEY_STREAK, 0)

        for (widgetId in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.widget_monarch)
            views.setTextViewText(R.id.widget_elo, "ELO $rating")
            views.setTextViewText(
                R.id.widget_streak,
                if (streak > 0) "Streak $streak · Daily Puzzle Ready" else "Tap to play Daily Puzzle"
            )

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pending = PendingIntent.getActivity(
                context,
                0,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pending)
            appWidgetManager.updateAppWidget(widgetId, views)
        }
    }

    companion object {
        private const val PREFS_NAME = "monarch_widget_cache"
        private const val KEY_RATING = "elo_rating"
        private const val KEY_STREAK = "win_streak"

        fun syncStats(context: Context, rating: Int, streak: Int) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putInt(KEY_RATING, rating)
                .putInt(KEY_STREAK, streak)
                .apply()

            try {
                val manager = AppWidgetManager.getInstance(context)
                val component = ComponentName(context, MonarchWidgetProvider::class.java)
                val ids = manager.getAppWidgetIds(component)
                if (ids != null && ids.isNotEmpty()) {
                    val intent = Intent(context, MonarchWidgetProvider::class.java).apply {
                        action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                        putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                    }
                    context.sendBroadcast(intent)
                }
            } catch (_: Throwable) {
                // Ignore if widgets are unsupported in test environment
            }
        }
    }
}
