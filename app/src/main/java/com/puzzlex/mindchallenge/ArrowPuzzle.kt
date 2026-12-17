package com.puzzlex.mindchallenge

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.hypot
import kotlin.random.Random

private data class ArrowCell(val x:Int,val y:Int)
private data class ArrowPiece(val id:Int,val cells:List<ArrowCell>,val dx:Int,val dy:Int)
private object ArrowPuzzleLogic {
    const val size=14
    fun generate(level:Int):List<ArrowPiece> {
        val random=Random(level*7919+0x51A7)
        val occupied=mutableSetOf<ArrowCell>()
        val pieces=mutableListOf<ArrowPiece>()
        val target=30+(level-1)*2+((level-1)/2)
        var attempts=0
        while(pieces.size<target && attempts<target*180){
            attempts++
            val dxdy=listOf(ArrowCell(1,0),ArrowCell(-1,0),ArrowCell(0,1),ArrowCell(0,-1)).random(random)
            val head=ArrowCell(random.nextInt(size),random.nextInt(size))
            var ray=ArrowCell(head.x+dxdy.x,head.y+dxdy.y)
            var rayClear=true
            while(ray.x in 0 until size && ray.y in 0 until size){
                if(ray in occupied){rayClear=false;break}
                ray=ArrowCell(ray.x+dxdy.x,ray.y+dxdy.y)
            }
            if(!rayClear) continue
            val length=random.nextInt(3,if(level<4)5 else 6)
            val cells=mutableListOf(head)
            var cursor=ArrowCell(head.x-dxdy.x,head.y-dxdy.y)
            if(cursor.x !in 0 until size || cursor.y !in 0 until size || cursor in occupied) continue
            cells.add(0,cursor)
            var valid=true
            while(cells.size<length){
                val last=cells.first()
                val options=listOf(ArrowCell(1,0),ArrowCell(-1,0),ArrowCell(0,1),ArrowCell(0,-1)).shuffled(random)
                val next=options.asSequence().map{ArrowCell(last.x+it.x,last.y+it.y)}
                    .firstOrNull{it.x in 0 until size && it.y in 0 until size && it !in occupied && it !in cells}
                if(next==null){valid=false;break}
                cells.add(0,next)
            }
            if(!valid) continue
            val piece=ArrowPiece(pieces.size,cells,dxdy.x,dxdy.y)
            pieces.add(piece);occupied.addAll(cells)
        }
        return pieces
    }
    fun canExit(piece:ArrowPiece,all:List<ArrowPiece>):Boolean {
        val occupied=all.asSequence().filter{it.id!=piece.id}.flatMap{it.cells.asSequence()}.toHashSet()
        val head=piece.cells.last()
        var p=ArrowCell(head.x+piece.dx,head.y+piece.dy)
        while(p.x in 0 until size && p.y in 0 until size){
            if(p in occupied)return false
            p=ArrowCell(p.x+piece.dx,p.y+piece.dy)
        }
        return true
    }
    fun hit(piece:ArrowPiece,point:Offset,w:Float,h:Float):Float {
        val cell=w/size
        val pts=piece.cells.map{Offset((it.x+.5f)*cell,(it.y+.5f)*cell)}
        var best=Float.MAX_VALUE
        for(i in 0 until pts.lastIndex){
            val a=pts[i];val b=pts[i+1];val vx=b.x-a.x;val vy=b.y-a.y
            val t=(((point.x-a.x)*vx+(point.y-a.y)*vy)/(vx*vx+vy*vy)).coerceIn(0f,1f)
            val ddx=(point.x-(a.x+t*vx)).toDouble(); val ddy=(point.y-(a.y+t*vy)).toDouble(); val d=kotlin.math.sqrt(ddx*ddx+ddy*ddy).toFloat()
            if(d<best)best=d
        }
        return best
    }
}
private fun strengthSmoothstep(value:Float):Float {
    val t=value.coerceIn(0f,1f)
    return t*t*(3f-2f*t)
}
@Composable
internal fun ArrowPuzzleGame(win:()->Unit) {
    val context=LocalContext.current
    val exitSound= remember { ToneGenerator(AudioManager.STREAM_MUSIC,75) }
    DisposableEffect(exitSound) { onDispose { exitSound.release() } }
    var level by remember{mutableIntStateOf(1)}
    var arrows by remember(level){mutableStateOf(ArrowPuzzleLogic.generate(level))}
    var lives by remember(level){mutableIntStateOf(3)}
    var escaped by remember(level){mutableIntStateOf(0)}
    var hintId by remember{mutableIntStateOf(-1)}
    var message by remember{mutableStateOf(tr("पहले खुले रास्ते वाला तीर चुनें।","Tap an arrow with a clear exit first."))}
    var hintPulse by remember{mutableFloatStateOf(1f)}
    LaunchedEffect(hintId){
        if(hintId>=0){ while(true){ for(i in 0..40){hintPulse=(kotlin.math.sin(i*Math.PI/20).toFloat()+1f)/2f;delay(25)} } }
    }
    var movingId by remember{mutableIntStateOf(-1)}
    var moveProgress by remember{mutableFloatStateOf(0f)}
    LaunchedEffect(movingId){
        if(movingId>=0){
            moveProgress=0f
            // Straighten the bent arrow, then move it beyond the board edge.
            for(step in 1..32){ moveProgress=step/32f; delay(16) }
            exitSound.startTone(ToneGenerator.TONE_PROP_ACK,180)
            arrows=arrows.filterNot{it.id==movingId}
            escaped++
            movingId=-1
            moveProgress=0f
            hintId=-1
            if(arrows.isEmpty()){
                win()
                level++
                message=tr("शानदार! अगला लेवल शुरू हो गया।","Great! The next level has started." )
            }else message=tr("तीर बाहर निकल गया। अगला रास्ता खोजें।","Arrow cleared. Find the next path.")
        }
    }
    Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(10.dp)){
        Text(tr("➤ एरो एस्केप • स्तर $level","➤ Arrow Escape • Level $level"),color=Color.White,fontSize=23.sp,fontWeight=androidx.compose.ui.text.font.FontWeight.ExtraBold)
        Text(tr("कम से कम 30 तीर • हर अगले स्तर में 2–3 तीर और","At least 30 arrows • +2–3 arrows each level"),color=Color.LightGray,fontSize=13.sp)
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){
            Column { Text("❤️  ".repeat(lives.coerceAtLeast(0)).ifEmpty{tr("लाइफ खत्म","No lives")},color=Color(0xFFFF7185));Text(tr("लाइफ","Lives"),color=Color.LightGray,fontSize=10.sp) }
            Column(horizontalAlignment=Alignment.End){Text(tr("${escaped}/${escaped+arrows.size} बाहर","${escaped}/${escaped+arrows.size} cleared"),color=Color(0xFF286B60),fontWeight=androidx.compose.ui.text.font.FontWeight.Bold);Text(tr("प्रगति","Progress"),color=Color.Gray,fontSize=10.sp)}
        }
        LinearProgressIndicator(progress={if(escaped+arrows.size==0)1f else escaped.toFloat()/(escaped+arrows.size)},modifier=Modifier.fillMaxWidth(),color=Color(0xFF258C78),trackColor=Color(0xFFE1E8E4))
        Canvas(Modifier.fillMaxWidth().aspectRatio(1f).padding(8.dp).background(Color(0xFFF4F1E8),RoundedCornerShape(18.dp)).pointerInput(arrows,movingId){
            detectTapGestures { tap ->
                if(movingId<0 && lives>0){
                    val cell=size.width.toFloat()/ArrowPuzzleLogic.size
                    val chosen=arrows.map{it to ArrowPuzzleLogic.hit(it,tap,size.width.toFloat(),size.height.toFloat())}
                        .filter{it.second<cell*.43f}.minByOrNull{it.second}?.first
                    if(chosen!=null){
                        if(ArrowPuzzleLogic.canExit(chosen,arrows)){
                            movingId=chosen.id;message=tr("खुला रास्ता! तीर बाहर जा रहा है…","Clear path! Arrow is exiting…")
                        }else{
                            lives--
                            hintId=-1
                            message=if(lives<=0)tr("तीन लाइफ खत्म। स्तर फिर शुरू करें।","No lives left. Restart the level.") else tr("रास्ता बंद है! एक लाइफ कम हुई।","Path blocked! You lost one life.")
                        }
                    }
                }
            }
        }
        ){
            val cell=size.width/ArrowPuzzleLogic.size
            for(i in 0..ArrowPuzzleLogic.size){
                val p=i*cell
                drawLine(Color(0x1D718078),Offset(p,0f),Offset(p,size.height),1f)
                drawLine(Color(0x1D718078),Offset(0f,p),Offset(size.width,p),1f)
            }
            val arrowColors=listOf(
                Color(0xFFE4572E), Color(0xFF2878B5), Color(0xFF2A9D68),
                Color(0xFF8B5CC7), Color(0xFFE09B24), Color(0xFFD94F91),
                Color(0xFF168C91), Color(0xFF6677C8), Color(0xFF9A6A3A),
                Color(0xFF78952E), Color(0xFFC44D4D), Color(0xFF397D78)
            )
            arrows.forEach{piece->
                val travelCells=when {
                    piece.dx>0 -> ArrowPuzzleLogic.size-piece.cells.minOf{it.x}+1
                    piece.dx<0 -> piece.cells.maxOf{it.x}+2
                    piece.dy>0 -> ArrowPuzzleLogic.size-piece.cells.minOf{it.y}+1
                    else -> piece.cells.maxOf{it.y}+2
                }
                // First unbend the complete polyline into a straight arrow, then
                // send that straight arrow out through the arrowhead direction.
                val isMoving=piece.id==movingId
                val straightenRaw=if(isMoving)((moveProgress/0.42f).coerceIn(0f,1f)) else 0f
                val straighten=strengthSmoothstep(straightenRaw)
                val exitRaw=if(isMoving)(((moveProgress-0.34f)/0.66f).coerceIn(0f,1f)) else 0f
                val exitProgress=strengthSmoothstep(exitRaw)
                val headIndex=piece.cells.lastIndex
                val shift=if(isMoving) Offset(piece.dx*cell*travelCells*exitProgress,piece.dy*cell*travelCells*exitProgress) else Offset.Zero
                val pts=piece.cells.mapIndexed{index,c->
                    val original=Offset((c.x+.5f)*cell,(c.y+.5f)*cell)
                    val stepsBehind=(headIndex-index).toFloat()
                    val straight=Offset(
                        (piece.cells.last().x+.5f)*cell-piece.dx*cell*stepsBehind,
                        (piece.cells.last().y+.5f)*cell-piece.dy*cell*stepsBehind
                    )
                    Offset(
                        original.x+(straight.x-original.x)*straighten,
                        original.y+(straight.y-original.y)*straighten
                    )+shift
                }
                val path=Path().apply{moveTo(pts.first().x,pts.first().y);pts.drop(1).forEach{lineTo(it.x,it.y)}}
                val highlighted=piece.id==hintId
                val tint=if(highlighted) Color(0xFFFF8A00) else arrowColors[piece.id%arrowColors.size]
                if(highlighted) drawPath(path,Color(0xFFFFB52E).copy(alpha=0.20f+0.22f*hintPulse),style=Stroke(width=cell*(0.58f+0.20f*hintPulse),cap=StrokeCap.Round))
                drawPath(path,tint,style=Stroke(width=cell*.19f,cap=StrokeCap.Round))
                val head=pts.last()
                val tip=Offset(head.x+piece.dx*cell*.36f,head.y+piece.dy*cell*.36f)
                val side=Offset(-piece.dy*cell*.20f,piece.dx*cell*.20f)
                drawLine(tint,tip,Offset(head.x-piece.dx*cell*.18f+side.x,head.y-piece.dy*cell*.18f+side.y),cell*.13f,StrokeCap.Round)
                drawLine(tint,tip,Offset(head.x-piece.dx*cell*.18f-side.x,head.y-piece.dy*cell*.18f-side.y),cell*.13f,StrokeCap.Round)
            }
        }
        if(message.isNotEmpty()) Text(message,color=Color(0xFF286B60),fontSize=13.sp)
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
            Button(onClick={
                val safe=arrows.firstOrNull{ArrowPuzzleLogic.canExit(it,arrows)}
                hintId=safe?.id ?: -1
                message=if(safe!=null) "" else tr("अभी कोई खुला रास्ता नहीं मिला।","No clear exit found yet.")
            },modifier=Modifier.weight(1f),colors=ButtonDefaults.buttonColors(containerColor=Color(0xFF286F83))){Text(tr("💡 संकेत","💡 Hint"))}
            OutlinedButton(onClick={arrows=ArrowPuzzleLogic.generate(level);lives=3;escaped=0;hintId=-1;movingId=-1;message=tr("स्तर फिर से शुरू हुआ।","Level restarted.")},modifier=Modifier.weight(1f)){Text(tr("↻ फिर शुरू करें","↻ Restart"))}
        }
        if(lives<=0) Button(onClick={arrows=ArrowPuzzleLogic.generate(level);lives=3;escaped=0;hintId=-1;message=tr("फिर कोशिश करें!","Try again!")},modifier=Modifier.fillMaxWidth()){Text(tr("स्तर फिर खेलें","Try level again"))}
    }
}
