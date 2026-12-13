package com.oshi.wi

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val palette = listOf(
 Color(0xFF183A2A), Color(0xFFB89B5E), Color(0xFF244A68), Color(0xFF684535),
 Color(0xFF30343A), Color(0xFF6B3E75), Color(0xFF9B3D45), Color(0xFFF4F0E6),
 Color(0xFFFFFFFF), Color(0xFF222222)
)
class MainActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState)
  val prefs=getSharedPreferences("oshi_wi_settings", MODE_PRIVATE)
  setContent {
   var show by remember { mutableStateOf(prefs.getBoolean("background",true)) }
   var opacity by remember { mutableFloatStateOf(prefs.getInt("opacity",84).toFloat()) }
   var daySize by remember { mutableFloatStateOf(prefs.getInt("daySize",34).toFloat()) }
   var dateSize by remember { mutableFloatStateOf(prefs.getInt("dateSize",14).toFloat()) }
   var dayColor by remember { mutableStateOf(Color(prefs.getInt("day",0xFF183A2A.toInt()))) }
   var dateColor by remember { mutableStateOf(Color(prefs.getInt("date",0xFFB89B5E.toInt()))) }
   var fontStyle by remember { mutableIntStateOf(prefs.getInt("fontStyle",1)) }
   val date=LocalDate.now(); val locale=Locale("ar","IQ")
   val d=date.format(DateTimeFormatter.ofPattern("d MMMM yyyy",locale)).map{if(it in '0'..'9')('٠'.code+(it-'0')).toChar() else it}.joinToString("")
   val day=date.format(DateTimeFormatter.ofPattern("EEEE",locale))
   fun save(){ lifecycleScope.launch { persistWidgetSettings(this@MainActivity,show,opacity.toInt(),dayColor.value.toLong().toInt(),dateColor.value.toLong().toInt(),0xFFB89B5E.toInt(),daySize.toInt(),dateSize.toInt(),fontStyle) } }
   MaterialTheme(colorScheme=lightColorScheme(primary=Color(0xFF183A2A),secondary=Color(0xFFB89B5E))){
    Column(Modifier.fillMaxSize().background(Color(0xFFF4F3EE)).verticalScroll(rememberScrollState()).padding(20.dp),horizontalAlignment=Alignment.CenterHorizontally){
     Text("OSHI WI",color=Color(0xFFB89B5E),fontWeight=FontWeight.Bold,letterSpacing=4.sp)
     Text("تقويمك اليومي",fontSize=28.sp,fontWeight=FontWeight.Bold,color=Color(0xFF172923))
     Spacer(Modifier.height(20.dp))
     PreviewCard(d,day,show,opacity/100f,dayColor,dateColor,daySize,dateSize,fontStyle)
     Spacer(Modifier.height(24.dp))
     SectionTitle("الخط والحجم")
     Text("نمط الخط",Modifier.fillMaxWidth(),color=Color.DarkGray)
     Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
      listOf("ليلى ديواني" to 1).forEach{(label,id)->
       FilterChip(selected=fontStyle==id,onClick={fontStyle=id;save()},label={Text(label)})
      }
     }
     Text("حجم اسم اليوم: ${daySize.toInt()}",Modifier.fillMaxWidth().padding(top=8.dp),color=Color.DarkGray)
     Slider(daySize,{daySize=it;save()},valueRange=22f..46f)
     Text("حجم التاريخ: ${dateSize.toInt()}",Modifier.fillMaxWidth(),color=Color.DarkGray)
     Slider(dateSize,{dateSize=it;save()},valueRange=10f..24f)
     SectionTitle("لون اسم اليوم")
     ColorPicker(dayColor){dayColor=it;save()}
     SectionTitle("لون التاريخ")
     ColorPicker(dateColor){dateColor=it;save()}
     Spacer(Modifier.height(12.dp))
     SectionTitle("الخلفية")
     Row(Modifier.fillMaxWidth().background(Color.White,RoundedCornerShape(14.dp)).padding(12.dp),verticalAlignment=Alignment.CenterVertically){Text("إظهار الخلفية الزجاجية",Modifier.weight(1f));Switch(show,{show=it;save()})}
     Text("شفافية الخلفية: ${opacity.toInt()}%",Modifier.fillMaxWidth().padding(top=10.dp),color=Color.DarkGray)
     Slider(opacity,{opacity=it;save()},valueRange=0f..100f,enabled=show)
     Spacer(Modifier.height(22.dp)); SectionTitle("إضافة الويدجت")
     Text("اضغط مطولاً على مساحة فارغة في الشاشة الرئيسية، اختر الأدوات (Widgets)، ثم ابحث عن Oshi WI واسحب التقويم إلى الشاشة.",Modifier.fillMaxWidth(),color=Color.DarkGray,fontSize=13.sp)
     Spacer(Modifier.height(22.dp)); SectionTitle("حول التطبيق")
     Text("Oshi WI\nتقويمك اليومي ببساطة وأناقة\n\nإعداد وتنفيذ\nOMAR HASSAN\n\nاللهم اجعل أيامنا مليئة بالخير والبركة، ويسّر لنا كل أمر، واكتب لنا راحة البال.",Modifier.fillMaxWidth().background(Color.White,RoundedCornerShape(18.dp)).padding(18.dp),textAlign=TextAlign.Center,color=Color(0xFF172923),lineHeight=23.sp)
     Spacer(Modifier.height(14.dp)); Button(onClick={startActivity(Intent(Intent.ACTION_VIEW,Uri.parse("https://jodibaghdad-hub.github.io/oshi-apps-site/")))},modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Color(0xFF183A2A))){Text("موقع أوشي | التطبيقات والتحديثات")}
    }
   }
  }
 }
}
@Composable private fun SectionTitle(value:String){Text(value,Modifier.fillMaxWidth().padding(top=14.dp,bottom=7.dp),fontSize=18.sp,fontWeight=FontWeight.Bold,color=Color(0xFF183A2A))}
@Composable private fun ColorPicker(selected:Color,onPick:(Color)->Unit){
 Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(9.dp),verticalAlignment=Alignment.CenterVertically){
  palette.forEach{c->Box(Modifier.size(29.dp).clip(CircleShape).background(c).border(if(c==selected) 3.dp else 1.dp,if(c==selected) Color(0xFFB89B5E) else Color.LightGray,CircleShape).clickable{onPick(c)})}
 }
}
@Composable private fun PreviewCard(date:String,day:String,show:Boolean,alpha:Float,dayColor:Color,dateColor:Color,daySize:Float,dateSize:Float,fontStyle:Int){
 val family=FontFamily(Font(R.font.layla_diwani))
 Box(Modifier.fillMaxWidth().height(190.dp).background(Color(0xFFE1E7E0),RoundedCornerShape(22.dp)).padding(13.dp),contentAlignment=Alignment.Center){
  Column(Modifier.fillMaxWidth().height(155.dp).clip(RoundedCornerShape(20.dp)).background(if(show) Color.White.copy(alpha=alpha) else Color.Transparent).border(1.dp,Color.White,RoundedCornerShape(20.dp)).padding(12.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center){
   Row(verticalAlignment=Alignment.CenterVertically){Box(Modifier.width(20.dp).height(1.dp).background(Color(0xFFB89B5E)));Text("✧  $date  ✧",color=dateColor,fontSize=dateSize.sp,fontFamily=family);Box(Modifier.width(20.dp).height(1.dp).background(Color(0xFFB89B5E)))}
   Spacer(Modifier.height(8.dp));Text(day,color=dayColor,fontSize=daySize.sp,fontWeight=FontWeight.Bold,fontFamily=family,maxLines=1)
  }
 }
}
