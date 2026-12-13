package com.oshi.wi

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.view.View
import android.widget.RemoteViews
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private const val PREFS = "oshi_wi_settings"

class OshiCalendarWidgetReceiver : AppWidgetProvider() {
 override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
  ids.forEach { updateWidget(context, manager, it) }
 }
 override fun onReceive(context: Context, intent: Intent) {
  super.onReceive(context, intent)
  if (intent.action in listOf(Intent.ACTION_DATE_CHANGED, Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED, Intent.ACTION_BOOT_COMPLETED)) updateAll(context)
 }
 companion object {
  fun updateAll(context: Context) {
   val manager = AppWidgetManager.getInstance(context)
   val ids = manager.getAppWidgetIds(ComponentName(context, OshiCalendarWidgetReceiver::class.java))
   ids.forEach { updateWidget(context, manager, it) }
  }
  private fun updateWidget(context: Context, manager: AppWidgetManager, id: Int) {
   val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
   val views = RemoteViews(context.packageName, R.layout.widget_calendar)
   val today = LocalDate.now()
   views.setTextViewText(R.id.widget_date, today.format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale("ar", "IQ"))).arabicDigits())
   views.setTextViewText(R.id.widget_day, today.format(DateTimeFormatter.ofPattern("EEEE", Locale("ar", "IQ"))))
   views.setTextViewTextSize(R.id.widget_date, 0, prefs.getInt("dateSize", 14).coerceIn(10, 24).toFloat())
   views.setTextViewTextSize(R.id.widget_day, 0, prefs.getInt("daySize", 34).coerceIn(22, 46).toFloat())
   views.setTextColor(R.id.widget_date, prefs.getInt("date", 0xFFB89B5E.toInt()))
   views.setTextColor(R.id.widget_day, prefs.getInt("day", 0xFF183A2A.toInt()))
   val showBackground = prefs.getBoolean("background", true)
   views.setViewVisibility(R.id.widget_background, if (showBackground) View.VISIBLE else View.GONE)
   val alpha = prefs.getInt("opacity", 84).coerceIn(0, 100) * 255 / 100
   views.setInt(R.id.widget_background, "setBackgroundColor", Color.argb(alpha, 247, 246, 241))
   manager.updateAppWidget(id, views)
  }
 }
}

suspend fun persistWidgetSettings(
 context: Context, show: Boolean, opacity: Int, day: Int, date: Int, accent: Int,
 daySize: Int, dateSize: Int, fontStyle: Int
) {
 context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
  .putBoolean("background", show)
  .putInt("opacity", opacity.coerceIn(0, 100))
  .putInt("day", day).putInt("date", date).putInt("accent", accent)
  .putInt("daySize", daySize.coerceIn(22, 46))
  .putInt("dateSize", dateSize.coerceIn(10, 24))
  .putInt("fontStyle", 1)
  .apply()
 OshiCalendarWidgetReceiver.updateAll(context)
}

private fun String.arabicDigits(): String = map {
 if (it in '0'..'9') ('٠'.code + (it - '0')).toChar() else it
}.joinToString("")
