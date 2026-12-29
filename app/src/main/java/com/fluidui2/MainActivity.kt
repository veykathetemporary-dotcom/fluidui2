package com.fluidui2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.fluidui2.ui.PlasmaSnowView

private val Night = Color(0xFF071525)
private val Ice = Color(0xFFEAF7FF)
private val Cyan = Color(0xFF8BE7F5)
private val Gold = Color(0xFFE8C98B)
private val Muted = Color(0xFFA8BDCC)

class MainActivity : ComponentActivity() {
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  window.statusBarColor = android.graphics.Color.rgb(7,21,37)
  window.navigationBarColor = android.graphics.Color.rgb(7,21,37)
  setContent { MaterialTheme(colorScheme = darkColorScheme(primary=Cyan, secondary=Gold, background=Night, surface=Color(0xFF10283D), onPrimary=Night, onBackground=Ice, onSurface=Ice)) { FluidApp() } }
 }
}

@Composable
private fun FluidApp() {
 var page by remember { mutableStateOf("home") }
 val context = LocalContext.current
 val prefs = remember { context.getSharedPreferences("fluid_settings", 0) }
 var snow by remember { mutableStateOf(prefs.getBoolean("snow", true)) }
 var animations by remember { mutableStateOf(prefs.getBoolean("animations", true)) }
 var blur by remember { mutableFloatStateOf(prefs.getFloat("blur", 22f)) }
 var particles by remember { mutableFloatStateOf(prefs.getFloat("particles", .7f)) }
 var christmas by remember { mutableStateOf(prefs.getBoolean("christmas", true)) }
 Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Night, Color(0xFF102D43), Night)))) {
  if (snow) AndroidView(factory = { PlasmaSnowView(it) }, update = { it.setIntensity(particles) }, modifier = Modifier.fillMaxSize())
  Column(Modifier.fillMaxSize().padding(horizontal=20.dp)) {
   Spacer(Modifier.height(24.dp))
   Row(Modifier.fillMaxWidth(), verticalAlignment=Alignment.CenterVertically) {
    Column(Modifier.weight(1f)) {
     Text("FLUID UI 2", fontSize=25.sp, fontWeight=FontWeight.Black, letterSpacing=2.sp, color=Ice)
     Text("WINTER SYSTEM EXPERIENCE", fontSize=9.sp, letterSpacing=2.sp, color=Cyan)
    }
    Surface(onClick={page=if(page=="settings") "home" else "settings"}, shape=CircleShape, color=Color.White.copy(alpha=.09f), border=androidx.compose.foundation.BorderStroke(1.dp,Color.White.copy(alpha=.18f))) {
     Icon(Icons.Default.Settings,"Settings",Modifier.padding(13.dp),tint=Ice)
    }
   }
   Spacer(Modifier.height(26.dp))
   when(page) {
    "home" -> HomePage { page="system" }
    "system" -> SystemPage({page="home"}) { page=it }
    "settings" -> SettingsPage({page="home"},snow,{snow=it;prefs.edit().putBoolean("snow",it).apply()},animations,{animations=it;prefs.edit().putBoolean("animations",it).apply()},blur,{blur=it;prefs.edit().putFloat("blur",it).apply()},particles,{particles=it;prefs.edit().putFloat("particles",it).apply()},christmas,{christmas=it;prefs.edit().putBoolean("christmas",it).apply()})
    else -> ModuleDetail(page) { page="system" }
   }
  }
 }
}

@Composable private fun HomePage(onSystem:()->Unit) {
 LazyColumn(verticalArrangement=Arrangement.spacedBy(16.dp),contentPadding=PaddingValues(bottom=28.dp)) {
  item { FrostCard {
   Text("✦  WINTER EDITION",color=Gold,fontSize=10.sp,letterSpacing=2.sp,fontWeight=FontWeight.Bold)
   Spacer(Modifier.height(12.dp)); Text("Your phone.\nReimagined.",fontSize=34.sp,lineHeight=38.sp,fontWeight=FontWeight.Bold,color=Ice)
   Spacer(Modifier.height(8.dp)); Text("A new layer of expression for Android.",color=Muted,fontSize=13.sp)
   Spacer(Modifier.height(22.dp)); Row(verticalAlignment=Alignment.CenterVertically) {
    Box(Modifier.size(9.dp).background(Gold,CircleShape)); Spacer(Modifier.width(8.dp))
    Text("INTEGRATION NOT INSTALLED",color=Gold,fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=1.sp)
   }
   Text("App ready · System hooks not yet active",color=Muted,fontSize=11.sp)
  } }
  item { Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) { StatCard("VERSION","1.0.0",Modifier.weight(1f)); StatCard("PLATFORM","Android 10+",Modifier.weight(1f)) } }
  item { FrostCard {
   Text("SYSTEM UI",fontSize=12.sp,color=Cyan,fontWeight=FontWeight.Bold,letterSpacing=2.sp)
   Spacer(Modifier.height(5.dp)); Text("Shape the details you see every day.",color=Muted,fontSize=12.sp)
   Spacer(Modifier.height(16.dp))
   Button(onClick=onSystem,modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Cyan,contentColor=Night),shape=RoundedCornerShape(16.dp)) { Text("Explore modules",fontWeight=FontWeight.Bold) }
  } }
  item { FrostCard { Text("BUILT FOR YOUR DEVICE",color=Gold,fontSize=10.sp,letterSpacing=1.5.sp,fontWeight=FontWeight.Bold); Spacer(Modifier.height(8.dp)); Text("Samsung Galaxy S25",color=Ice,fontSize=18.sp,fontWeight=FontWeight.SemiBold); Text("Compatibility profile: device verification pending",color=Muted,fontSize=11.sp) } }
 }
}

