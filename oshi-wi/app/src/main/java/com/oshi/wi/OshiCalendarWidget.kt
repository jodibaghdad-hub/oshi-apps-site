package com.oshi.wi

import android.content.Context
import android.content.Intent
import androidx.compose.ui.graphics.Color
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.cornerRadius
import androidx.glance.LocalSize
import androidx.glance.background
import androidx.glance.layout.*
import androidx.glance.text.*
import androidx.glance.unit.ColorProvider
import androidx.glance.appwidget.*
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.state.Preferences
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.currentState
import androidx.glance.unit.dp
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import androidx.glance.unit.sp
import kotlinx.coroutines.launch

object WidgetPrefs {
 val background = booleanPreferencesKey("background")
 val opacity = intPreferencesKey("opacity")
 val day = intPreferencesKey("day")
 val date = intPreferencesKey("date")
 val accent = intPreferencesKey("accent")
}
class OshiCalendarWidget : GlanceAppWidget() {
 override val stateDefinition = PreferencesGlanceStateDefinition()
 override suspend fun provideGlance(context: Context, id: GlanceId) {
  provideContent {
   val p = currentState<Preferences>()
   val show = p[WidgetPrefs.background] ?: true
   val alpha = (p[WidgetPrefs.opacity] ?: 84).coerceIn(0,100)/100f
   val dayColor = Color(p[WidgetPrefs.day] ?: 0xFF183A2A.toInt())
   val dateColor = Color(p[WidgetPrefs.date] ?: 0xFFB89B5E.toInt())
   val accent = Color(p[WidgetPrefs.accent] ?: 0xFFB89B5E.toInt())
   val today = LocalDate.now()
   val loc = Locale("ar","IQ")
   val dateText = today.format(DateTimeFormatter.ofPattern("d MMMM yyyy",loc)).arabicDigits()
   val dayText = today.format(DateTimeFormatter.ofPattern("EEEE",loc))
   val compact = LocalSize.current.width.value < 220f
   Column(GlanceModifier.fillMaxSize().background(ColorProvider(if(show) Color(0xFFF7F6F1).copy(alpha=alpha) else Color.Transparent)).cornerRadius(20.dp).padding(horizontal=12.dp,vertical=10.dp), verticalAlignment=Alignment.CenterVertically, horizontalAlignment=Alignment.CenterHorizontally) {
    Row(GlanceModifier.fillMaxWidth(), verticalAlignment=Alignment.CenterVertically, horizontalAlignment=Alignment.CenterHorizontally) {
     Box(GlanceModifier.width(22.dp).height(1.dp).background(ColorProvider(accent))) {}
     Text("✧", style=TextStyle(color=ColorProvider(accent),fontSize=12.sp))
     Text(dateText,style=TextStyle(color=ColorProvider(dateColor),fontSize=if(compact) 11.sp else 13.sp,fontWeight=FontWeight.Medium),maxLines=1)
     Text("✧",style=TextStyle(color=ColorProvider(accent),fontSize=FontSize(12.sp)))
     Box(GlanceModifier.width(22.dp).height(1.dp).background(ColorProvider(accent))) {}
    }
    Spacer(GlanceModifier.height(8.dp))
    Text(dayText,style=TextStyle(color=ColorProvider(dayColor),fontSize=if(compact) 25.sp else 32.sp,fontWeight=FontWeight.Bold),maxLines=1)
   }
  }
 }
}
class OshiCalendarWidgetReceiver : GlanceAppWidgetReceiver() {
 override val glanceAppWidget: GlanceAppWidget = OshiCalendarWidget()
 override fun onReceive(context: Context, intent: Intent) {
  super.onReceive(context,intent)
  if(intent.action in listOf(Intent.ACTION_DATE_CHANGED,Intent.ACTION_TIME_CHANGED,Intent.ACTION_TIMEZONE_CHANGED,Intent.ACTION_BOOT_COMPLETED)) {
   kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch { glanceAppWidget.updateAll(context) }
  }
 }
}
suspend fun persistWidgetSettings(context: Context, show:Boolean, opacity:Int, day:Int, date:Int, accent:Int) {
 val manager=GlanceAppWidgetManager(context)
 manager.getGlanceIds(OshiCalendarWidget::class.java).forEach { id ->
  updateAppWidgetState(context,id) { p -> p[WidgetPrefs.background]=show;p[WidgetPrefs.opacity]=opacity.coerceIn(0,100);p[WidgetPrefs.day]=day;p[WidgetPrefs.date]=date;p[WidgetPrefs.accent]=accent }
  OshiCalendarWidget().update(context,id)
 }
}
private fun String.arabicDigits() = map { if(it in '0'..'9') ('٠'.code+(it-'0')).toChar() else it }.joinToString("")
