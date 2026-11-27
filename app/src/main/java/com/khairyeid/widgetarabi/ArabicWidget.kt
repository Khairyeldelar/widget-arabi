package com.khairyeid.widgetarabi

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.os.BatteryManager
import android.view.View
import android.widget.RemoteViews
import android.graphics.Color

class ArabicWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { update(context, manager, it) }
    }
    override fun onDeleted(context: Context, ids: IntArray) {
        val editor = context.getSharedPreferences("widgets", 0).edit()
        ids.forEach { editor.remove("type"+it).remove("style"+it) }
        editor.apply()
    }
    companion object {
        fun update(context: Context, manager: AppWidgetManager, id: Int) {
            val prefs = context.getSharedPreferences("widgets", 0)
            val type = prefs.getInt("type"+id, 0)
            val style = prefs.getInt("style"+id, 0).coerceIn(0,2)
            val foreground = intArrayOf(Color.WHITE, 0xff182d40.toInt(), Color.WHITE)[style]
            val accent = intArrayOf(0xffc8f6ae.toInt(),0xff49635a.toInt(),0xffffd2a5.toInt())[style]
            val views = RemoteViews(context.packageName, R.layout.widget_card)
            views.setInt(R.id.card, "setBackgroundColor", intArrayOf(0xff16293d.toInt(),0xffe5f2df.toInt(),0xff62384b.toInt())[style])
            for (view in intArrayOf(R.id.clock,R.id.value)) views.setTextColor(view,foreground)
            for (view in intArrayOf(R.id.title,R.id.date)) views.setTextColor(view,accent)
            views.setTextViewText(R.id.title, listOf("الوقت الآن","التاريخ اليوم","البطارية")[type.coerceIn(0,2)])
            views.setViewVisibility(R.id.clock, if(type==0) View.VISIBLE else View.GONE)
            views.setViewVisibility(R.id.value, if(type==2) View.VISIBLE else View.GONE)
            if(type==2) {
                val level = context.getSystemService(BatteryManager::class.java).getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
                views.setTextViewText(R.id.value, if(level in 0..100) "$level%" else "—")
            }
            val intent = Intent(context, WidgetConfigActivity::class.java).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,id)
            views.setOnClickPendingIntent(R.id.card, PendingIntent.getActivity(context,id,intent,PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
            manager.updateAppWidget(id,views)
        }
    }
}
