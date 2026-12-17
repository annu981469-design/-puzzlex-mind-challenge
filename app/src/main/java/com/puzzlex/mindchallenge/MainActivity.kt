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

internal var puzzleLanguage by mutableStateOf("hi")
internal fun tr(hi:String,en:String)=if(puzzleLanguage=="hi") hi else en
private fun cleanUsername(value:String)=value.filter{ch->ch.code in 48..57 || ch.code in 65..90 || ch.code in 97..122 || ch.code==95}.take(24)
private val hindiGameText = mapOf(
 "Which one is a fruit?" to "इनमें से फल कौन-सा है?",
 "Which is used for transport?" to "इनमें से यातायात के लिए किसका उपयोग होता है?",
 "Which animal has a trunk?" to "किस जानवर की सूँड़ होती है?",
 "Which is a flower?" to "इनमें से फूल कौन-सा है?",
 "Which one flies in the sky?" to "आसमान में कौन उड़ता है?",
 "Which is a juicy fruit?" to "रसदार फल कौन-सा है?",
 "Which bird cannot fly?" to "कौन-सा पक्षी उड़ नहीं सकता?",
 "Which vehicle helps put out fires?" to "आग बुझाने में कौन-सा वाहन मदद करता है?",
 "Which insect makes honey?" to "कौन-सा कीड़ा शहद बनाता है?",
 "What shines in the night sky?" to "रात के आकाश में क्या चमकता है?",
 "Apple" to "सेब", "Car" to "कार", "Clock" to "घड़ी", "Cloud" to "बादल", "Bicycle" to "साइकिल", "Cup" to "कप",
 "Tiger" to "बाघ", "Rabbit" to "खरगोश", "Elephant" to "हाथी", "Sunflower" to "सूरजमुखी", "Mountain" to "पहाड़", "Spoon" to "चम्मच",
 "Airplane" to "हवाई जहाज़", "Chair" to "कुर्सी", "Shoe" to "जूता", "Book" to "किताब", "Watermelon" to "तरबूज",
 "Eagle" to "चील", "Penguin" to "पेंगुइन", "Parrot" to "तोता", "Fire truck" to "दमकल", "Tractor" to "ट्रैक्टर",
 "Ant" to "चींटी", "Bee" to "मधुमक्खी", "Fly" to "मक्खी", "Moon" to "चाँद", "Stone" to "पत्थर", "Leaf" to "पत्ता",
 "Which planet is known as the Red Planet?" to "किस ग्रह को लाल ग्रह कहा जाता है?",
 "What is the capital of India?" to "भारत की राजधानी क्या है?",
 "How many days are there in a leap year?" to "लीप वर्ष में कितने दिन होते हैं?",
 "Which is the largest ocean on Earth?" to "पृथ्वी का सबसे बड़ा महासागर कौन-सा है?",
 "What is the national animal of India?" to "भारत का राष्ट्रीय पशु कौन-सा है?",
 "Which gas do plants absorb from the air?" to "पौधे हवा से कौन-सी गैस लेते हैं?",
 "How many sides does a hexagon have?" to "षट्भुज की कितनी भुजाएँ होती हैं?",
 "Which is the fastest land animal?" to "सबसे तेज़ दौड़ने वाला स्थलीय जानवर कौन-सा है?",
 "Who wrote the Indian national anthem?" to "भारत का राष्ट्रगान किसने लिखा?",
 "Which organ pumps blood around the body?" to "शरीर में रक्त पंप करने वाला अंग कौन-सा है?",
 "What is the currency of Japan?" to "जापान की मुद्रा क्या है?",
 "Which continent is the Sahara Desert in?" to "सहारा रेगिस्तान किस महाद्वीप में है?",
 "At what temperature does water freeze in Celsius?" to "सेल्सियस में पानी किस तापमान पर जमता है?",
 "Which is the closest star to Earth?" to "पृथ्वी के सबसे निकट तारा कौन-सा है?",
 "How many players are on the field for one football team?" to "फुटबॉल की एक टीम के कितने खिलाड़ी मैदान में होते हैं?",
 "Which metal is liquid at room temperature?" to "कमरे के तापमान पर कौन-सी धातु तरल होती है?",
 "Which language is primarily spoken in Brazil?" to "ब्राज़ील में मुख्य रूप से कौन-सी भाषा बोली जाती है?",
 "What is the largest mammal?" to "सबसे बड़ा स्तनधारी जीव कौन-सा है?",
 "Which instrument measures temperature?" to "तापमान मापने वाला यंत्र कौन-सा है?",
 "How many colours are traditionally named in a rainbow?" to "इंद्रधनुष में परंपरागत रूप से कितने रंग माने जाते हैं?",
 "Venus" to "शुक्र", "Mars" to "मंगल", "Jupiter" to "बृहस्पति", "Mercury" to "बुध",
 "Mumbai" to "मुंबई", "New Delhi" to "नई दिल्ली", "Kolkata" to "कोलकाता", "Chennai" to "चेन्नई",
 "364" to "364", "365" to "365", "366" to "366", "367" to "367",
 "Atlantic" to "अटलांटिक", "Indian" to "हिंद महासागर", "Arctic" to "आर्कटिक", "Pacific" to "प्रशांत",
 "Lion" to "शेर", "Leopard" to "तेंदुआ", "Oxygen" to "ऑक्सीजन", "Nitrogen" to "नाइट्रोजन", "Carbon dioxide" to "कार्बन डाइऑक्साइड", "Hydrogen" to "हाइड्रोजन",
 "5" to "5", "6" to "6", "7" to "7", "8" to "8", "Cheetah" to "चीता", "Horse" to "घोड़ा", "Deer" to "हिरण",
 "M. K. Gandhi" to "एम. के. गांधी", "Rabindranath Tagore" to "रवीन्द्रनाथ टैगोर", "Subhas Bose" to "सुभाष बोस", "Sarojini Naidu" to "सरोजिनी नायडू",
 "Lungs" to "फेफड़े", "Brain" to "मस्तिष्क", "Heart" to "हृदय", "Kidney" to "गुर्दा",
 "Yuan" to "युआन", "Yen" to "येन", "Won" to "वॉन", "Rupee" to "रुपया",
 "Asia" to "एशिया", "Africa" to "अफ्रीका", "Europe" to "यूरोप", "Australia" to "ऑस्ट्रेलिया",
 "0°" to "0°", "10°" to "10°", "32°" to "32°", "100°" to "100°",
 "Sirius" to "सीरियस", "The Sun" to "सूर्य", "Polaris" to "ध्रुव तारा", "Vega" to "वेगा",
 "9" to "9", "10" to "10", "11" to "11", "12" to "12",
 "Iron" to "लोहा", "Copper" to "तांबा", "Aluminium" to "एल्युमिनियम",
 "Spanish" to "स्पेनिश", "Portuguese" to "पुर्तगाली", "French" to "फ्रेंच", "English" to "अंग्रेज़ी",
 "Blue whale" to "नीली व्हेल", "Giraffe" to "जिराफ़", "Shark" to "शार्क",
 "Barometer" to "बैरोमीटर", "Thermometer" to "थर्मामीटर", "Compass" to "कम्पास", "Ruler" to "स्केल",
 "Mars looks reddish because of iron oxide on its surface." to "मंगल की सतह पर आयरन ऑक्साइड होने से यह लाल दिखाई देता है।"
)
internal fun gameText(value:String)=if(puzzleLanguage=="hi") hindiGameText[value] ?: value else value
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
 var username by remember{mutableStateOf(prefs.getString("username","") ?: "")};var language by remember{mutableStateOf(prefs.getString("language","hi") ?: "hi")}
 var nameInput by remember{mutableStateOf(username)}
 var lastGame by remember{mutableStateOf(prefs.getString("last_game","Not played yet") ?: "Not played yet")};var cloudMessage by remember{mutableStateOf("Checking cloud profile…")};val scope= rememberCoroutineScope()
 LaunchedEffect(language){puzzleLanguage=language;prefs.edit().putString("language",language).apply()};LaunchedEffect(wins,played,username,lastGame){prefs.edit().putInt("wins",wins).putInt("played",played).putString("username",username).putString("last_game",lastGame).apply()};fun launchGame(m:Mode){played++;lastGame=m.name;game=m.id;val key=when(m.id){"rope"->"arrow-puzzle";"picture"->"picture-quiz";"number"->"number-challenge";"memory"->"memory-test";"gk"->"general-knowledge";else->"daily-brain-challenge"};if(username.isNotBlank())scope.launch{try{AppwriteSessionManager.callApi("/game/start","POST",JSONObject().put("gameKey",key).toString())}catch(e:Exception){cloudMessage="Cloud game session unavailable; playing offline."}}};LaunchedEffect(status){if(status.contains("connected")){try{val profile=JSONObject(AppwriteSessionManager.callApi("/profile"));if(profile.optBoolean("registered")){val player=profile.getJSONObject("player");val cleanUsername=cleanUsername(player.optString("username"));username=cleanUsername;nameInput=cleanUsername;cloudMessage="Profile loaded."}else cloudMessage="Choose a username."}catch(e:Exception){cloudMessage="Profile unavailable."}}}
 Scaffold(containerColor=bg,bottomBar={NavigationBar(containerColor=panel){NavigationBarItem(tab==0,{game=null;tab=0},icon={Text("🎮")},label={Text(tr("गेम","Games"))});NavigationBarItem(tab==1,{game=null;tab=1},icon={Text("🏆")},label={Text(tr("रैंकिंग","Ranks"))});NavigationBarItem(tab==2,{game=null;tab=2},icon={Text("👤")},label={Text(tr("प्रोफ़ाइल","Profile"))})}}){pad->
 if(game!=null){GamePage(game!!,{game=null},{wins++})}
 else LazyColumn(Modifier.fillMaxSize().padding(pad).padding(horizontal=18.dp),verticalArrangement=Arrangement.spacedBy(14.dp),contentPadding=PaddingValues(top=22.dp,bottom=24.dp)){
 item{Text("PuzzleX",fontSize=32.sp,fontWeight=FontWeight.Black,color=Color.White);Text("PLAY. THINK. CONQUER.",color=violet,letterSpacing=2.sp);Spacer(Modifier.height(4.dp));Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){Stat(tr("खेले गए गेम","GAMES PLAYED"),played.toString(),Modifier.weight(1f));Stat(tr("जीत","WINS"),wins.toString(),Modifier.weight(1f))}}
 if(tab==0){
 item{Text(tr("अपनी चुनौती चुनें","Choose your challenge"),fontSize=22.sp,fontWeight=FontWeight.Bold,color=Color.White)}
 items(modes){m->Card(Modifier.fillMaxWidth().clickable{launchGame(m)},colors=CardDefaults.cardColors(containerColor=panel),shape=RoundedCornerShape(20.dp)){Column(Modifier.padding(14.dp)){Box(Modifier.fillMaxWidth().height(124.dp).background(when(m.id){"rope"->Color(0xFF243C5A);"picture"->Color(0xFF55375E);"number"->Color(0xFF31534F);"memory"->Color(0xFF4C3C66);"daily"->Color(0xFF59482D);else->Color(0xFF284D67)},RoundedCornerShape(14.dp)),contentAlignment=Alignment.Center){if(m.id=="rope") ArrowHomeArt() else Text(m.art,fontSize=50.sp)};Spacer(Modifier.height(10.dp));Row(verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text(if(puzzleLanguage=="hi") when(m.id){"rope"->"एरो एस्केप";"picture"->"चित्र प्रश्नोत्तरी";"number"->"संख्या चुनौती";"memory"->"याददाश्त टेस्ट";"daily"->"दैनिक दिमागी चुनौती";else->"सामान्य ज्ञान"} else m.name,color=Color.White,fontWeight=FontWeight.Bold,fontSize=18.sp);Text(if(puzzleLanguage=="hi") when(m.id){"rope"->"साफ़ रास्ते वाले तीरों को बोर्ड से बाहर निकालें।";"picture"->"तस्वीर पहचानें और अगले स्तर पर जाएँ।";"number"->"हर स्तर पर नए गणित के सवाल।";"memory"->"छिपे हुए जोड़े मिलाएँ।";"daily"->"हर दिन नई दिमागी पहेली।";else->"चार विकल्पों में सही जवाब चुनें।"} else m.desc,color=Color(0xFFBDBAD4),fontSize=12.sp)};Button(onClick={launchGame(m)}){Text(tr("खेलें","PLAY"))}};Text(tr("कैसे खेलें: ","How to play: ")+(if(puzzleLanguage=="hi") when(m.id){"rope"->"खुले रास्ते वाले तीर बाहर निकालें।";"picture"->"तस्वीर पहचानें।";"number"->"गणित के सवाल हल करें।";"memory"->"जोड़े मिलाएँ।";"daily"->"संख्या पैटर्न हल करें।";else->"सही जवाब चुनें।"} else m.desc),color=Color.Gray,fontSize=11.sp)}}}
 item{Text(tr("अपने पसंदीदा गेम खेलें और नए स्तर पार करें।","Play your favorite games and conquer new levels."),color=Color.Gray,fontSize=11.sp)}
 }else if(tab==1){
 item{Text(tr("🏆 साप्ताहिक रैंकिंग","🏆 Weekly leaderboard"),color=Color.White,fontSize=22.sp,fontWeight=FontWeight.Bold)}
 item{PanelInfo(tr("ऑनलाइन रैंकिंग जल्द आ रही है","Online ranking coming soon"),tr("रैंकिंग सुविधा जल्द उपलब्ध होगी।","The leaderboard feature will be available soon."))}
 item{PanelInfo(tr("आपके आँकड़े","Your stats"),tr("खेले गए गेम: $played\nजीत: $wins\nआखिरी गेम: $lastGame","Games played: $played\nWins: $wins\nLast game: $lastGame"))}
 }else{
 item{Text(tr("👤 खिलाड़ी प्रोफ़ाइल","👤 Player profile"),color=Color.White,fontSize=22.sp,fontWeight=FontWeight.Bold)}
 item{Text("भाषा / Language",color=Color.White,fontWeight=FontWeight.Bold)}
 item{Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){Button(onClick={language="hi"},colors=ButtonDefaults.buttonColors(containerColor=if(language=="hi")violet else panel)){Text("हिंदी")};Button(onClick={language="en"},colors=ButtonDefaults.buttonColors(containerColor=if(language=="en")violet else panel)){Text("English")}}}
 
 item{PuzzleAccountPages()}

 }
 }
 }}
