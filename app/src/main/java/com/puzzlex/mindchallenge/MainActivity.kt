package com.puzzlex.mindchallenge

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val bg=Color(0xFF10111A); private val panel=Color(0xFF202236); private val violet=Color(0xFF9382FF); private val mint=Color(0xFF55D6BE)
private data class Mode(val id:String,val name:String,val art:String,val desc:String)
private val modes=listOf(Mode("rope","Rope & Arrow Puzzle","🪢 ➡️","Untangle the rope by following directional clues."),Mode("picture","Picture Quiz","🖼️ 🔍","Identify the object shown in each picture."),Mode("number","Number Challenge","🔢 ➕","Solve five quick maths rounds."),Mode("memory","Memory Test","🧠 🃏","Flip cards and match all four pairs."),Mode("daily","Daily Brain Challenge","✨ 🧩","Complete number patterns and sequences."))
class MainActivity:ComponentActivity(){override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);AppwriteSessionManager.initialize(applicationContext);setContent{MaterialTheme(colorScheme=darkColorScheme(primary=violet,secondary=mint,background=bg,surface=panel)){var status by remember{mutableStateOf("Connecting to Appwrite…")};LaunchedEffect(Unit){status=try{AppwriteSessionManager.restoreOrCreateDeviceSession();"Appwrite connected"}catch(e:Exception){"Offline play • Appwrite unavailable"}}; Home(status)}}}}
@Composable private fun Home(status:String){
 var game by remember{mutableStateOf<String?>(null)};var wins by remember{mutableIntStateOf(0)}
 Scaffold(containerColor=bg,bottomBar={NavigationBar(containerColor=panel){NavigationBarItem(game==null,{game=null},icon={Text("🎮")},label={Text("Games")});NavigationBarItem(false,{},icon={Text("🏆")},label={Text("Ranks")});NavigationBarItem(false,{},icon={Text("👤")},label={Text("Profile")})}}){pad->
 if(game==null) LazyColumn(Modifier.fillMaxSize().padding(pad).padding(18.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){
 item{Text("PuzzleX",fontSize=32.sp,fontWeight=FontWeight.Black,color=Color.White);Text("PLAY. THINK. CONQUER.",color=violet,letterSpacing=2.sp);Text(status,color=mint,fontSize=12.sp);Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){Stat("WINS",wins.toString());Stat("GAMES","5")};Text("Choose your challenge",fontSize=22.sp,fontWeight=FontWeight.Bold,color=Color.White)}
 items(modes.size){i->val m=modes[i];Card(Modifier.fillMaxWidth().clickable{game=m.id},colors=CardDefaults.cardColors(containerColor=panel),shape=RoundedCornerShape(18.dp)){Column(Modifier.padding(14.dp)){Box(Modifier.fillMaxWidth().height(100.dp).background(Color(0xFF30334D),RoundedCornerShape(14.dp)),contentAlignment=Alignment.Center){Text(m.art,fontSize=44.sp)};Spacer(Modifier.height(10.dp));Text(m.name,color=Color.White,fontWeight=FontWeight.Bold,fontSize=18.sp);Text(m.desc,color=Color.LightGray,fontSize=13.sp);Button(onClick={game=m.id},modifier=Modifier.fillMaxWidth()){Text("PLAY NOW")}}}}
 item{Text("Visual game previews and playable offline levels are included. Online profiles, verified coins and rankings need server functions.",color=Color.Gray,fontSize=11.sp)}
 } else GamePage(game!!,{game=null},{wins++})
 }}
