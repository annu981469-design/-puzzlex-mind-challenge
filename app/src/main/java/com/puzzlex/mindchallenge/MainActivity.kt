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
private val modes=listOf(Mode("rope","Arrow Escape","↗️ ➡️ ↘️","Tap clear arrows to shoot them off the board."),Mode("picture","Picture Quiz","🖼️ 🔎","Identify pictures in progressive levels."),Mode("number","Number Challenge","🔢 ⚡","Fresh generated maths questions each level."),Mode("memory","Memory Test","🧠 🃏","Match hidden pairs; every level reshuffles."),Mode("daily","Daily Brain Challenge","✨ 🧩","Crack a new number pattern every level."),Mode("gk","General Knowledge","🌍 🏆","Four options. Choose the one correct answer."))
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
 LaunchedEffect(wins,played,username,lastGame){prefs.edit().putInt("wins",wins).putInt("played",played).putString("username",username).putString("last_game",lastGame).apply()};fun launchGame(m:Mode){played++;lastGame=m.name;game=m.id;val key=when(m.id){"rope"->"arrow-puzzle";"picture"->"picture-quiz";"number"->"number-challenge";"memory"->"memory-test";"gk"->"general-knowledge";else->"daily-brain-challenge"};if(username.isNotBlank())scope.launch{try{AppwriteSessionManager.callApi("/game/start","POST",JSONObject().put("gameKey",key).toString())}catch(e:Exception){cloudMessage="Cloud game session unavailable; playing offline."}}};LaunchedEffect(status){if(status.contains("connected")){try{val profile=JSONObject(AppwriteSessionManager.callApi("/profile"));if(profile.optBoolean("registered")){val player=profile.getJSONObject("player");username=player.optString("username");nameInput=username;cloudMessage="Cloud profile loaded."}else cloudMessage="Choose a username to reserve it on the server."}catch(e:Exception){cloudMessage="Cloud profile unavailable: "+(e.message ?: "connection error")}}}
 Scaffold(containerColor=bg,bottomBar={NavigationBar(containerColor=panel){NavigationBarItem(tab==0,{game=null;tab=0},icon={Text("🎮")},label={Text("Games")});NavigationBarItem(tab==1,{game=null;tab=1},icon={Text("🏆")},label={Text("Ranks")});NavigationBarItem(tab==2,{game=null;tab=2},icon={Text("👤")},label={Text("Profile")})}}){pad->
 if(game!=null){GamePage(game!!,{game=null},{wins++})}
 else LazyColumn(Modifier.fillMaxSize().padding(pad).padding(horizontal=18.dp),verticalArrangement=Arrangement.spacedBy(14.dp),contentPadding=PaddingValues(top=22.dp,bottom=24.dp)){
 item{Text("PuzzleX",fontSize=32.sp,fontWeight=FontWeight.Black,color=Color.White);Text("PLAY. THINK. CONQUER.",color=violet,letterSpacing=2.sp);Text(status,color=mint,fontSize=12.sp);Spacer(Modifier.height(4.dp));Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){Stat("GAMES PLAYED",played.toString(),Modifier.weight(1f));Stat("WINS",wins.toString(),Modifier.weight(1f))}}
 if(tab==0){
 item{Text("Choose your challenge",fontSize=22.sp,fontWeight=FontWeight.Bold,color=Color.White)}
 items(modes){m->Card(Modifier.fillMaxWidth().clickable{launchGame(m)},colors=CardDefaults.cardColors(containerColor=panel),shape=RoundedCornerShape(20.dp)){Column(Modifier.padding(14.dp)){Box(Modifier.fillMaxWidth().height(124.dp).background(when(m.id){"rope"->Color(0xFF243C5A);"picture"->Color(0xFF55375E);"number"->Color(0xFF31534F);"memory"->Color(0xFF4C3C66);"daily"->Color(0xFF59482D);else->Color(0xFF284D67)},RoundedCornerShape(14.dp)),contentAlignment=Alignment.Center){Text(m.art,fontSize=50.sp)};Spacer(Modifier.height(10.dp));Row(verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text(m.name,color=Color.White,fontWeight=FontWeight.Bold,fontSize=18.sp);Text(m.desc,color=Color(0xFFBDBAD4),fontSize=12.sp)};Button(onClick={launchGame(m)}){Text("PLAY")}};Text("How to play: "+m.desc,color=Color.Gray,fontSize=11.sp)}}}
 item{Text("Games are playable offline. Cloud profile and game sessions sync to Appwrite; verified rewards and ranked competition are still in development.",color=Color.Gray,fontSize=11.sp)}
 }else if(tab==1){
 item{Text("🏆 Weekly leaderboard",color=Color.White,fontSize=22.sp,fontWeight=FontWeight.Bold)}
 item{PanelInfo("Online ranking is not active yet","Ranks will be calculated from server-verified wins. This build does not invent online scores or use coins to rank players.")}
 item{PanelInfo("Your device stats","Games played: $played\nWins: $wins\nLast game: $lastGame")}
 }else{
 item{Text("👤 Player profile",color=Color.White,fontSize=22.sp,fontWeight=FontWeight.Bold)}
 item{PanelInfo("Device profile","Your display name is stored on this device. Your Appwrite account is device-bound; a username reservation is stored in the cloud, but username alone cannot recover a lost device session.")}
 item{OutlinedTextField(value=nameInput,onValueChange={nameInput=it.take(24)},label={Text("Choose a username")},singleLine=true,modifier=Modifier.fillMaxWidth(),colors=OutlinedTextFieldDefaults.colors(focusedTextColor=Color.White,unfocusedTextColor=Color.White))}
 item{Button(onClick={scope.launch{try{val result=JSONObject(AppwriteSessionManager.callApi("/profile/register","POST",JSONObject().put("username",nameInput.trim()).toString()));if(result.optBoolean("ok")){username=result.getJSONObject("player").optString("username",nameInput.trim());cloudMessage="Username successfully reserved in Appwrite."}else cloudMessage=result.optString("message","Could not reserve username.")}catch(e:Exception){cloudMessage=e.message ?: "Username registration failed."}}},modifier=Modifier.fillMaxWidth(),enabled=nameInput.trim().length>=3 && status.contains("connected")){Text("Reserve username")}}
 item{Text(if(username.isBlank())"No username saved" else "Player: $username",color=mint,fontWeight=FontWeight.Bold)}
 item{Text(cloudMessage,color=Color(0xFFBDBAD4),fontSize=12.sp)}
 item{PanelInfo("Coins & rewards","Coins are not enabled in this build. Rewarded ads and server-side reward verification must be integrated before coins can be safely issued.")}
 }
 }
 }}