@Composable private fun SystemPage(onBack:()->Unit,onModule:(String)->Unit) {
 Column {
  PageHeader("System UI","Four independent customization modules",onBack)
  Spacer(Modifier.height(18.dp))
  ModuleCard("Volume Bar","Custom system-wide volume experience",Icons.Default.VolumeUp,"PRIORITY · IN DEVELOPMENT",true){onModule("volume")}
  ModuleCard("Notifications","Redesigned notification presentation",Icons.Default.Notifications,"NOT IMPLEMENTED",false){onModule("notifications")}
  ModuleCard("Screenshots","Capture and screenshot experience",Icons.Default.Screenshot,"NOT IMPLEMENTED",false){onModule("screenshots")}
  ModuleCard("Control Center","Quick settings and system controls",Icons.Default.Tune,"NOT IMPLEMENTED",false){onModule("control")}
 }
}

@Composable private fun ModuleDetail(page:String,onBack:()->Unit) {
 val title=when(page){"volume"->"Volume Bar";"notifications"->"Notifications";"screenshots"->"Screenshots";else->"Control Center"}
 Column {
  PageHeader(title,"Module overview",onBack); Spacer(Modifier.height(18.dp))
  FrostCard {
   Text(if(page=="volume")"FLAGSHIP MODULE" else "MODULE",color=Gold,fontSize=10.sp,letterSpacing=2.sp,fontWeight=FontWeight.Bold)
   Spacer(Modifier.height(12.dp)); Text(title,color=Ice,fontSize=27.sp,fontWeight=FontWeight.Bold); Spacer(Modifier.height(8.dp))
   Text(if(page=="volume")"The system-wide replacement is planned as an LSPosed SystemUI integration. This app page is not a replacement and the module is not active yet." else "This module has a dedicated place in the architecture. Its system functionality has not been implemented yet.",color=Muted,fontSize=13.sp,lineHeight=20.sp)
   Spacer(Modifier.height(18.dp)); StatusPill(if(page=="volume")"IN DEVELOPMENT" else "NOT IMPLEMENTED")
  }
  if(page=="volume") { Spacer(Modifier.height(14.dp)); FrostCard {
   Text("IMPLEMENTATION CHECKLIST",color=Cyan,fontSize=11.sp,fontWeight=FontWeight.Bold,letterSpacing=1.sp); Spacer(Modifier.height(12.dp))
   listOf("Android audio stream controller","SystemUI volume presentation hook","Safe Samsung fallback","Interactive glass volume surface","Plasma snow particle renderer").forEach {
    Row(verticalAlignment=Alignment.CenterVertically,modifier=Modifier.padding(vertical=6.dp)) { Icon(Icons.Default.RadioButtonUnchecked,null,tint=Muted,modifier=Modifier.size(16.dp)); Spacer(Modifier.width(10.dp)); Text(it,color=Muted,fontSize=12.sp) }
   }
  } }
 }
}