@Composable private fun ArrowHomeArt(){
 Canvas(Modifier.fillMaxSize().padding(18.dp)){
  val w=size.width; val h=size.height
  val paths=listOf(
   listOf(Offset(w*.12f,h*.78f),Offset(w*.12f,h*.48f),Offset(w*.42f,h*.48f),Offset(w*.42f,h*.18f)),
   listOf(Offset(w*.30f,h*.86f),Offset(w*.58f,h*.86f),Offset(w*.58f,h*.56f),Offset(w*.84f,h*.56f)),
   listOf(Offset(w*.70f,h*.16f),Offset(w*.70f,h*.38f),Offset(w*.90f,h*.38f))
  )
  val colors=listOf(Color(0xFFFF7043),Color(0xFF4FC3F7),Color(0xFF69D6A3))
  paths.forEachIndexed{index,points->
   val path=Path().apply{moveTo(points.first().x,points.first().y);points.drop(1).forEach{lineTo(it.x,it.y)}}
   val color=colors[index]
   drawPath(path,color,style=Stroke(width=9f,cap=StrokeCap.Round))
   val tip=points.last(); val prev=points[points.lastIndex-1]
   val dx=tip.x-prev.x;val dy=tip.y-prev.y;val len=kotlin.math.sqrt(dx*dx+dy*dy).coerceAtLeast(1f)
   val ux=dx/len;val uy=dy/len;val wing=Offset(-uy*10f,ux*10f)
   drawLine(color,tip,Offset(tip.x-ux*22f+wing.x,tip.y-uy*22f+wing.y),7f,StrokeCap.Round)
   drawLine(color,tip,Offset(tip.x-ux*22f-wing.x,tip.y-uy*22f-wing.y),7f,StrokeCap.Round)
  }
 }
}
@Composable private fun Stat(label:String,value:String,modifier:Modifier){Card(modifier,colors=CardDefaults.cardColors(containerColor=panel),shape=RoundedCornerShape(16.dp)){Column(Modifier.padding(14.dp)){Text(label,color=Color.LightGray,fontSize=10.sp);Text(value,color=Color.White,fontSize=24.sp,fontWeight=FontWeight.Bold)}}}
@Composable private fun PanelInfo(title:String,body:String){Card(colors=CardDefaults.cardColors(containerColor=panel),shape=RoundedCornerShape(18.dp)){Column(Modifier.padding(18.dp)){Text(title,color=Color.White,fontWeight=FontWeight.Bold,fontSize=17.sp);Spacer(Modifier.height(8.dp));Text(body,color=Color(0xFFBDBAD4),fontSize=13.sp)}}}
@Composable private fun GamePage(id:String,back:()->Unit,win:()->Unit){var awarded by remember(id){mutableStateOf(false)};val safeWin={if(!awarded){awarded=true;win()}};Column(Modifier.fillMaxSize().background(bg).padding(18.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){Text(tr("‹  सभी गेम","‹  ALL GAMES"),color=mint,fontWeight=FontWeight.Bold,modifier=Modifier.clickable{back()}.padding(vertical=5.dp));when(id){"rope"->RopeGame(safeWin);"picture"->PictureGame(safeWin);"number"->NumberGame(safeWin);"memory"->MemoryGame(safeWin);"gk"->GeneralKnowledgeGame(safeWin);else->DailyGame(safeWin)}}}
@Composable private fun Heading(title:String,desc:String){Text(title,color=Color.White,fontSize=23.sp,fontWeight=FontWeight.ExtraBold);Text(desc,color=Color.LightGray,fontSize=13.sp)}
@Composable private fun Msg(s:String){Text(s,color=mint,fontWeight=FontWeight.Bold,textAlign=TextAlign.Center,modifier=Modifier.fillMaxWidth().padding(vertical=5.dp))}
@Composable private fun Choice(s:String,on:()->Unit){Button(onClick=on,modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=panel)){Text(s,color=Color.White)}}
@Composable private fun RopeGame(win:()->Unit) { ArrowPuzzleGame(win) }
@Composable private fun PictureGame(win:()->Unit){
 var level by remember{mutableIntStateOf(1)};val seed=remember{System.currentTimeMillis()};val q=remember(level){PuzzleLogic.pictureQuestion(level,seed)};var msg by remember{mutableStateOf(tr("सही जवाब चुनें।","Choose the correct answer."))}
 Heading(tr("🖼️ चित्र प्रश्नोत्तरी • स्तर $level","🖼️ Picture Quiz • Level $level"),tr("तस्वीर पहचानकर अगले स्तर पर जाएँ।","Identify the picture to move to the next level."))
 Box(Modifier.fillMaxWidth().height(170.dp).background(panel,RoundedCornerShape(18.dp)),contentAlignment=Alignment.Center){Text(q.emoji,fontSize=90.sp)}
 Text(gameText(q.prompt),color=Color.White,fontSize=18.sp,fontWeight=FontWeight.Bold)
 q.options.forEach{option->Choice(gameText(option)){if(option==q.answer){win();level++;msg=tr("✅ सही जवाब! स्तर $level शुरू हुआ।","✅ Correct! Level $level started.")}else msg=tr("❌ फिर कोशिश करें।","❌ Try again.")}}
 Msg(msg)
}
@Composable private fun NumberGame(win:()->Unit){
 var level by remember{mutableIntStateOf(1)};val seed=remember{System.currentTimeMillis()};val q=remember(level){PuzzleLogic.numberQuestion(level,seed)};var msg by remember{mutableStateOf("Choose the correct answer.")}
 Heading(tr("🔢 संख्या चुनौती • स्तर $level","🔢 Number Challenge • Level $level"),tr("हर राउंड में नया गणित का सवाल।","A fresh generated maths question every round."))
 Box(Modifier.fillMaxWidth().height(125.dp).background(panel,RoundedCornerShape(18.dp)),contentAlignment=Alignment.Center){Text(q.prompt,color=Color.White,fontSize=30.sp,fontWeight=FontWeight.Bold)}
 q.options.forEach{Choice(it.toString()){if(it==q.answer){level++;msg=tr("✅ स्तर पूरा! स्तर $level तैयार है।","✅ Level complete! Level $level is ready.")}else msg=tr("❌ गलत जवाब। फिर कोशिश करें।","❌ Incorrect. Try again.")}}
 Msg(msg)
}
@Composable private fun MemoryGame(win:()->Unit){
 var level by remember{mutableIntStateOf(1)};val symbols=listOf("🍋","🚀","🐼","⭐","🎈","🍀","🎸","🐬")
 var deck by remember(level){mutableStateOf((symbols.take(4)+symbols.take(4)).shuffled())};var open by remember{mutableStateOf(setOf<Int>())};var matched by remember{mutableStateOf(setOf<Int>())};var msg by remember{mutableStateOf(tr("दो कार्ड पलटें और एक जैसे जोड़े खोजें।","Flip two cards and find matching pairs."))}
 LaunchedEffect(open,level){if(open.size==2){val p=open.toList();if(deck[p[0]]!=deck[p[1]]){msg=tr("जोड़ा नहीं मिला। उनकी जगह याद रखें।","No match. Remember their places.");delay(750);open=emptySet()}else{matched=matched+p;open=emptySet();if(matched.size==8){win();level++;matched=emptySet();msg=tr("🎉 स्तर पूरा! स्तर $level शुरू हुआ।","🎉 Level complete! Level $level started.")}}}}
 Heading(tr("🧠 याददाश्त टेस्ट • स्तर $level","🧠 Memory Test • Level $level"),tr("चारों जोड़े मिलाएँ। हर स्तर पर कार्ड बदलेंगे।","Match all four pairs. Every level reshuffles."))
 repeat(2){r->Row(horizontalArrangement=Arrangement.spacedBy(7.dp)){repeat(4){c->val idx=r*4+c;val show=idx in open||idx in matched;Card(Modifier.weight(1f).height(76.dp).clickable(enabled=!show&&open.size<2){open=open+idx},colors=CardDefaults.cardColors(containerColor=if(show)Color(0xFF343653) else violet),shape=RoundedCornerShape(12.dp)){Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center){Text(if(show)deck[idx] else "?",fontSize=26.sp)}}}}}
 Text(tr("मिले हुए जोड़े: ${matched.size/2}/4","Pairs found: ${matched.size/2}/4"),color=mint);Msg(msg)
 Choice(tr("स्तर फिर शुरू करें","Restart level")){open=emptySet();matched=emptySet();deck=(symbols.take(4)+symbols.take(4)).shuffled();msg=tr("स्तर फिर शुरू हुआ।","Level reset.")}
}
@Composable private fun DailyGame(win:()->Unit){
 var level by remember{mutableIntStateOf(1)};val seed=remember{System.currentTimeMillis()};val q=remember(level){PuzzleLogic.dailyQuestion(level,seed)};var msg by remember{mutableStateOf(tr("खाली जगह की संख्या खोजें।","Find the missing number."))}
 Heading(tr("✨ दैनिक दिमागी चुनौती • स्तर $level","✨ Daily Brain • Level $level"),tr("हर राउंड में नई संख्या श्रृंखला।","A new number sequence each round."))
 Box(Modifier.fillMaxWidth().height(125.dp).background(panel,RoundedCornerShape(18.dp)),contentAlignment=Alignment.Center){Text(q.prompt,color=Color.White,fontSize=24.sp,fontWeight=FontWeight.Bold,textAlign=TextAlign.Center)}
 q.options.forEach{Choice(it.toString()){if(it==q.answer){level++;msg=tr("✅ स्तर पूरा! स्तर $level शुरू हुआ।","✅ Level complete! Level $level started.")}else msg=tr("❌ संख्याओं के बीच का अंतर देखें।","❌ Look at the gap between numbers.")}}
 Msg(msg)
}
@Composable private fun GeneralKnowledgeGame(win:()->Unit){
 var level by remember{mutableIntStateOf(1)}
 val seed=remember{System.currentTimeMillis()}
 val q=remember(level){PuzzleLogic.generalQuestion(level,seed)}
 var selected by remember(level){mutableStateOf<String?>(null)}
 var msg by remember{mutableStateOf(tr("चार विकल्पों में से एक चुनें।","Select one of the four answers."))}
 LaunchedEffect(selected){if(selected!=null){delay(1100);level++;selected=null;msg=tr("स्तर $level शुरू हुआ। जवाब चुनें।","Level $level started. Choose your answer.")}}
 Heading(tr("🌍 सामान्य ज्ञान • स्तर $level","🌍 General Knowledge • Level $level"),tr("एक सवाल, चार विकल्प और एक सही जवाब।","One question, four options, one correct answer."))
 Card(colors=CardDefaults.cardColors(containerColor=panel),shape=RoundedCornerShape(18.dp)){Column(Modifier.padding(18.dp)){Text(tr("सवाल $level","QUESTION $level"),color=mint,fontSize=11.sp,fontWeight=FontWeight.Bold);Spacer(Modifier.height(8.dp));Text(gameText(q.prompt),color=Color.White,fontSize=20.sp,fontWeight=FontWeight.Bold)}}
 q.options.forEach{option->
  val chosen=selected==option
  Button(onClick={if(selected==null){selected=option;if(option==q.answer){win();msg=tr("✅ सही जवाब! ","✅ Correct! ")+gameText(q.explanation)}else msg=tr("❌ गलत जवाब। सही उत्तर: ","❌ Incorrect. Correct answer: ")+gameText(q.answer)}},modifier=Modifier.fillMaxWidth(),enabled=selected==null,colors=ButtonDefaults.buttonColors(containerColor=if(chosen)Color(0xFF35634F) else panel)){Text((if(chosen)"✓  " else "○  ")+gameText(option),color=Color.White)}
 }
 Msg(msg)
}