@Composable private fun Stat(label:String,value:String,modifier:Modifier){Card(modifier,colors=CardDefaults.cardColors(containerColor=panel),shape=RoundedCornerShape(16.dp)){Column(Modifier.padding(14.dp)){Text(label,color=Color.LightGray,fontSize=10.sp);Text(value,color=Color.White,fontSize=24.sp,fontWeight=FontWeight.Bold)}}}
@Composable private fun PanelInfo(title:String,body:String){Card(colors=CardDefaults.cardColors(containerColor=panel),shape=RoundedCornerShape(18.dp)){Column(Modifier.padding(18.dp)){Text(title,color=Color.White,fontWeight=FontWeight.Bold,fontSize=17.sp);Spacer(Modifier.height(8.dp));Text(body,color=Color(0xFFBDBAD4),fontSize=13.sp)}}}
@Composable private fun GamePage(id:String,back:()->Unit,win:()->Unit){var awarded by remember(id){mutableStateOf(false)};val safeWin={if(!awarded){awarded=true;win()}};Column(Modifier.fillMaxSize().background(bg).padding(18.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){Text("‹  ALL GAMES",color=mint,fontWeight=FontWeight.Bold,modifier=Modifier.clickable{back()}.padding(vertical=5.dp));when(id){"rope"->RopeGame(safeWin);"picture"->PictureGame(safeWin);"number"->NumberGame(safeWin);"memory"->MemoryGame(safeWin);"gk"->GeneralKnowledgeGame(safeWin);else->DailyGame(safeWin)}}}
@Composable private fun Heading(title:String,desc:String){Text(title,color=Color.White,fontSize=23.sp,fontWeight=FontWeight.ExtraBold);Text(desc,color=Color.LightGray,fontSize=13.sp)}
@Composable private fun Msg(s:String){Text(s,color=mint,fontWeight=FontWeight.Bold,textAlign=TextAlign.Center,modifier=Modifier.fillMaxWidth().padding(vertical=5.dp))}
@Composable private fun Choice(s:String,on:()->Unit){Button(onClick=on,modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=panel)){Text(s,color=Color.White)}}
@Composable private fun RopeGame(win:()->Unit) {
 var level by remember { mutableIntStateOf(1) }
 var arrows by remember(level) { mutableStateOf(PuzzleLogic.arrowDirections(level,System.currentTimeMillis())) }
 var removed by remember(level) { mutableIntStateOf(0) }
 var message by remember { mutableStateOf("Tap an arrow with a clear path to the edge.") }
 Heading("➡️ Arrow Escape • Level $level","Tap clear arrows to make them fly off the board.")
 Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Text("Arrows left: ${arrows.count{it.isNotEmpty()}}",color=mint);Text("Removed: $removed",color=Color.LightGray)}
 Column(Modifier.fillMaxWidth().background(panel,RoundedCornerShape(18.dp)).padding(9.dp),verticalArrangement=Arrangement.spacedBy(6.dp)){
  repeat(4){r->Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){repeat(4){c->val idx=r*4+c;val d=arrows[idx];val glyph=when(d){"UP"->"↰";"DOWN"->"↳";"LEFT"->"↲";"RIGHT"->"↱";else->"·"}
   Card(Modifier.weight(1f).aspectRatio(1f).clickable(enabled=d.isNotEmpty()){if(PuzzleLogic.arrowCanExit(idx,arrows)){arrows=arrows.toMutableList().also{it[idx]=""};removed++;if(arrows.all{it.isEmpty()}){win();level++;removed=0;arrows=PuzzleLogic.arrowDirections(level,System.nanoTime());message="🎉 Previous level complete! Level $level started."}else message="Arrow escaped! Find another clear path."}else message="Blocked! Choose an arrow with a clear path."},colors=CardDefaults.cardColors(containerColor=if(d.isEmpty())Color(0xFF17202B) else Color(0xFF34435D)),shape=RoundedCornerShape(12.dp)){Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center){Text(glyph,color=Color.White,fontSize=30.sp,fontWeight=FontWeight.Bold)}}
  }}}
 }
 Msg(message)
 Text("Rule: arrows cannot pass through another arrow.",color=Color.LightGray,fontSize=12.sp)
 Choice("Restart level"){arrows=PuzzleLogic.arrowDirections(level,System.nanoTime());removed=0;message="Board reset."}
}
@Composable private fun PictureGame(win:()->Unit){
 var level by remember{mutableIntStateOf(1)};val seed=remember{System.currentTimeMillis()};val q=remember(level){PuzzleLogic.pictureQuestion(level,seed)};var msg by remember{mutableStateOf("Choose the correct answer.")}
 Heading("🖼️ Picture Quiz • Level $level","Identify the picture to move to the next level.")
 Box(Modifier.fillMaxWidth().height(170.dp).background(panel,RoundedCornerShape(18.dp)),contentAlignment=Alignment.Center){Text(q.emoji,fontSize=90.sp)}
 Text(q.prompt,color=Color.White,fontSize=18.sp,fontWeight=FontWeight.Bold)
 q.options.forEach{Choice(it){if(it==q.answer){win();level++;msg="✅ Correct! Level $level started."}else msg="❌ Try again."}}
 Msg(msg)
}
@Composable private fun NumberGame(win:()->Unit){
 var level by remember{mutableIntStateOf(1)};val seed=remember{System.currentTimeMillis()};val q=remember(level){PuzzleLogic.numberQuestion(level,seed)};var msg by remember{mutableStateOf("Choose the correct answer.")}
 Heading("🔢 Number Challenge • Level $level","A fresh generated maths question every round.")
 Box(Modifier.fillMaxWidth().height(125.dp).background(panel,RoundedCornerShape(18.dp)),contentAlignment=Alignment.Center){Text(q.prompt,color=Color.White,fontSize=30.sp,fontWeight=FontWeight.Bold)}
 q.options.forEach{Choice(it.toString()){if(it==q.answer){level++;msg="✅ Level complete! Level $level is ready."}else msg="❌ Incorrect. Try again."}}
 Msg(msg)
}
@Composable private fun MemoryGame(win:()->Unit){
 var level by remember{mutableIntStateOf(1)};val symbols=listOf("🍋","🚀","🐼","⭐","🎈","🍀","🎸","🐬")
 var deck by remember(level){mutableStateOf((symbols.take(4)+symbols.take(4)).shuffled())};var open by remember{mutableStateOf(setOf<Int>())};var matched by remember{mutableStateOf(setOf<Int>())};var msg by remember{mutableStateOf("Flip two cards and find matching pairs.")}
 LaunchedEffect(open,level){if(open.size==2){val p=open.toList();if(deck[p[0]]!=deck[p[1]]){msg="No match. Remember their places.";delay(750);open=emptySet()}else{matched=matched+p;open=emptySet();if(matched.size==8){win();level++;matched=emptySet();msg="🎉 Level complete! Level $level started."}}}}
 Heading("🧠 Memory Test • Level $level","Match all four pairs. Every level reshuffles.")
 repeat(2){r->Row(horizontalArrangement=Arrangement.spacedBy(7.dp)){repeat(4){c->val idx=r*4+c;val show=idx in open||idx in matched;Card(Modifier.weight(1f).height(76.dp).clickable(enabled=!show&&open.size<2){open=open+idx},colors=CardDefaults.cardColors(containerColor=if(show)Color(0xFF343653) else violet),shape=RoundedCornerShape(12.dp)){Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center){Text(if(show)deck[idx] else "?",fontSize=26.sp)}}}}}
 Text("Pairs found: ${matched.size/2}/4",color=mint);Msg(msg)
 Choice("Restart level"){open=emptySet();matched=emptySet();deck=(symbols.take(4)+symbols.take(4)).shuffled();msg="Level reset."}
}
@Composable private fun DailyGame(win:()->Unit){
 var level by remember{mutableIntStateOf(1)};val seed=remember{System.currentTimeMillis()};val q=remember(level){PuzzleLogic.dailyQuestion(level,seed)};var msg by remember{mutableStateOf("Find the missing number.")}
 Heading("✨ Daily Brain • Level $level","A new number sequence each round.")
 Box(Modifier.fillMaxWidth().height(125.dp).background(panel,RoundedCornerShape(18.dp)),contentAlignment=Alignment.Center){Text(q.prompt,color=Color.White,fontSize=24.sp,fontWeight=FontWeight.Bold,textAlign=TextAlign.Center)}
 q.options.forEach{Choice(it.toString()){if(it==q.answer){level++;msg="✅ Level complete! Level $level started."}else msg="❌ Look at the gap between numbers."}}
 Msg(msg)
}
@Composable private fun GeneralKnowledgeGame(win:()->Unit){
 var level by remember{mutableIntStateOf(1)}
 val seed=remember{System.currentTimeMillis()}
 val q=remember(level){PuzzleLogic.generalQuestion(level,seed)}
 var selected by remember(level){mutableStateOf<String?>(null)}
 var msg by remember{mutableStateOf("Select one of the four answers.")}
 LaunchedEffect(selected){if(selected!=null){delay(1100);level++;selected=null;msg="Level $level started. Choose your answer."}}
 Heading("🌍 General Knowledge • Level $level","One question, four options, one correct answer.")
 Card(colors=CardDefaults.cardColors(containerColor=panel),shape=RoundedCornerShape(18.dp)){Column(Modifier.padding(18.dp)){Text("QUESTION $level",color=mint,fontSize=11.sp,fontWeight=FontWeight.Bold);Spacer(Modifier.height(8.dp));Text(q.prompt,color=Color.White,fontSize=20.sp,fontWeight=FontWeight.Bold)}}
 q.options.forEach{option->
  val chosen=selected==option
  Button(onClick={if(selected==null){selected=option;if(option==q.answer){win();msg="✅ Correct! "+q.explanation}else msg="❌ Incorrect. Correct answer: "+q.answer}},modifier=Modifier.fillMaxWidth(),enabled=selected==null,colors=ButtonDefaults.buttonColors(containerColor=if(chosen)Color(0xFF35634F) else panel)){Text((if(chosen)"✓  " else "○  ")+option,color=Color.White)}
 }
 Msg(msg)
}
