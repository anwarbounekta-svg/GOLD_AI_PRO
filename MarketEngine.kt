package com.goldai.pro
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

data class Candle(val t:Long,val o:Double,val h:Double,val l:Double,val c:Double)
data class Signal(val side:String,val confidence:Int,val entry:Double,val sl:Double?,val t1:Double?,val t2:Double?,val t3:Double?,val rsi:Double,val e20:Double,val e50:Double,val macd:Double,val atr:Double,val reason:String)
data class Snapshot(val price:Double,val asOf:String,val state:String,val age:Long?,val signal:Signal)

object XausApi {
 private const val BASE="https://xaus.com/api/v1"
 private suspend fun get(path:String)=withContext(Dispatchers.IO){
  val c=URL(BASE+path).openConnection() as HttpURLConnection
  c.connectTimeout=12000;c.readTimeout=12000
  try { val code=c.responseCode;val stream=if(code in 200..299)c.inputStream else c.errorStream
   val body=stream.bufferedReader().use{it.readText()};if(code !in 200..299)error("HTTP $code");JSONObject(body)
  } finally {c.disconnect()}
 }
 suspend fun load():Snapshot {
  val q=get("/spot?currency=USD&unit=oz&compact=1")
  val state=q.optJSONObject("data_state")?:JSONObject()
  val price=q.optDouble("spot_usd_oz",Double.NaN);require(price.isFinite()&&price>0){"السعر غير متاح"}
  val age=if(state.isNull("age_seconds"))null else state.optLong("age_seconds")
  val chart=get("/chart?symbol=xau&range=5d&interval=5m")
  val arr=chart.optJSONArray("points")?:error("لا توجد شموع")
  val cs=buildList { for(i in 0 until arr.length()){val p=arr.getJSONObject(i);val x=Candle(p.optLong("t"),p.optDouble("o",Double.NaN),p.optDouble("h",Double.NaN),p.optDouble("l",Double.NaN),p.optDouble("c",Double.NaN));if(x.o.isFinite()&&x.h.isFinite()&&x.l.isFinite()&&x.c.isFinite())add(x)} }.sortedBy{it.t}
  require(cs.size>=60){"شموع غير كافية للتحليل (${cs.size})"}
  val chartState=chart.optJSONObject("data_state")?.optString("status","unknown")?:"unknown"
  val status=state.optString("status","unknown")
  return Snapshot(price,q.optString("price_as_of",q.optString("updated_at","غير محدد")),if(status=="fresh"&&chartState=="fresh")"fresh" else "$status / $chartState",age,Analyzer.run(cs))
 }
}

object Analyzer {
 fun run(cs:List<Candle>):Signal {
  val x=cs.map{it.c};val e20=ema(x,20);val e50=ema(x,50);val r=rsi(x,14)
  val ms=x.indices.map{i->if(i<25)0.0 else ema(x.take(i+1),12)-ema(x.take(i+1),26)}
  val hist=ema(x,12)-ema(x,26)-ema(ms,9)
  val tr=cs.zipWithNext().map{(a,b)->max(b.h-b.l,max(abs(b.h-a.c),abs(b.l-a.c)))}
  val atr=tr.takeLast(14).average().takeIf{it.isFinite()&&it>0}?:x.last()*0.001
  var score=0
  if(e20>e50&&x.last()>e20)score+=2
  if(e20<e50&&x.last()<e20)score-=2
  if(r in 52.0..68.0&&hist>0)score++
  if(r in 32.0..48.0&&hist<0)score--
  if(r>70)score--;if(r<30)score++
  val side=when{score>=3->"BUY";score<=-3->"SELL";else->"WAIT"}
  val entry=x.last();val dist=max(atr*1.5,entry*0.001);val dir=if(side=="BUY")1.0 else -1.0
  fun target(n:Int)=if(side=="WAIT")null else entry+dir*dist*n
  val sl=if(side=="WAIT")null else entry-dir*dist
  val why=when(side){"BUY"->"اتجاه EMA صاعد مع تأكيد الزخم.";"SELL"->"اتجاه EMA هابط مع تأكيد الزخم.";else->"توافق المؤشرات غير كافٍ؛ الانتظار أفضل."}
  return Signal(side,min(95,50+abs(score)*10),entry,sl,target(1),target(2),target(3),r,e20,e50,hist,atr,why)
 }
 private fun ema(v:List<Double>,p:Int):Double {if(v.isEmpty())return 0.0;val k=2.0/(p+1);var e=v.take(p).average();for(i in p until v.size)e=v[i]*k+e*(1-k);return e}
 private fun rsi(v:List<Double>,p:Int):Double {if(v.size<=p)return 50.0;var g=0.0;var l=0.0;for(i in 1..p){val d=v[i]-v[i-1];if(d>=0)g+=d else l-=d};var ag=g/p;var al=l/p;for(i in p+1 until v.size){val d=v[i]-v[i-1];ag=(ag*(p-1)+max(d,0.0))/p;al=(al*(p-1)+max(-d,0.0))/p};if(al==0.0)return 100.0;val rs=ag/al;return 100-100/(1+rs)}
}