@Composable private fun SettingsPage(
 onBack:()->Unit,snow:Boolean,onSnow:(Boolean)->Unit,animations:Boolean,onAnimations:(Boolean)->Unit,
 blur:Float,onBlur:(Float)->Unit,particles:Float,onParticles:(Float)->Unit,christmas:Boolean,onChristmas:(Boolean)->Unit
) {
 Column {
  PageHeader("Settings","Personalize the winter experience",onBack); Spacer(Modifier.height(12.dp))
  LazyColumn(verticalArrangement=Arrangement.spacedBy(12.dp),contentPadding=PaddingValues(bottom=24.dp)) {
   item { FrostCard {
    Text("APPEARANCE",color=Gold,fontSize=10.sp,letterSpacing=2.sp,fontWeight=FontWeight.Bold)
    SettingSwitch("Christmas theme","Winter color palette and details",christmas,onChristmas)
    SettingSwitch("Snowflake effects","Particle effects when supported",snow,onSnow)
    SettingSwitch("Animations","Preference saved · animation hooks not connected yet",animations,onAnimations)
   } }
   item { FrostCard {
    Text("EFFECTS",color=Gold,fontSize=10.sp,letterSpacing=2.sp,fontWeight=FontWeight.Bold)
    Text("Blur preference · "+blur.toInt()+"% (visual blur integration pending)",color=Ice,fontSize=13.sp); Slider(value=blur,onValueChange=onBlur,valueRange=0f..100f)
    Text("Snow particle intensity · "+(particles*100).toInt()+"%",color=Ice,fontSize=13.sp); Slider(value=particles,onValueChange=onParticles,valueRange=0f..1f)
    Text("Snow intensity applies to the live renderer. Blur and general animation preferences are saved but not yet connected to visual effects.",color=Muted,fontSize=11.sp)
   } }
   item { FrostCard {
    Text("SYSTEM INTEGRATION",color=Gold,fontSize=10.sp,letterSpacing=2.sp,fontWeight=FontWeight.Bold); Spacer(Modifier.height(8.dp))
    Text("LSPosed integration: Not installed",color=Ice,fontSize=13.sp); Text("System hooks: In development",color=Muted,fontSize=11.sp)
    Text("Compatibility: Galaxy S25 profile pending device verification",color=Muted,fontSize=11.sp)
   } }
   item { FrostCard { Text("FLUID UI 2 · VERSION 1.0.0",color=Ice,fontWeight=FontWeight.SemiBold); Text("Phase 1 foundation",color=Muted,fontSize=11.sp) } }
  }
 }
}

@Composable private fun PageHeader(title:String,subtitle:String,onBack:()->Unit) {
 Row(verticalAlignment=Alignment.CenterVertically) {
  IconButton(onClick=onBack){Icon(Icons.AutoMirrored.Filled.ArrowBack,"Back",tint=Ice)}
  Column { Text(title,color=Ice,fontSize=24.sp,fontWeight=FontWeight.Bold); Text(subtitle,color=Muted,fontSize=11.sp) }
 }
}

@Composable private fun ModuleCard(title:String,description:String,icon:ImageVector,status:String,featured:Boolean,onClick:()->Unit) {
 FrostCard(Modifier.fillMaxWidth().padding(bottom=11.dp).clickable(onClick=onClick)) {
  Row(verticalAlignment=Alignment.CenterVertically) {
   Box(Modifier.size(48.dp).clip(RoundedCornerShape(15.dp)).background(Cyan.copy(alpha=.12f)),contentAlignment=Alignment.Center){Icon(icon,null,tint=Cyan,modifier=Modifier.size(24.dp))}
   Spacer(Modifier.width(14.dp))
   Column(Modifier.weight(1f)) { Text(title,color=Ice,fontWeight=FontWeight.SemiBold,fontSize=16.sp); Text(description,color=Muted,fontSize=11.sp); Spacer(Modifier.height(6.dp)); Text(status,color=if(featured)Gold else Muted,fontSize=9.sp,fontWeight=FontWeight.Bold,letterSpacing=.8.sp) }
   Icon(Icons.Default.ChevronRight,null,tint=Muted)
  }
 }
}

@Composable private fun FrostCard(modifier:Modifier=Modifier,content:@Composable ColumnScope.()->Unit) {
 Column(modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Brush.linearGradient(listOf(Color.White.copy(alpha=.105f),Color.White.copy(alpha=.035f)))).border(1.dp,Color.White.copy(alpha=.13f),RoundedCornerShape(24.dp)).padding(19.dp),content=content)
}
@Composable private fun StatCard(label:String,value:String,modifier:Modifier=Modifier) {
 FrostCard(modifier){Text(label,color=Muted,fontSize=9.sp,letterSpacing=1.5.sp);Spacer(Modifier.height(7.dp));Text(value,color=Ice,fontSize=17.sp,fontWeight=FontWeight.Bold)}
}
@Composable private fun StatusPill(text:String) {
 Surface(color=Gold.copy(alpha=.13f),shape=RoundedCornerShape(50),border=androidx.compose.foundation.BorderStroke(1.dp,Gold.copy(alpha=.3f))){Text(text,color=Gold,fontSize=10.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(horizontal=12.dp,vertical=7.dp))}
}
@Composable private fun SettingSwitch(title:String,description:String,checked:Boolean,onChecked:(Boolean)->Unit) {
 Row(Modifier.fillMaxWidth().padding(top=14.dp),verticalAlignment=Alignment.CenterVertically) {
  Column(Modifier.weight(1f)){Text(title,color=Ice,fontSize=13.sp,fontWeight=FontWeight.Medium);Text(description,color=Muted,fontSize=10.sp)}
  Switch(checked=checked,onCheckedChange=onChecked)
 }
}
