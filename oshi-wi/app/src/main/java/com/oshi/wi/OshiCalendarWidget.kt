package com.oshi.wi

import android.content.Context
import android.content.Intent
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalSize
import androidx.glance.background
import androidx.glance.layout.*
import androidx.glance.text.*
import androidx.glance.unit.ColorProvider
import androidx.glance.appwidget.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.launch

private const val PREFS = "oshi_wi_settings"
class OshiCalendarWidget : GlanceAppWidget() {
 override suspend fun provideGlance(context: Context, id: GlanceId) {
  val prefs=context.getSharedPreferences(PREFS,Context.MODE_PRIVATE)
  val show=prefs.getBoolean("background",true)
  val alpha=prefs.getInt("opacity",84).coerceIn(0,100)/100f
  val dayColor=Color(prefs.getInt("day",0xFF183A2A.toInt()))
  val dateColor=Color(prefs.getInt("date",0xFFB89B5E.toInt()))
  val accent=Color(prefs.getInt("accent",0xFFB89B5E.toInt()))
  val daySize=prefs.getInt("daySize",34).coerceIn(22,46)
  val dateSize=prefs.getInt("dateSize",14).coerceIn(10,24)
  val fontStyle=prefs.getInt("fontStyle",1)
  val family=if(fontStyle==1) FontFamily.Cursive else FontFamily.Serif
  val today=LocalDate.now()
  val loc=Locale("ar","IQ")
  val dateText=today.format(DateTimeFormatter.ofPattern("d MMMM yyyy",loc)).arabicDigits()
  val dayText=today.format(DateTimeFormatter.ofPattern("EEEE",loc))
  provideContent {
   val compact=LocalSize.current.width.value<220f
   Column(
    GlanceModifier.fillMaxSize()
     .background(ColorProvider(if(show) Color(0xFFF7F6F1).copy(alpha=alpha) else Color.Transparent))
     .padding(horizontal=12.dp,vertical=10.dp),
    verticalAlignment=Alignment.CenterVertically,
    horizontalAlignment=Alignment.CenterHorizontally
   ) {
    Row(GlanceModifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalAlignment=Alignment.CenterHorizontally) {
     Box(GlanceModifier.width(16.dp).height(1.dp).background(ColorProvider(accent))) {}
     Text("✧",style=TextStyle(color=ColorProvider(accent),fontSize=12.sp))
     Text(dateText,style=TextStyle(color=ColorProvider(dateColor),fontSize=(if(compact)(dateSize-2).coerceAtLeast(10) else dateSize).sp,fontWeight=FontWeight.Medium,fontFamily=family),maxLines=1)
     Text("✧",style=TextStyle(color=ColorProvider(accent),fontSize=12.sp))
     Box(GlanceModifier.width(16.dp).height(1.dp).background(ColorProvider(accent))) {}
    }
    Spacer(GlanceModifier.height(8.dp))
    Text(dayText,style=TextStyle(color=ColorProvider(dayColor),fontSize=(if(compact)(daySize-5).coerceAtLeast(22) else daySize).sp,fontWeight=FontWeight.Bold,fontFamily=family),maxLines=1)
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
suspend fun persistWidgetSettings(context:Context,show:Boolean,opacity:Int,day:Int,date:Int,accent:Int,daySize:Int,dateSize:Int,fontStyle:Int) {
 context.getSharedPreferences(PREFS,Context.MODE_PRIVATE).edit()
  .putBoolean("background",show).putInt("opacity",opacity.coerceIn(0,100))
  .putInt("day",day).putInt("date",date).putInt("accent",accent)
  .putInt("daySize",daySize.coerceIn(22,46)).putInt("dateSize",dateSize.coerceIn(10,24))
  .putInt("fontStyle",fontStyle).apply()
 OshiCalendarWidget().updateAll(context)
}
private fun String.arabicDigits() = map { if(it in '0'..'9')('٠'.code+(it-'0')).toChar() else it }.joinToString("")
