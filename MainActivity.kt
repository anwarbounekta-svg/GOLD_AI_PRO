package com.goldai.pro
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import java.util.Locale

private val bg=Color(0xFF0B0D10);private val panel=Color(0xFF171B21);private val gold=Color(0xFFE4B84D);private val muted=Color(0xFF9AA3AE)
class MainActivity:ComponentActivity(){override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);setContent{App()}}}
@Composable fun App(){
 var snap by remember{mutableStateOf<Snapshot?>(null)};var busy by remember{mutableStateOf(false)};var error by remember{mutableStateOf<String?>(null)};val scope= rememberCoroutineScope()
 fun refresh(){scope.launch{busy=true;error=null;try{snap=XausApi.load()}catch(e:Exception){error=e.message?:"فشل الاتصال"}finally{busy=false}}}
 LaunchedEffect(Unit){refresh()}
 MaterialTheme(colorScheme=darkColorScheme(background=bg,surface=panel,primary=gold)){
  Column(Modifier.fillMaxSize().background(bg).verticalScroll(rememberScrollState()).padding(18.dp),verticalArrangement=Arrangement.spacedBy(13.dp)){
   Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){Column{Text("GOLD AI PRO",color=gold,fontSize=23.sp,fontWeight=FontWeight.Black);Text("مساعد التحليل الفني للذهب",color=muted,fontSize=12.sp)};Text("● إشارات فقط",color=Color(0xFF39C98A))}
   CardPanel{Text("XAU/USD",color=muted);Text(snap?.let{"$"+f(it.price)}?:"— — —",color=gold,fontSize=30.sp,fontWeight=FontWeight.Bold);Text(snap?.let{"وقت السعر: ${it.asOf}"}?:"جاري جلب السعر…",color=muted,fontSize=10.sp);Text(snap?.let{"حالة البيانات: ${it.state} · عمر السعر: ${it.age?: "—"} ثانية"}?:"المصدر XAUS · مجاني دون مفتاح",color=muted,fontSize=10.sp)}
   CardPanel{Text("الإشارة الفنية · شموع 5 دقائق",color=gold,fontWeight=FontWeight.Bold);val s=snap?.signal;val c=when(s?.side){"BUY"->Color(0xFF39C98A);"SELL"->Color(0xFFFF6B6B);else->gold};Text(s?.side?:if(busy)"جارٍ التحليل…" else "لا توجد إشارة",color=c,fontSize=27.sp,fontWeight=FontWeight.Black);if(s!=null){Text("توافق المؤشرات: ${s.confidence}% (ليس احتمال ربح)",color=muted,fontSize=11.sp);Text(s.reason,color=Color.White);RowData("الدخول",f(s.entry));RowData("وقف الخسارة",s.sl?.let{f(it)}?:"—");RowData("الهدف 1",s.t1?.let{f(it)}?:"—");RowData("الهدف 2",s.t2?.let{f(it)}?:"—");RowData("الهدف 3",s.t3?.let{f(it)}?:"—")}}
   CardPanel{Text("المؤشرات",color=gold,fontWeight=FontWeight.Bold);val s=snap?.signal;RowData("RSI 14",s?.let{f(it.rsi)}?:"—");RowData("EMA 20",s?.let{f(it.e20)}?:"—");RowData("EMA 50",s?.let{f(it.e50)}?:"—");RowData("MACD Histogram",s?.let{f(it.macd)}?:"—");RowData("ATR 14",s?.let{f(it.atr)}?:"—")}
   if(error!=null)CardPanel{Text("تعذر التحديث: $error",color=Color(0xFFFF6B6B))}
   Button(onClick={refresh()},enabled=!busy,modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=gold,contentColor=bg)){Text(if(busy)"جارٍ التحديث…" else "تحديث السعر والتحليل")}
   Text("المحرك الحالي قواعد فنية أولية وليس نموذجاً متعلماً. سعر XAUS مرجعي وليس سعر تنفيذ وسيط. اختبر تجريبياً ولا تعتبر الإشارات ضماناً للربح.",color=muted,fontSize=10.sp)
   Text("المصدر: xaus.com · شموع 5 دقائق مرجعية، وليست حجماً مركزياً لسوق الذهب الفوري.",color=muted,fontSize=10.sp)
  }
 }
}
@Composable private fun CardPanel(content:@Composable ColumnScope.()->Unit){Card(colors=CardDefaults.cardColors(containerColor=panel),shape=RoundedCornerShape(18.dp)){Column(Modifier.fillMaxWidth().padding(16.dp),content=content)}}
@Composable private fun RowData(k:String,v:String){Row(Modifier.fillMaxWidth().padding(vertical=3.dp),horizontalArrangement=Arrangement.SpaceBetween){Text(k,color=muted,fontSize=12.sp);Text(v,color=Color.White,fontSize=12.sp,fontWeight=FontWeight.SemiBold)}}
private fun f(v:Double)=String.format(Locale.US,"%.2f",v)
