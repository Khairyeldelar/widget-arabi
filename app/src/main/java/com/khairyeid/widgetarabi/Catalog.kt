package com.khairyeid.widgetarabi

data class Design(val id:Int,val category:String,val name:String,val kind:String,val theme:Int,val variant:Int=0,val size:String="2×2")
val categories = listOf("الكل","الساعات","التاريخ","الطقس","إسلامية","الطاقة","التقويم","المجلدات","إنتاجية")
val designs = listOf(
    Design(0,"الساعات","كلاسيك","clock",0), Design(1,"التاريخ","ورقة اليوم","date",1), Design(2,"الطاقة","الطاقة الخضراء","battery",0),
    Design(3,"الساعات","ساعة القمر","clock",2,1), Design(4,"الساعات","غروب","clock",3,2), Design(5,"الساعات","عقارب كلاسيكية","analog",1),
    Design(6,"الساعات","موجة زرقاء","clock",4,3), Design(7,"الساعات","الأرقام العملاقة","clock",5,1),
    Design(8,"التاريخ","تقويم ورقي","date",3,1), Design(9,"التاريخ","اليوم بالأحرف","date",5,2), Design(10,"التاريخ","هلال هجري","hijri",0),
    Design(11,"التاريخ","تاريخ مزدوج","hijri",1,1), Design(12,"التاريخ","تاريخ القمر","date",2,2),
    Design(13,"الطقس","أفق المدينة","weather",3,0,"4×2"), Design(14,"الطقس","سماء صافية","weather",4), Design(15,"الطقس","لوحة اليوم","weather",0,1,"4×2"),
    Design(16,"الطقس","الوقت والطقس","weather",2,2,"4×2"), Design(17,"الطقس","نسيم الصباح","weather",1,1,"4×2"),
    Design(18,"إسلامية","آية النور","verse",0,0,"4×2"), Design(19,"إسلامية","آية الصبر","verse",1,1,"4×2"),
    Design(20,"إسلامية","دعاء اليوم","dua",1,0,"4×2"), Design(21,"إسلامية","دعاء السكينة","dua",2,1,"4×2"),
    Design(22,"إسلامية","أذكار الصباح","morning",3,0,"4×2"), Design(23,"إسلامية","أذكار المساء","evening",2,0,"4×2"),
    Design(24,"إسلامية","تسبيح","counter",0,0,"4×2"), Design(25,"إسلامية","سبحان الله","counter",1),
    Design(26,"الطاقة","حلقة الطاقة","battery",2,1), Design(27,"الطاقة","شريط الشحن","battery",1,2,"4×1"),
    Design(28,"الطاقة","بطارية نيون","battery",4,1), Design(29,"الطاقة","نسبة بسيطة","battery",5),
    Design(30,"التقويم","الشهر","calendar",1,0,"4×3"), Design(31,"التقويم","تقويم الليل","calendar",2,0,"4×3"),
    Design(32,"التقويم","أيام الأسبوع","week",0,0,"4×1"), Design(33,"التقويم","أسبوع ملون","week",3,1,"4×1"),
    Design(34,"التقويم","تقدم العام","year",4), Design(35,"التقويم","تقدم الشهر","month",5),
    Design(36,"المجلدات","مربع ٤ تطبيقات","folder",0,0,"2×2"), Design(37,"المجلدات","شبكة ٩ تطبيقات","folder",1,1,"3×3"),
    Design(38,"المجلدات","شريط طولي","folder",2,2,"1×4"), Design(39,"المجلدات","شريط أفقي","folder",3,3,"4×1"),
    Design(40,"المجلدات","لوحة التطبيقات","folder",4,4,"4×2"), Design(41,"المجلدات","مجلد ميني","folder",5,0,"2×2"),
    Design(42,"إنتاجية","ملاحظة سريعة","note",1,0,"4×2"), Design(43,"إنتاجية","ورقة لاصقة","note",3),
    Design(44,"إنتاجية","عد تنازلي","countdown",0), Design(45,"إنتاجية","موعد مهم","countdown",2,1),
    Design(46,"إنتاجية","أكواب الماء","counter",4), Design(47,"إنتاجية","عادة اليوم","habit",1), Design(48,"إنتاجية","كلمة ملهمة","quote",5,0,"4×2"),
    Design(49,"إنتاجية","عداد يومي","counter",3)
)
fun design(id:Int) = designs.firstOrNull { it.id==id } ?: designs.first()
fun folderDimensions(d:Design) = when(d.variant){ 1 -> 3 to 3; 2 -> 1 to 4; 3 -> 4 to 1; 4 -> 4 to 2; else -> 2 to 2 }
val themeColors = intArrayOf(0xff174B39.toInt(),0xffF5E8D0.toInt(),0xff17243C.toInt(),0xffA75039.toInt(),0xff39738C.toInt(),0xffDDE6CB.toInt())
val lightThemeIds = setOf(1,5)