@Composable
private fun PuzzleAccountPages() {
    var register by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var notice by remember { mutableStateOf("") }
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = panel), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(if (register) "Registration" else "Login", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(if (register) "Create your PuzzleX account" else "Welcome back to PuzzleX", color = mint)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { register = false; password = ""; confirm = ""; notice = "" }) { Text("Login") }
                Button(onClick = { register = true; password = ""; confirm = ""; notice = "" }) { Text("Register") }
            }
            OutlinedTextField(value = email, onValueChange = { email = it; notice = "" }, label = { Text("Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = password, onValueChange = { password = it; notice = "" }, label = { Text("Password") }, singleLine = true, visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
            if (register) {
                OutlinedTextField(value = confirm, onValueChange = { confirm = it; notice = "" }, label = { Text("Confirm password") }, singleLine = true, visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
            }
            Button(onClick = {
                notice = when {
                    !email.contains("@") -> "Enter a valid email."
                    password.isBlank() -> "Enter a password."
                    register && password != confirm -> "Passwords do not match."
                    else -> "Account service is not connected to this screen yet."
                }
            }, modifier = Modifier.fillMaxWidth()) { Text(if (register) "Create account" else "Login") }
            if (notice.isNotEmpty()) Text(notice, color = Color.White)
        }
    }
}
