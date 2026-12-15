package com.puzzlex.mindchallenge

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONObject

private val bg=Color(0xFF10111A); private val panel=Color(0xFF202236); private val violet=Color(0xFF9382FF); private val mint=Color(0xFF55D6BE)
private data class Mode(val id:String,val name:String,val art:String,val desc:String)
private val modes=listOf(Mode("rope","Arrow & Rope Puzzle","🪢 ➡️","Untangle the rope by following directional clues."),Mode("picture","Picture Quiz","🖼️ 🔍","Identify the object shown in each picture."),Mode("number","Number Challenge","🔢 ➕","Solve five quick maths rounds."),Mode("memory","Memory Test","🧠 🃏","Flip cards and match all four pairs."),Mode("daily","Daily Brain Challenge","✨ 🧩","Complete number patterns and sequences."))
class MainActivity:ComponentActivity(){override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);AppwriteSessionManager.initialize(applicationContext);setContent{MaterialTheme(colorScheme=darkColorScheme(primary=violet,secondary=mint,background=bg,surface=panel)){var status by remember{mutableStateOf("Connecting to Appwrite…")};LaunchedEffect(Unit){status=try{AppwriteSessionManager.restoreOrCreateDeviceSession();AppwriteSessionManager.callApi("/health");"Appwrite + PuzzleX API connected"}catch(e:Exception){"Offline mode • Appwrite unavailable"}};Home(status)}}}}
@Composable private fun Home(status:String){
 val context= LocalContext.current
 val prefs= remember { context.getSharedPreferences("puzzlex_local",0) }
 var game by remember{mutableStateOf<String?>(null)}
 var tab by remember{mutableIntStateOf(0)}
 var wins by remember{mutableIntStateOf(prefs.getInt("wins",0))}
 var played by remember{mutableIntStateOf(prefs.getInt("played",0))}
 var username by remember{mutableStateOf(prefs.getString("username","") ?: "")}
 var nameInput by remember{mutableStateOf(username)}
 var lastGame by remember{mutableStateOf(prefs.getString("last_game","Not played yet") ?: "Not played yet")};var cloudMessage by remember{mutableStateOf("Checking cloud profile…")};val scope= rememberCoroutineScope()
 LaunchedEffect(wins,played,username,lastGame){prefs.edit().putInt("wins",wins).putInt("played",played).putString("username",username).putString("last_game",lastGame).apply()};fun launchGame(m:Mode){played++;lastGame=m.name;game=m.id;val key=when(m.id){"rope"->"arrow-puzzle";"picture"->"picture-quiz";"number"->"number-challenge";"memory"->"memory-test";else->"daily-brain-challenge"};if(username.isNotBlank())scope.launch{try{AppwriteSessionManager.callApi("/game/start","POST",JSONObject().put("gameKey",key).toString())}catch(e:Exception){cloudMessage="Cloud game session unavailable; playing offline."}}};LaunchedEffect(Unit){try{val profile=JSONObject(AppwriteSessionManager.callApi("/profile"));if(profile.optBoolean("registered")){val player=profile.getJSONObject("player");username=player.optString("username");nameInput=username;cloudMessage="Cloud profile loaded."}else cloudMessage="Choose a username to reserve it on the server."}catch(e:Exception){cloudMessage="Cloud profile unavailable: "+(e.message ?: "connection error")}}
 Scaffold(containerColor=bg,bottomBar={NavigationBar(containerColor=panel){NavigationBarItem(tab==0,{game=null;tab=0},icon={Text("🎮")},label={Text("Games")});NavigationBarItem(tab==1,{game=null;tab=1},icon={Text("🏆")},label={Text("Ranks")});NavigationBarItem(tab==2,{game=null;tab=2},icon={Text("👤")},label={Text("Profile")})}}){pad->
 if(game!=null){GamePage(game!!,{game=null},{wins++})}
 else LazyColumn(Modifier.fillMaxSize().padding(pad).padding(horizontal=18.dp),verticalArrangement=Arrangement.spacedBy(14.dp),contentPadding=PaddingValues(top=22.dp,bottom=24.dp)){
 item{Text("PuzzleX",fontSize=32.sp,fontWeight=FontWeight.Black,color=Color.White);Text("PLAY. THINK. CONQUER.",color=violet,letterSpacing=2.sp);Text(status,color=mint,fontSize=12.sp);Spacer(Modifier.height(4.dp));Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){Stat("GAMES PLAYED",played.toString(),Modifier.weight(1f));Stat("WINS",wins.toString(),Modifier.weight(1f))}}
 if(tab==0){
 item{Text("Choose your challenge",fontSize=22.sp,fontWeight=FontWeight.Bold,color=Color.White)}
 items(modes){m->Card(Modifier.fillMaxWidth().clickable{launchGame(m)},colors=CardDefaults.cardColors(containerColor=panel),shape=RoundedCornerShape(20.dp)){Column(Modifier.padding(14.dp)){Box(Modifier.fillMaxWidth().height(112.dp).background(Color(0xFF30334D),RoundedCornerShape(14.dp)),contentAlignment=Alignment.Center){Text(m.art,fontSize=48.sp)};Spacer(Modifier.height(10.dp));Row(verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text(m.name,color=Color.White,fontWeight=FontWeight.Bold,fontSize=18.sp);Text(m.desc,color=Color(0xFFBDBAD4),fontSize=12.sp)};Button(onClick={launchGame(m)}){Text("PLAY")}};Text("How to play: "+m.desc,color=Color.Gray,fontSize=11.sp)}}}
 item{Text("Games are playable offline. Cloud profile and game sessions sync to Appwrite; verified rewards and ranked competition are still in development.",color=Color.Gray,fontSize=11.sp)}
 }else if(tab==1){
 item{Text("🏆 Weekly leaderboard",color=Color.White,fontSize=22.sp,fontWeight=FontWeight.Bold)}
 item{PanelInfo("Online ranking is not active yet","Ranks will be calculated from server-verified wins. This build does not invent online scores or use coins to rank players.")}
 item{PanelInfo("Your device stats","Games played: $played\nWins: $wins\nLast game: $lastGame")}
 }else{
 item{Text("👤 Player profile",color=Color.White,fontSize=22.sp,fontWeight=FontWeight.Bold)}
 item{PanelInfo("Device profile","Your display name is stored on this device. Your Appwrite account is device-bound; a username reservation is stored in the cloud, but username alone cannot recover a lost device session.")}
 item{OutlinedTextField(value=nameInput,onValueChange={nameInput=it.take(24)},label={Text("Choose a username")},singleLine=true,modifier=Modifier.fillMaxWidth(),colors=OutlinedTextFieldDefaults.colors(focusedTextColor=Color.White,unfocusedTextColor=Color.White))}
 item{Button(onClick={scope.launch{try{val result=JSONObject(AppwriteSessionManager.callApi("/profile/register","POST",JSONObject().put("username",nameInput.trim()).toString()));if(result.optBoolean("ok")){username=result.getJSONObject("player").optString("username",nameInput.trim());cloudMessage="Username successfully reserved in Appwrite."}else cloudMessage=result.optString("message","Could not reserve username.")}catch(e:Exception){cloudMessage=e.message ?: "Username registration failed."}}},modifier=Modifier.fillMaxWidth(),enabled=nameInput.trim().length>=3){Text("Reserve username")}}
 item{Text(if(username.isBlank())"No username saved" else "Player: $username",color=mint,fontWeight=FontWeight.Bold)}
 item{Text(cloudMessage,color=Color(0xFFBDBAD4),fontSize=12.sp)}
 item{PanelInfo("Coins & rewards","Coins are not enabled in this build. Rewarded ads and server-side reward verification must be integrated before coins can be safely issued.")}
 }
 }
 }}
