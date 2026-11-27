package com.khairyeid.widgetarabi

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.os.BatteryManager
import android.view.View
import android.widget.RemoteViews
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoUnit
import java.util.Locale
import org.json.JSONObject
import java.net.URL

private val ar = Locale("ar")
private val bg = intArrayOf(R.drawable.design_0,R.drawable.design_1,R.drawable.design_2,R.drawable.design_3,R.drawable.design_4,R.drawable.design_5)
val cities = listOf("الكويت" to "29.3759,47.9774","القاهرة" to "30.0444,31.2357","الرياض" to "24.7136,46.6753","دبي" to "25.2048,55.2708","عمان" to "31.9539,35.9106")
fun installedApps(c:Context) = c.packageManager.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0).distinctBy { it.activityInfo.packageName }.sortedBy { it.loadLabel(c.packageManager).toString() }
private fun iconBitmap(drawable:Drawable):Bitmap {
    val b=Bitmap.createBitmap(80,80,Bitmap.Config.ARGB_8888)
    drawable.setBounds(0,0,80,80);drawable.draw(Canvas(b));return b
}
class PinReceiver: BroadcastReceiver() {
    override fun onReceive(c:Context,i:Intent) {
        val id=i.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,-1)
        if(id<0)return
        val prefs=c.getSharedPreferences("widgets",0)
        prefs.edit().putInt("type"+id,i.getIntExtra("design",0)).putInt("style"+id,i.getIntExtra("theme",-1)).putString("apps"+id,i.getStringExtra("apps")?:"").putString("text"+id,i.getStringExtra("text")?:"").putString("target"+id,i.getStringExtra("target")?:"").putString("city"+id,i.getStringExtra("city")?:"الكويت").apply()
        ArabicWidget.update(c,AppWidgetManager.getInstance(c),id)
        val pending=goAsync(); Thread { try { ArabicWidget.refreshWeather(c,AppWidgetManager.getInstance(c),id) } finally { pending.finish() } }.start()
    }
}
class ArabicWidget: AppWidgetProvider() {
    override fun onUpdate(c:Context,m:AppWidgetManager,ids:IntArray){
        ids.forEach { update(c,m,it) }
        val pending=goAsync()
        Thread { try { ids.forEach { refreshWeather(c,m,it) } } finally { pending.finish() } }.start()
    }
    override fun onReceive(c:Context,i:Intent) {
        super.onReceive(c,i)
        if(i.action== "com.khairyeid.widgetarabi.COUNT") {
            val id=i.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,-1);if(id<0)return
            val p=c.getSharedPreferences("widgets",0)
            val day=LocalDate.now().toString()
            val old=if(p.getString("countDay"+id,"")==day) p.getInt("count"+id,0) else 0
            val d=design(p.getInt("type"+id,0))
            val result=if(d.kind=="habit") 1-old.coerceIn(0,1) else (old+i.getIntExtra("delta",1)).coerceAtLeast(0)
            p.edit().putInt("count"+id,result).putString("countDay"+id,day).apply()
            update(c,AppWidgetManager.getInstance(c),id)
        }
    }
    override fun onDeleted(c:Context,ids:IntArray) {
        val e=c.getSharedPreferences("widgets",0).edit()
        ids.forEach { id -> listOf("type","style","apps","text","target","city","count","countDay","weather").forEach { e.remove(it+id) } };e.apply()
    }
    companion object {
        fun update(c:Context,m:AppWidgetManager,id:Int) {
            val p=c.getSharedPreferences("widgets",0)
            val d=design(p.getInt("type"+id,0))
            m.updateAppWidget(id,render(c,d,p.getInt("style"+id,-1),id))
        }
        fun refreshWeather(c:Context,m:AppWidgetManager,id:Int) {
            val p=c.getSharedPreferences("widgets",0)
            if(design(p.getInt("type"+id,0)).kind!="weather")return
            val city=p.getString("city"+id,"الكويت")?:"الكويت"
            val coordinates=(cities.find { it.first==city }?:cities.first()).second.split(",")
            try {
                val conn=URL("https://api.open-meteo.com/v1/forecast?latitude="+coordinates[0]+"&longitude="+coordinates[1]+"&current=temperature_2m,weather_code").openConnection()
                conn.connectTimeout=5000;conn.readTimeout=5000
                val obj=conn.getInputStream().bufferedReader().use { JSONObject(it.readText()).getJSONObject("current") }
                val code=obj.getInt("weather_code")
                val desc=when(code){0->"صافٍ";1,2,3->"غائم جزئياً";45,48->"ضباب";in 51..67->"أمطار";in 71..77->"ثلوج";else->"غائم"}
                p.edit().putString("weather"+id,obj.getDouble("temperature_2m").toInt().toString()+"°  •  "+desc+"  •  "+city).apply()
                update(c,m,id)
            }catch(_:Exception){}
        }
        fun render(c:Context,d:Design,theme:Int=-1,id:Int=-1):RemoteViews {
            val style=if(theme in 0..5)theme else d.theme
            val fg=if(style in lightThemeIds)0xff173B2C.toInt() else Color.WHITE
            val accent=if(style in lightThemeIds)0xff68583A.toInt() else 0xffF2E2B5.toInt()
            val v=RemoteViews(c.packageName,if(d.kind=="analog")R.layout.widget_analog else R.layout.widget_card)
            v.setInt(R.id.card,"setBackgroundResource",bg[style])
            val p=c.getSharedPreferences("widgets",0)
            val date=LocalDate.now()
            val full=date.format(DateTimeFormatter.ofPattern("EEEE، d MMMM",ar))
            val title=d.name
            if(id>=0){
                val intent=Intent(c,WidgetConfigActivity::class.java).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,id)
                v.setOnClickPendingIntent(R.id.card,PendingIntent.getActivity(c,id,intent,PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
            }
            if(d.kind=="analog")return v
            listOf(R.id.title,R.id.detail,R.id.plus,R.id.minus).forEach{v.setTextColor(it,accent)}
            listOf(R.id.value,R.id.clock).forEach{v.setTextColor(it,fg)}
            fun value(text:String,size:Float=24f){
                v.setViewVisibility(R.id.value,View.VISIBLE);v.setTextViewText(R.id.value,text)
                v.setTextViewTextSize(R.id.value,android.util.TypedValue.COMPLEX_UNIT_SP,size)
            }
            fun heading(s:String){v.setTextViewText(R.id.title,s)}
            fun detail(s:String){v.setTextViewText(R.id.detail,s)}
            fun progress(n:Int){v.setViewVisibility(R.id.progress,View.VISIBLE);v.setProgressBar(R.id.progress,100,n,false)}
            v.setViewVisibility(R.id.clock,View.GONE);heading(title);detail("")
            when(d.kind) {
                "clock","weather" -> {
                    v.setViewVisibility(R.id.clock,View.VISIBLE)
                    val format=when(d.variant){1->"HH\\nmm";2->"HH : mm";else->"HH:mm"}.replace("\\n","\n")
                    v.setCharSequence(R.id.clock,"setFormat24Hour",format)
                    v.setCharSequence(R.id.clock,"setFormat12Hour",format)
                    v.setTextViewTextSize(R.id.clock,android.util.TypedValue.COMPLEX_UNIT_SP,if(d.variant==1)32f else 36f)
                    heading(if(d.kind=="weather")"الوقت • الطقس" else if(d.variant==1)"✦  "+title else title)
                    detail(if(d.kind=="weather") if(id<0)"24°  •  غائم جزئياً" else p.getString("weather"+id,"اختر المدينة لتحديث الطقس")?:"" else full)
                }
                "date" -> { heading(date.format(DateTimeFormatter.ofPattern("EEEE",ar)));value(if(d.variant==2)full else date.dayOfMonth.toString(),if(d.variant==2)23f else 46f);detail(date.format(DateTimeFormatter.ofPattern("MMMM yyyy",ar))) }
                "hijri" -> {heading("☾  التاريخ الهجري");value(runCatching{HijrahDate.now().format(DateTimeFormatter.ofPattern("d MMMM yyyy",ar))}.getOrDefault("—"),21f);detail(if(d.variant==1)full else "هـ")}
                "battery" -> {val level=c.getSystemService(BatteryManager::class.java).getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);heading("⚡  البطارية");value(if(level in 0..100)"$level%" else "—",36f);if(d.variant!=0&&level in 0..100)progress(level);detail("الطاقة المتبقية")}
                "calendar" -> {heading(date.format(DateTimeFormatter.ofPattern("MMMM yyyy",ar)));val first=date.withDayOfMonth(1);val pad=first.dayOfWeek.value%7;val cells=List(pad){"  "}+(1..date.lengthOfMonth()).map{it.toString().padStart(2,' ')};value(cells.chunked(7).joinToString("\n"){it.joinToString("  ")},13f);detail("اليوم "+date.dayOfMonth)}
                "week" -> {heading("أيام الأسبوع");value("س  أ  ن  ث  ر  خ  ج",19f);detail(full)}
                "year","month" -> {val n=if(d.kind=="year")date.dayOfYear*100/date.lengthOfYear() else date.dayOfMonth*100/date.lengthOfMonth();value("$n%",36f);progress(n);detail(full)}
                "verse" -> {heading("﴿ آية قرآنية ﴾");value(if(d.variant==1)"إِنَّ مَعَ الْعُسْرِ يُسْرًا" else "أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ",20f);detail(if(d.variant==1)"الشرح • ٦" else "الرعد • ٢٨")}
                "dua" -> {heading("دعاء اليوم");value(if(d.variant==1)"رَبِّ اشْرَحْ لِي صَدْرِي" else "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً",20f);detail("ذكر ودعاء")}
                "morning" -> {heading("☀ أذكار الصباح");value("أصبحنا وأصبح الملك لله",20f);detail("الحمد لله")}
                "evening" -> {heading("☾ أذكار المساء");value("أمسينا وأمسى الملك لله",20f);detail("الحمد لله")}
                "quote" -> {heading("رسالة اليوم");value("خطوة صغيرة كل يوم",23f);detail("استمر • أنت قادر")}
                "note" -> {heading("ملاحظتي");value(if(id<0)"اكتب أفكارك هنا" else p.getString("text"+id,"")?.ifBlank{"اضغط لكتابة ملاحظة"}?:"",19f)}
                "countdown" -> {heading(p.getString("text"+id,"")?.ifBlank{"موعد مهم"}?:"موعد مهم");val target=runCatching{LocalDate.parse(p.getString("target"+id,""))}.getOrNull();value(if(id<0)"٢١" else if(target==null)"—" else ChronoUnit.DAYS.between(date,target).coerceAtLeast(0).toString(),37f);detail("يوم متبقي")}
                "counter","habit" -> {
                    val count=if(p.getString("countDay"+id,"")==date.toString())p.getInt("count"+id,0) else 0
                    heading(if(d.id==46)"أكواب الماء" else if(d.kind=="habit")p.getString("text"+id,"")?.ifBlank{"عادة اليوم"}?:"عادة اليوم" else if(d.id==24||d.id==25)"سبحان الله" else "العداد اليومي")
                    value(if(d.kind=="habit") if(count>0)"✓ تم" else "○ لم يتم" else count.toString(),30f)
                    detail("اضغط للتحديث")
                    if(id>=0) {
                        fun tap(delta:Int)=PendingIntent.getBroadcast(c,id*3+delta+1,Intent(c,ArabicWidget::class.java).setAction("com.khairyeid.widgetarabi.COUNT").putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,id).putExtra("delta",delta),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
                        v.setViewVisibility(R.id.actions,View.VISIBLE);v.setOnClickPendingIntent(R.id.plus,tap(1));v.setOnClickPendingIntent(R.id.minus,tap(-1))
                    }
                }
                "folder" -> {
                    heading(p.getString("text"+id,"")?.ifBlank{"تطبيقاتي"}?:"تطبيقاتي")
                    v.setViewVisibility(R.id.folder_grid,View.VISIBLE)
                    v.setViewVisibility(R.id.detail,View.GONE)
                    val (cols,rows)=folderDimensions(d)
                    val apps=if(id<0)installedApps(c).take(cols*rows).map{it.activityInfo.packageName} else (p.getString("apps"+id,"")?:"").split("|").filter{it.isNotBlank()}
                    if(apps.isEmpty()){v.setViewVisibility(R.id.folder_grid,View.GONE);value("＋",36f);detail("اضغط لاختيار التطبيقات");v.setViewVisibility(R.id.detail,View.VISIBLE)}
                    else {
                        for(row in 0 until rows){
                            val rv=RemoteViews(c.packageName,R.layout.widget_folder_row)
                            for(col in 0 until cols){
                                val app=apps.getOrNull(row*cols+col)
                                val item=RemoteViews(c.packageName,R.layout.widget_folder_item)
                                if(app!=null) {
                                    runCatching { item.setImageViewBitmap(R.id.icon,iconBitmap(c.packageManager.getApplicationIcon(app))) }
                                    c.packageManager.getLaunchIntentForPackage(app)?.let{ launch -> item.setOnClickPendingIntent(R.id.item,PendingIntent.getActivity(c,(id*31+row*cols+col),launch,PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)) }
                                }
                                rv.addView(R.id.row,item)
                            }
                            v.addView(R.id.folder_grid,rv)
                        }
                    }
                }
            }
            return v
        }
    }
}
