package com.khairyeid.widgetarabi

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val ink = Color(0xFF16293D)
private val mint = Color(0xFFC8F6AE)
private val paper = Color(0xFFF6F7F2)
private val names = listOf("الساعة الرقمية","التاريخ","البطارية")
private val samples = listOf("09:41","٢٨ نوفمبر","85%")
private val backgrounds = listOf(ink,Color(0xFFE5F2DF),Color(0xFF62384B))

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ArabicTheme {
                Column(Modifier.fillMaxSize().background(paper).systemBarsPadding().padding(20.dp)) {
                    Text("ويدجت بالعربي",style=MaterialTheme.typography.headlineLarge,color=ink)
                    Text("شاشتك، بطابعك الخاص",color=Color(0xFF52645B))
                    Spacer(Modifier.height(24.dp))
                    LazyColumn(verticalArrangement=Arrangement.spacedBy(16.dp)) {
                        items(3) { index ->
                            Card(colors=CardDefaults.cardColors(containerColor=Color.White)) {
                                Column(Modifier.padding(16.dp)) {
                                    Text(names[index],style=MaterialTheme.typography.titleLarge)
                                    Spacer(Modifier.height(12.dp))
                                    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                                        backgrounds.forEachIndexed { style, _ -> Preview(index,style,Modifier.weight(1f)) }
                                    }
                                    Spacer(Modifier.height(12.dp))
                                    Button(onClick={
                                        val manager = AppWidgetManager.getInstance(this@MainActivity)
                                        val component = ComponentName(this@MainActivity,ArabicWidget::class.java)
                                        if(manager.isRequestPinAppWidgetSupported) {
                                            manager.requestPinAppWidget(component,null,null)
                                        } else Toast.makeText(this@MainActivity,"اضغط مطولًا على الشاشة الرئيسية واختر الويدجت",Toast.LENGTH_LONG).show()
                                    },modifier=Modifier.fillMaxWidth()) { Text("إضافة إلى الشاشة الرئيسية") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
@Composable private fun ArabicTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(colorScheme=lightColorScheme(primary=ink,secondary=mint,background=paper),content=content)
    }
}
@Composable private fun Preview(type:Int,style:Int,modifier:Modifier=Modifier) {
    Column(modifier.height(104.dp).background(backgrounds[style],RoundedCornerShape(18.dp)).padding(6.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center) {
        val text = if(style==1) ink else Color.White
        Text(names[type],fontSize=10.sp,color=text)
        Text(samples[type],fontSize=17.sp,color=text)
    }
}
class WidgetConfigActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setResult(RESULT_CANCELED)
        val id = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,AppWidgetManager.INVALID_APPWIDGET_ID)
        if(id==AppWidgetManager.INVALID_APPWIDGET_ID) { finish(); return }
        val prefs = getSharedPreferences("widgets",0)
        setContent {
            ArabicTheme {
                var type by remember { mutableIntStateOf(prefs.getInt("type"+id,0)) }
                var style by remember { mutableIntStateOf(prefs.getInt("style"+id,0)) }
                Column(Modifier.fillMaxSize().background(paper).systemBarsPadding().padding(24.dp),verticalArrangement=Arrangement.spacedBy(16.dp)) {
                    Text("خصص ويدجت",style=MaterialTheme.typography.headlineMedium)
                    Preview(type,style,Modifier.fillMaxWidth())
                    Text("نوع الويدجت")
                    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) { names.forEachIndexed { i,name -> FilterChip(selected=type==i,onClick={type=i},label={Text(name)}) } }
                    Text("اختر الألوان")
                    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) { listOf("ليلي","نعناعي","وردي").forEachIndexed { i,name -> FilterChip(selected=style==i,onClick={style=i},label={Text(name)}) } }
                    Button(onClick={
                        prefs.edit().putInt("type"+id,type).putInt("style"+id,style).apply()
                        ArabicWidget.update(this@WidgetConfigActivity,AppWidgetManager.getInstance(this@WidgetConfigActivity),id)
                        setResult(RESULT_OK,Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,id));finish()
                    },modifier=Modifier.fillMaxWidth()) { Text("حفظ وإضافة") }
                }
            }
        }
    }
}