@Composable private fun Stat(label:String,value:String){Card(Modifier.width(130.dp),colors=CardDefaults.cardColors(containerColor=panel)){Column(Modifier.padding(12.dp)){Text(label,color=Color.LightGray,fontSize=11.sp);Text(value,color=Color.White,fontSize=24.sp,fontWeight=FontWeight.Bold)}}}
@Composable private fun GamePage(id:String,back:()->Unit,win:()->Unit){
 Column(Modifier.fillMaxSize().background(bg).padding(18.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
 Text("‹  ALL GAMES",color=mint,fontWeight=FontWeight.Bold,modifier=Modifier.clickable{back()})
 when(id){
 "rope"->RopeGame(win)
 "picture"->PictureGame(win)
 "number"->NumberGame(win)
 "memory"->MemoryGame(win)
 else->DailyGame(win)
 }
 }}
@Composable private fun Heading(title:String,desc:String){Text(title,color=Color.White,fontSize=23.sp,fontWeight=FontWeight.ExtraBold);Text(desc,color=Color.LightGray,fontSize=13.sp)}
@Composable private fun Msg(s:String){Text(s,color=mint,fontWeight=FontWeight.Bold,textAlign=TextAlign.Center,modifier=Modifier.fillMaxWidth())}
@Composable private fun Choice(s:String,on:()->Unit){Button(onClick=on,modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=panel)){Text(s,color=Color.White)}}
@Composable private fun RopeGame(win:()->Unit){var n by remember{mutableIntStateOf(0)};var msg by remember{mutableStateOf("Follow the arrow to release each rope knot.")};val dirs=listOf("⬆️","➡️","⬇️","⬅️","➡️");val ans=listOf("UP","RIGHT","DOWN","LEFT","RIGHT");Heading("🪢 Rope Escape • ${n+1}/5","Untangle the rope route. Read the arrow and choose its direction.");Box(Modifier.fillMaxWidth().height(150.dp).background(panel,RoundedCornerShape(18.dp)),contentAlignment=Alignment.Center){Text("🪢 〰️ 🪢\n   ${dirs[n]}\n🪢 〰️ 🪢",fontSize=34.sp,textAlign=TextAlign.Center)};listOf("UP","RIGHT","DOWN","LEFT").forEach{Choice(it){if(it==ans[n]){if(n==4){msg="🎉 Rope freed!";win()}else{n++;msg="Knot released. Keep going."}}else msg="Wrong direction. Follow the arrow."}};Msg(msg);Choice("Restart"){n=0;msg="Follow the arrow to release each rope knot."}}
@Composable private fun PictureGame(win:()->Unit){val pics=listOf("🍎" to ("Which one is a fruit?" to listOf("Apple","Car","Clock")),"🚲" to ("Which is used for transport?" to listOf("Cloud","Bicycle","Cup")),"🐘" to ("Which animal has a trunk?" to listOf("Tiger","Rabbit","Elephant")));var n by remember{mutableIntStateOf(0)};var msg by remember{mutableStateOf("Study the picture and choose its name.")};val p=pics[n];Heading("🖼️ Picture Quiz • ${n+1}/3","Picture identification round");Box(Modifier.fillMaxWidth().height(160.dp).background(panel,RoundedCornerShape(18.dp)),contentAlignment=Alignment.Center){Text(p.first,fontSize=86.sp)};Text(p.second.first,color=Color.White,fontSize=18.sp);p.second.second.forEach{Choice(it){val correct=listOf("Apple","Bicycle","Elephant")[n];if(it==correct){if(n==2){msg="Quiz complete!";win()}else{n++;msg="Correct! Next picture."}}else msg="Try again. Look at the image."}};Msg(msg);Choice("Restart quiz"){n=0;msg="Study the picture and choose its name."}}
@Composable private fun NumberGame(win:()->Unit){val qs=listOf(7 to 5,9 to 6,8 to 4,13 to 7,6 to 6);var n by remember{mutableIntStateOf(0)};var msg by remember{mutableStateOf("Choose the correct sum.")};val q=qs[n];Heading("🔢 Number Challenge • ${n+1}/5","Solve each addition question.");Box(Modifier.fillMaxWidth().height(120.dp).background(panel,RoundedCornerShape(18.dp)),contentAlignment=Alignment.Center){Text("${q.first} + ${q.second} = ?",color=Color.White,fontSize=36.sp,fontWeight=FontWeight.Bold)};listOf(q.first+q.second,q.first+q.second+2,q.first+q.second-1).distinct().forEach{Choice(it.toString()){if(it==q.first+q.second){if(n==4){msg="All sums solved!";win()}else{n++;msg="Correct. Next round."}}else msg="Not correct. Calculate again."}};Msg(msg);Choice("Restart"){n=0;msg="Choose the correct sum."}}
@Composable private fun MemoryGame(win:()->Unit){val symbols=listOf("🍋","🚀","🐼","⭐","🍋","🚀","🐼","⭐");var deck by remember{mutableStateOf(symbols.shuffled())};var open by remember{mutableStateOf(setOf<Int>())};var matched by remember{mutableStateOf(setOf<Int>())};var msg by remember{mutableStateOf("Flip two cards and find matching pairs.")};Heading("🧠 Memory Test","Find all four matching pairs. Remember card positions.");repeat(2){r->Row(horizontalArrangement=Arrangement.spacedBy(7.dp)){repeat(4){c->val i=r*4+c;val visible=i in open||i in matched;Card(Modifier.weight(1f).height(74.dp).clickable(enabled=!visible){if(open.size<2){val next=open+i;if(next.size==2){val pair=next.toList();if(deck[pair[0]]==deck[pair[1]]){matched+=pair;if(matched.size==8){msg="All pairs found!";win()}}else msg="No match. Remember their places.";open=emptySet()}else open=next}},colors=CardDefaults.cardColors(containerColor=if(visible)Color(0xFF343653) else violet)){Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center){Text(if(visible)deck[i] else "?",fontSize=26.sp)}}}}};Text("Pairs: ${matched.size/2}/4",color=mint);Msg(msg);Choice("Shuffle cards"){deck=symbols.shuffled();open=emptySet();matched=emptySet();msg="Flip two cards and find matching pairs."}}
@Composable private fun DailyGame(win:()->Unit){val qs=listOf(Triple("2 • 4 • 6 • ?",8,listOf(7,8,10)),Triple("3 • 6 • 9 • ?",12,listOf(10,12,15)),Triple("5 • 10 • 15 • ?",20,listOf(18,20,25)));var n by remember{mutableIntStateOf(0)};var msg by remember{mutableStateOf("Find the missing number in the sequence.")};val q=qs[n];Heading("✨ Daily Brain Challenge • ${n+1}/3","Discover the pattern and choose the missing number.");Box(Modifier.fillMaxWidth().height(120.dp).background(panel,RoundedCornerShape(18.dp)),contentAlignment=Alignment.Center){Text(q.first,color=Color.White,fontSize=25.sp,fontWeight=FontWeight.Bold)};q.third.forEach{Choice(it.toString()){if(it==q.second){if(n==2){msg="Daily challenge complete!";win()}else{n++;msg="Pattern solved. Next one!"}}else msg="Try again. Find the pattern."}};Msg(msg);Choice("Restart daily challenge"){n=0;msg="Find the missing number in the sequence."}}
