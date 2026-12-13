package com.oshi.wi

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private data class ThemeChoice(val title:String,val day:Color,val date:Color,val accent:Color)
private val choices=listOf(
 ThemeChoice("الغابة",Color(0xFF183A2A),Color(0xFFB89B5E),Color(0xFFB89B5E)),
 ThemeChoice("المحيط",Color(0xFF244A68),Color(0xFFB79A70),Color(0xFFB79A70)),
 ThemeChoice("الطين",Color(0xFF684535),Color(0xFFB58A60),Color(0xFFB58A60)),
 ThemeChoice("الفحمي",Color(0xFF30343A),Color(0xFF9A845B),Color(0xFF9A845B)))
class MainActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState)
  setContent {
   var show by remember { mutableStateOf(true) }; var opacity by remember { mutableFloatStateOf(84f) }; var theme by remember { mutableStateOf(choices[0]) }
   val date=LocalDate.now(); val locale=Locale("ar","IQ")
   val d=date.format(DateTimeFormatter.ofPattern("d MMMM yyyy",locale)).map{if(it in '0'..'9')('٠'.code+(it-'0')).toChar() else it}.joinToString("")
   val day=date.format(DateTimeFormatter.ofPattern("EEEE",locale))
   MaterialTheme(colorScheme=lightColorScheme(primary=Color(0xFF183A2A),secondary=Color(0xFFB89B5E))){
    Column(Modifier.fillMaxSize().background(Color(0xFFF4F3EE)).verticalScroll(rememberScrollState()).padding(20.dp),horizontalAlignment=Alignment.CenterHorizontally){
     Text("OSHI WI",color=Color(0xFFB89B5E),fontWeight=FontWeight.Bold,letterSpacing=4.sp)
     Text("تقويمك اليومي",fontSize=28.sp,fontWeight=FontWeight.Bold,color=Color(0xFF172923))
     Spacer(Modifier.height(20.dp))
     PreviewCard(d,day,show,opacity/100f,theme)
     Spacer(Modifier.height(24.dp)); Text("تخصيص الويدجت",modifier=Modifier.fillMaxWidth(),fontSize=18.sp,fontWeight=FontWeight.Bold,color=Color(0xFF183A2A))
     Row(Modifier.fillMaxWidth().background(Color.White,RoundedCornerShape(14.dp)).padding(12.dp),verticalAlignment=Alignment.CenterVertically){Text("إظهار الخلفية الزجاجية",Modifier.weight(1f));Switch(show,{show=it;save(show,opacity,theme)})}
     Text("شفافية الخلفية: ${opacity.toInt()}%",Modifier.fillMaxWidth().padding(top=14.dp),color=Color.DarkGray)
     Slider(opacity,{opacity=it},valueRange=0f..100f,onValueChangeFinished={save(show,opacity,theme)},enabled=show)
     Text("الألوان",Modifier.fillMaxWidth(),fontWeight=FontWeight.Bold,color=Color(0xFF183A2A))
     Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(7.dp)){choices.forEach{c->Column(Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(Color.White).border(1.dp,if(theme==c) Color(0xFFB89B5E) else Color.LightGray,RoundedCornerShape(12.dp)).clickable{theme=c;save(show,opacity,theme)}.padding(9.dp),horizontalAlignment=Alignment.CenterHorizontally){Box(Modifier.size(22.dp).clip(RoundedCornerShape(50)).background(c.day));Text(c.title,fontSize=10.sp,color=Color.DarkGray)}}}
     Spacer(Modifier.height(22.dp)); Text("إضافة الويدجت",Modifier.fillMaxWidth(),fontWeight=FontWeight.Bold,color=Color(0xFF183A2A),fontSize=18.sp)
     Text("اضغط مطولاً على مساحة فارغة في الشاشة الرئيسية، اختر الأدوات (Widgets)، ثم ابحث عن Oshi WI واسحب التقويم إلى الشاشة.",Modifier.fillMaxWidth(),color=Color.DarkGray,fontSize=13.sp)
     Spacer(Modifier.height(22.dp)); Text("حول التطبيق",Modifier.fillMaxWidth(),fontWeight=FontWeight.Bold,color=Color(0xFF183A2A),fontSize=18.sp)
     Text("Oshi WI\nتقويمك اليومي ببساطة وأناقة\n\nإعداد وتنفيذ\nOMAR HASSAN\n\nاللهم اجعل أيامنا مليئة بالخير والبركة، ويسّر لنا كل أمر، واكتب لنا راحة البال.",Modifier.fillMaxWidth().background(Color.White,RoundedCornerShape(18.dp)).padding(18.dp),textAlign=TextAlign.Center,color=Color(0xFF172923),lineHeight=23.sp)
     Spacer(Modifier.height(14.dp)); Button(onClick={startActivity(Intent(Intent.ACTION_VIEW,Uri.parse("https://jodibaghdad-hub.github.io/oshi-apps-site/")))},modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Color(0xFF183A2A))){Text("موقع أوشي | التطبيقات والتحديثات")}
    }
   }
  }
 }
 private fun save(show:Boolean,opacity:Float,t:ThemeChoice){lifecycleScope.launch{persistWidgetSettings(this@MainActivity,show,opacity.toInt(),t.day.value.toLong().toInt(),t.date.value.toLong().toInt(),t.accent.value.toLong().toInt())}}
}
@Composable private fun PreviewCard(date:String,day:String,show:Boolean,alpha:Float,t:ThemeChoice){
 Box(Modifier.fillMaxWidth().height(170.dp).background(Color(0xFFE1E7E0),RoundedCornerShape(22.dp)).padding(13.dp),contentAlignment=Alignment.Center){
  Column(Modifier.fillMaxWidth().height(130.dp).clip(RoundedCornerShape(20.dp)).background(if(show) Color.White.copy(alpha=alpha) else Color.Transparent).border(1.dp,Color.White,RoundedCornerShape(20.dp)).padding(12.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center){
   Row(verticalAlignment=Alignment.CenterVertically){Box(Modifier.width(20.dp).height(1.dp).background(t.accent));Text("✧  $date  ✧",color=t.date,fontSize=12.sp);Box(Modifier.width(20.dp).height(1.dp).background(t.accent))}
   Spacer(Modifier.height(8.dp));Text(day,color=t.day,fontSize=31.sp,fontWeight=FontWeight.Bold)
  }
 }
}