@Composable private fun Stat(label:String,value:String,modifier:Modifier){Card(modifier,colors=CardDefaults.cardColors(containerColor=panel),shape=RoundedCornerShape(16.dp)){Column(Modifier.padding(14.dp)){Text(label,color=Color.LightGray,fontSize=10.sp);Text(value,color=Color.White,fontSize=24.sp,fontWeight=FontWeight.Bold)}}}
@Composable private fun PanelInfo(title:String,body:String){Card(colors=CardDefaults.cardColors(containerColor=panel),shape=RoundedCornerShape(18.dp)){Column(Modifier.padding(18.dp)){Text(title,color=Color.White,fontWeight=FontWeight.Bold,fontSize=17.sp);Spacer(Modifier.height(8.dp));Text(body,color=Color(0xFFBDBAD4),fontSize=13.sp)}}}
@Composable private fun GamePage(id:String,back:()->Unit,win:()->Unit){var awarded by remember(id){mutableStateOf(false)};val safeWin={if(!awarded){awarded=true;win()}};Column(Modifier.fillMaxSize().background(bg).padding(18.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){Text("‹  ALL GAMES",color=mint,fontWeight=FontWeight.Bold,modifier=Modifier.clickable{back()}.padding(vertical=5.dp));when(id){"rope"->RopeGame(safeWin);"picture"->PictureGame(safeWin);"number"->NumberGame(safeWin);"memory"->MemoryGame(safeWin);else->DailyGame(safeWin)}}}
@Composable private fun Heading(title:String,desc:String){Text(title,color=Color.White,fontSize=23.sp,fontWeight=FontWeight.ExtraBold);Text(desc,color=Color.LightGray,fontSize=13.sp)}
@Composable private fun Msg(s:String){Text(s,color=mint,fontWeight=FontWeight.Bold,textAlign=TextAlign.Center,modifier=Modifier.fillMaxWidth().padding(vertical=5.dp))}
@Composable private fun Choice(s:String,on:()->Unit){Button(onClick=on,modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=panel)){Text(s,color=Color.White)}}
@Composable private fun RopeGame(win:()->Unit){
 var n by remember{mutableIntStateOf(0)}
 var msg by remember{mutableStateOf("Follow the glowing arrow to free each rope knot.")}
 val dirs=listOf("⬆️","➡️","⬇️","⬅️","➡️")
 val ans=listOf("UP","RIGHT","DOWN","LEFT","RIGHT")
 Heading("🪢 Rope Escape • ${n+1}/5","Untangle the crossed ropes. Follow the arrow to guide the rope to the EXIT.")
 Box(Modifier.fillMaxWidth().height(170.dp).background(panel,RoundedCornerShape(18.dp))){
  Canvas(Modifier.fillMaxSize()){
   val w=size.width;val h=size.height;val sw=11.dp.toPx()
   val ropeA=Path().apply{moveTo(w*.06f,h*.72f);cubicTo(w*.20f,h*.05f,w*.34f,h*.05f,w*.50f,h*.58f);cubicTo(w*.64f,h*.98f,w*.77f,h*.08f,w*.94f,h*.52f)}
   val ropeB=Path().apply{moveTo(w*.06f,h*.30f);cubicTo(w*.22f,h*.94f,w*.37f,h*.94f,w*.51f,h*.34f);cubicTo(w*.66f,h*.02f,w*.79f,h*.94f,w*.94f,h*.68f)}
   drawPath(ropeA,Color(0xFFE4A65B),style=Stroke(width=sw,cap=StrokeCap.Round))
   drawPath(ropeB,Color(0xFF65C9C1),style=Stroke(width=sw,cap=StrokeCap.Round))
   listOf(Offset(w*.22f,h*.48f),Offset(w*.50f,h*.46f),Offset(w*.78f,h*.50f)).forEach{drawCircle(Color(0xFFFFD98B),radius=8.dp.toPx(),center=it)}
  }
  Text(dirs[n],fontSize=32.sp,modifier=Modifier.align(Alignment.Center).background(Color(0xCC202236),RoundedCornerShape(50)).padding(8.dp))
  Text("EXIT",color=mint,fontSize=10.sp,fontWeight=FontWeight.Bold,modifier=Modifier.align(Alignment.BottomEnd).padding(10.dp))
 }
 listOf("UP","RIGHT","DOWN","LEFT").forEach{Choice(it){if(it==ans[n]){if(n==4){msg="🎉 Rope freed! Level completed.";win()}else{n++;msg="Knot released. Keep going."}}else msg="Wrong direction. Follow the arrow."}}
 Msg(msg)
 Choice("Restart rope puzzle"){n=0;msg="Follow the glowing arrow to free each rope knot."}
}
@Composable private fun PictureGame(win:()->Unit){val pics=listOf("🍎" to ("Which one is a fruit?" to listOf("Apple","Car","Clock")),"🚲" to ("Which is used for transport?" to listOf("Cloud","Bicycle","Cup")),"🐘" to ("Which animal has a trunk?" to listOf("Tiger","Rabbit","Elephant")));var n by remember{mutableIntStateOf(0)};var msg by remember{mutableStateOf("Study the picture and choose its name.")};val p=pics[n];Heading("🖼️ Picture Quiz • ${n+1}/3","Picture identification round");Box(Modifier.fillMaxWidth().height(160.dp).background(panel,RoundedCornerShape(18.dp)),contentAlignment=Alignment.Center){Text(p.first,fontSize=86.sp)};Text(p.second.first,color=Color.White,fontSize=18.sp);p.second.second.forEach{Choice(it){if(it==listOf("Apple","Bicycle","Elephant")[n]){if(n==2){msg="Quiz completed!";win()}else{n++;msg="Correct! Next picture."}}else msg="Try again. Look at the image."}};Msg(msg);Choice("Restart picture quiz"){n=0;msg="Study the picture and choose its name."}}
@Composable private fun NumberGame(win:()->Unit){val qs=listOf(7 to 5,9 to 6,8 to 4,13 to 7,6 to 6);var n by remember{mutableIntStateOf(0)};var msg by remember{mutableStateOf("Choose the correct sum.")};val q=qs[n];Heading("🔢 Number Challenge • ${n+1}/5","Solve each addition question.");Box(Modifier.fillMaxWidth().height(120.dp).background(panel,RoundedCornerShape(18.dp)),contentAlignment=Alignment.Center){Text("${q.first} + ${q.second} = ?",color=Color.White,fontSize=36.sp,fontWeight=FontWeight.Bold)};listOf(q.first+q.second,q.first+q.second+2,q.first+q.second-1).distinct().forEach{Choice(it.toString()){if(it==q.first+q.second){if(n==4){msg="All sums solved!";win()}else{n++;msg="Correct. Next round."}}else msg="Not correct. Calculate again."}};Msg(msg);Choice("Restart number challenge"){n=0;msg="Choose the correct sum."}}
@Composable private fun MemoryGame(win:()->Unit){val symbols=listOf("🍋","🚀","🐼","⭐","🍋","🚀","🐼","⭐");var deck by remember{mutableStateOf(symbols.shuffled())};var open by remember{mutableStateOf(setOf<Int>())};var matched by remember{mutableStateOf(setOf<Int>())};var msg by remember{mutableStateOf("Flip two cards and find matching pairs.")};LaunchedEffect(open){if(open.size==2){val pair=open.toList();if(deck[pair[0]]!=deck[pair[1]]){msg="No match. Remember their places.";delay(850);open=emptySet()}else{matched=matched+pair;open=emptySet();if(matched.size==8){msg="All pairs found! Great memory.";win()}}}};Heading("🧠 Memory Test","Find all four matching pairs. Remember card positions.");repeat(2){r->Row(horizontalArrangement=Arrangement.spacedBy(7.dp)){repeat(4){c->val i=r*4+c;val visible=i in open||i in matched;Card(Modifier.weight(1f).height(74.dp).clickable(enabled=!visible&&open.size<2){open=open+i},colors=CardDefaults.cardColors(containerColor=if(visible)Color(0xFF343653) else violet),shape=RoundedCornerShape(12.dp)){Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center){Text(if(visible)deck[i] else "?",fontSize=26.sp)}}}}};Text("Pairs found: ${matched.size/2}/4",color=mint);Msg(msg);Choice("Shuffle and play again"){deck=symbols.shuffled();open=emptySet();matched=emptySet();msg="Flip two cards and find matching pairs."}}
@Composable private fun DailyGame(win:()->Unit){val qs=listOf(Triple("2 • 4 • 6 • ?",8,listOf(7,8,10)),Triple("3 • 6 • 9 • ?",12,listOf(10,12,15)),Triple("5 • 10 • 15 • ?",20,listOf(18,20,25)));var n by remember{mutableIntStateOf(0)};var msg by remember{mutableStateOf("Find the missing number in the sequence.")};val q=qs[n];Heading("✨ Daily Brain Challenge • ${n+1}/3","Discover the pattern and choose the missing number.");Box(Modifier.fillMaxWidth().height(120.dp).background(panel,RoundedCornerShape(18.dp)),contentAlignment=Alignment.Center){Text(q.first,color=Color.White,fontSize=25.sp,fontWeight=FontWeight.Bold)};q.third.forEach{Choice(it.toString()){if(it==q.second){if(n==2){msg="Daily challenge complete!";win()}else{n++;msg="Pattern solved. Next one!"}}else msg="Try again. Find the pattern."}};Msg(msg);Choice("Restart daily challenge"){n=0;msg="Find the missing number in the sequence."}}
