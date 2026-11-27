package com.khairyeid.widgetarabi

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.text.font.FontWeight
import java.time.LocalDate

private val green=Color(0xFF174B39)
private val cream=Color(0xFFFAF1E3)
private val muted=Color(0xFF756C5D)
private val surface=Color(0xFFFFFAF0)

class MainActivity:ComponentActivity(){
    override fun onCreate(savedInstanceState:Bundle?){
        super.onCreate(savedInstanceState)
        window.statusBarColor=android.graphics.Color.rgb(250,241,227)
        window.navigationBarColor=android.graphics.Color.rgb(250,241,227)
        window.decorView.systemUiVisibility=android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        setContent { ArabicTheme { Gallery() } }
    }
}
@Composable private fun ArabicTheme(content:@Composable ()->Unit){
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl){
        MaterialTheme(colorScheme=lightColorScheme(primary=green,background=cream,surface=surface,onSurface=green,secondary=muted),content=content)
    }
}
@Composable private fun WidgetPreview(d:Design,theme:Int=-1,modifier:Modifier=Modifier){
    AndroidView(factory={ctx-> FrameLayout(ctx)},update={host->
        val key=d.id*10+theme+1
        if(host.tag!=key){host.removeAllViews();host.addView(ArabicWidget.render(host.context,d,theme).apply(host.context,host),FrameLayout.LayoutParams(-1,-1));host.tag=key}
    },modifier=modifier.clip(RoundedCornerShape(24.dp)))
}
@Composable private fun Gallery(){
    val c=LocalContext.current
    val pref=remember{c.getSharedPreferences("gallery",0)}
    var favorites by remember{mutableStateOf(pref.getStringSet("favorites",emptySet())?.toSet()?:emptySet())}
    var query by remember{mutableStateOf("")}
    var category by remember{mutableStateOf("الكل")}
    var tab by remember{mutableIntStateOf(0)}
    var chosen by remember{mutableStateOf<Design?>(null)}
    val visible=designs.filter{(category=="الكل"||it.category==category)&&(query.isBlank()||it.name.contains(query)||it.category.contains(query))&&(tab!=2||it.id.toString() in favorites)}
    fun toggle(d:Design){favorites=if(d.id.toString() in favorites)favorites-d.id.toString() else favorites+d.id.toString();pref.edit().putStringSet("favorites",favorites).apply()}
    Scaffold(containerColor=cream,bottomBar={
        NavigationBar(containerColor=surface){
            listOf("⌂" to "الرئيسية","▦" to "التصنيفات","♡" to "المفضلة","⚙" to "الإعدادات").forEachIndexed{i,(icon,label)->
                NavigationBarItem(selected=tab==i,onClick={tab=i;category="الكل";query=""},icon={Text(icon,fontSize=23.sp)},label={Text(label,fontSize=11.sp)})
            }
        }
    }){padding->
        Column(Modifier.fillMaxSize().padding(padding).statusBarsPadding().padding(horizontal=16.dp)){
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment=Alignment.CenterVertically){
                Column(Modifier.weight(1f)){
                    Text("ويدجت بالعربي",fontSize=29.sp,fontWeight=FontWeight.ExtraBold,color=green)
                    Text("شاشتك، بطابعك الخاص",fontSize=14.sp,color=muted)
                }
                Box(Modifier.size(48.dp).background(green,RoundedCornerShape(16.dp)),contentAlignment=Alignment.Center){Text("▦",color=Color.White,fontSize=28.sp)}
            }
            Spacer(Modifier.height(14.dp))
            if(tab==3){
                Text("الإعدادات",style=MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(12.dp))
                Card { Column(Modifier.padding(20.dp)){Text("ويدجت بالعربي");Text("الإصدار 1.0",color=muted);Text("التخصيصات تحفظ محليًا على هاتفك.")} }
            }else{
                OutlinedTextField(query,{query=it},placeholder={Text("ابحث عن ويدجت...")},leadingIcon={Text("⌕",fontSize=24.sp)},singleLine=true,shape=RoundedCornerShape(30.dp),modifier=Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement=Arrangement.spacedBy(7.dp)){items(categories){cat->FilterChip(selected=category==cat,onClick={category=cat},label={Text(cat)})}}
                LazyVerticalGrid(columns=GridCells.Fixed(2),verticalArrangement=Arrangement.spacedBy(12.dp),horizontalArrangement=Arrangement.spacedBy(12.dp),contentPadding=PaddingValues(top=6.dp,bottom=18.dp)){
                    if(tab==0&&category=="الكل"&&query.isBlank()){
                        item(span={GridItemSpan(2)}){
                            Column {
                                Text("اختيار اليوم",fontWeight=FontWeight.Bold,color=green)
                                Spacer(Modifier.height(8.dp))
                                Box(Modifier.fillMaxWidth().height(140.dp).clip(RoundedCornerShape(24.dp)).clickable{chosen=design(13)}){
                                    WidgetPreview(design(13),modifier=Modifier.fillMaxSize())
                                }
                                Spacer(Modifier.height(8.dp))
                                Text("اكتشف أكثر من ٤٠ تصميمًا",fontWeight=FontWeight.Bold,color=green,fontSize=19.sp)
                            }
                        }
                    }
                    items(visible,key={it.id}){d->
                        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(surface).clickable{chosen=d}.padding(7.dp)){
                            WidgetPreview(d,modifier=Modifier.fillMaxWidth().height(128.dp))
                            Row(verticalAlignment=Alignment.CenterVertically){
                                Column(Modifier.weight(1f).padding(5.dp)){Text(d.name,fontSize=14.sp,fontWeight=FontWeight.Bold,maxLines=1);Text(d.size,color=muted,fontSize=11.sp)}
                                TextButton(onClick={toggle(d)},contentPadding=PaddingValues(0.dp),modifier=Modifier.size(36.dp)){Text(if(d.id.toString() in favorites)"♥" else "♡",fontSize=22.sp)}
                            }
                        }
                    }
                }
            }
        }
    }
    chosen?.let{d->
        AlertDialog(onDismissRequest={chosen=null},title={Text(d.name)},text={
            ConfigPanel(d,-1,"","","","الكويت",onSave={theme,apps,text,target,city->
                val m=AppWidgetManager.getInstance(c)
                if(m.isRequestPinAppWidgetSupported){
                    val callback=Intent(c,PinReceiver::class.java).putExtra("design",d.id).putExtra("theme",theme).putExtra("apps",apps).putExtra("text",text).putExtra("target",target).putExtra("city",city)
                    val pending=PendingIntent.getBroadcast(c,(System.nanoTime() and 0x7fffffff).toInt(),callback,PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE)
                    if(m.requestPinAppWidget(ComponentName(c,ArabicWidget::class.java),null,pending))chosen=null
                }else Toast.makeText(c,"اضغط مطولًا على الشاشة الرئيسية ثم اختر ويدجت بالعربي",Toast.LENGTH_LONG).show()
            })
        },confirmButton={},dismissButton={TextButton(onClick={chosen=null}){Text("رجوع")}})
    }
}
@Composable private fun ConfigPanel(d:Design,initialTheme:Int,initialApps:String,initialText:String,initialTarget:String,initialCity:String,onSave:(Int,String,String,String,String)->Unit){
    val c=LocalContext.current
    var theme by remember(d.id){mutableIntStateOf(initialTheme)}
    var selected by remember(d.id){mutableStateOf(initialApps.split("|").filter{it.isNotBlank()})}
    var text by remember(d.id){mutableStateOf(initialText)}
    var target by remember(d.id){mutableStateOf(initialTarget)}
    var city by remember(d.id){mutableStateOf(initialCity)}
    var search by remember{mutableStateOf("")}
    val apps=remember(d.id){if(d.kind=="folder")installedApps(c) else emptyList()}
    Column(Modifier.fillMaxWidth().heightIn(max=440.dp).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(10.dp)){
        WidgetPreview(d,theme,Modifier.fillMaxWidth().height(156.dp))
        Text("الخلفية")
        Row(horizontalArrangement=Arrangement.spacedBy(5.dp)){themeColors.forEachIndexed{i,col->Box(Modifier.weight(1f).height(34.dp).clip(RoundedCornerShape(12.dp)).background(Color(col)).clickable{theme=i},contentAlignment=Alignment.Center){if(theme==i)Text("✓",color=if(i in lightThemeIds)green else Color.White)}}}
        if(d.kind in listOf("note","folder","countdown","habit"))OutlinedTextField(text,{text=it},label={Text(if(d.kind=="note")"الملاحظة" else "الاسم")},modifier=Modifier.fillMaxWidth())
        if(d.kind=="countdown")OutlinedTextField(target,{target=it},label={Text("التاريخ yyyy-MM-dd")},singleLine=true,modifier=Modifier.fillMaxWidth(),isError=target.isNotEmpty()&&runCatching{LocalDate.parse(target)}.isFailure)
        if(d.kind=="weather") {Text("المدينة");LazyRow{items(cities){(name,_)->FilterChip(selected=city==name,onClick={city=name},label={Text(name)})}}}
        if(d.kind=="folder"){
            val (cols,rows)=folderDimensions(d)
            Text("اختر التطبيقات "+selected.size+"/"+(cols*rows))
            OutlinedTextField(search,{search=it},label={Text("بحث في التطبيقات")},singleLine=true,modifier=Modifier.fillMaxWidth())
            apps.filter{it.loadLabel(c.packageManager).toString().contains(search,ignoreCase=true)}.forEach{app->
                val pkg=app.activityInfo.packageName
                Row(Modifier.fillMaxWidth().clickable{if(pkg in selected)selected=selected-pkg else if(selected.size<cols*rows)selected=selected+pkg},verticalAlignment=Alignment.CenterVertically){
                    Checkbox(checked=pkg in selected,onCheckedChange={if(pkg in selected)selected=selected-pkg else if(selected.size<cols*rows)selected=selected+pkg})
                    Text(app.loadLabel(c.packageManager).toString())
                }
            }
        }
        Button(onClick={onSave(theme,selected.joinToString("|"),text,target,city)},enabled=d.kind!="countdown"||runCatching{LocalDate.parse(target)}.isSuccess,modifier=Modifier.fillMaxWidth()){Text("حفظ وإضافة")}
    }
}
class WidgetConfigActivity:ComponentActivity(){
    override fun onCreate(savedInstanceState:Bundle?){
        super.onCreate(savedInstanceState)
        setResult(RESULT_CANCELED)
        val id=intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,-1)
        if(id<0){finish();return}
        val p=getSharedPreferences("widgets",0)
        setContent{ArabicTheme{
            var selected by remember{mutableStateOf(design(p.getInt("type"+id,0)))}
            Column(Modifier.fillMaxSize().background(cream).systemBarsPadding().padding(20.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
                Text("خصص ويدجت",style=MaterialTheme.typography.headlineMedium)
                LazyRow{items(designs){d->FilterChip(selected=selected==d,onClick={selected=d},label={Text(d.name)})}}
                key(selected.id){
                    ConfigPanel(selected,p.getInt("style"+id,-1),p.getString("apps"+id,"")?:"",p.getString("text"+id,"")?:"",p.getString("target"+id,"")?:"",p.getString("city"+id,"الكويت")?:"الكويت"){theme,apps,text,target,city->
                        p.edit().putInt("type"+id,selected.id).putInt("style"+id,theme).putString("apps"+id,apps).putString("text"+id,text).putString("target"+id,target).putString("city"+id,city).remove("weather"+id).apply()
                        val m=AppWidgetManager.getInstance(this@WidgetConfigActivity)
                        ArabicWidget.update(this@WidgetConfigActivity,m,id)
                        Thread{ArabicWidget.refreshWeather(this@WidgetConfigActivity,m,id)}.start()
                        setResult(RESULT_OK,Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,id));finish()
                    }
                }
            }
        }}
    }
}
