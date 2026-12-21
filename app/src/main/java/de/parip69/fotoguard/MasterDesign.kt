package de.parip69.fotoguard

import android.os.Build
import android.util.Size
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size as DrawSize
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val cyan = Color(0xFF00B8EB)
private val deepBlue = Color(0xFF0076B5)
private val iceBlue = Color(0xFFB5E4F9)

@Composable
internal fun MasterPanel(modifier: Modifier = Modifier, accent: Color? = null, content: @Composable ColumnScope.() -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(17.dp)
    val tint = accent ?: colors.primary
    Column(modifier.clip(shape).background(Brush.verticalGradient(listOf(
        tint.copy(alpha = 0.13f), colors.surface
    ))).border(1.dp, tint.copy(alpha = 0.24f), shape).padding(14.dp), content = content)
}

@Composable
internal fun StorageRing(potential: String, fraction: Float, modifier: Modifier = Modifier) {
    val track = MaterialTheme.colorScheme.surfaceVariant
    Box(modifier.size(124.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 12.dp.toPx()
            val inset = stroke / 2
            val area = DrawSize(size.width - stroke, size.height - stroke)
            drawArc(track, -90f, 360f, false, Offset(inset, inset), area, style = Stroke(stroke))
            if (fraction > 0) drawArc(Brush.sweepGradient(listOf(iceBlue, cyan, deepBlue, iceBlue)), -90f,
                360f * fraction.coerceIn(0f, 1f), false, Offset(inset, inset), area, style = Stroke(stroke))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(potential, fontWeight = FontWeight.Bold, fontSize = 21.sp)
            Text("Potenzial", fontWeight = FontWeight.Medium, fontSize = 13.sp)
        }
    }
}

@Composable
internal fun SearchButton(enabled: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Box(Modifier.fillMaxWidth().height(54.dp).clip(shape).background(Brush.verticalGradient(
        if (enabled) listOf(iceBlue, cyan, deepBlue) else listOf(Color.Gray, Color.DarkGray)
    )).clickable(enabled = enabled, onClick = onClick), contentAlignment = Alignment.Center) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MasterGlyph("scan", Color(0xFF091526))
            Text("Suche starten", color = Color(0xFF091526), fontSize = 19.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
internal fun MasterGlyph(kind: String, color: Color, modifier: Modifier = Modifier.size(26.dp)) {
    Canvas(modifier) {
        val u = size.minDimension / 24f
        val w = 1.8f * u
        fun line(x1: Float, y1: Float, x2: Float, y2: Float) = drawLine(color, Offset(x1*u,y1*u), Offset(x2*u,y2*u), w, StrokeCap.Round)
        fun box(x: Float,y: Float,width: Float,height: Float) = drawRoundRect(color, Offset(x*u,y*u), DrawSize(width*u,height*u), CornerRadius(2*u), style=Stroke(w))
        when (kind) {
            "duplicate" -> { box(8f,2f,13f,15f); box(3f,7f,13f,15f) }
            "image" -> { box(3f,3f,18f,18f); drawCircle(color,1.5f*u,Offset(8*u,8*u)); line(4f,17f,9f,12f);line(9f,12f,13f,16f);line(13f,16f,17f,11f);line(17f,11f,21f,15f) }
            "protect" -> { val p=Path().apply {moveTo(12*u,2*u);lineTo(21*u,6*u);lineTo(20*u,14*u);quadraticBezierTo(18*u,19*u,12*u,22*u);quadraticBezierTo(6*u,19*u,4*u,14*u);lineTo(3*u,6*u);close()};drawPath(p,color,style=Stroke(w));line(8f,12f,11f,15f);line(11f,15f,16f,9f) }
            "scan" -> { line(3f,8f,3f,3f);line(3f,3f,8f,3f);line(16f,3f,21f,3f);line(21f,3f,21f,8f);line(3f,16f,3f,21f);line(3f,21f,8f,21f);line(21f,16f,21f,21f);line(16f,21f,21f,21f);line(9f,12f,15f,12f) }
            "search" -> { drawCircle(color,7*u,Offset(10*u,10*u),style=Stroke(w));line(15f,15f,21f,21f) }
            "folder" -> { val p=Path().apply {moveTo(3*u,5*u);lineTo(10*u,5*u);lineTo(12*u,8*u);lineTo(21*u,8*u);lineTo(21*u,20*u);lineTo(3*u,20*u);close()};drawPath(p,color,style=Stroke(w)) }
            "home" -> { val p=Path().apply {moveTo(3*u,11*u);lineTo(12*u,3*u);lineTo(21*u,11*u);lineTo(19*u,11*u);lineTo(19*u,21*u);lineTo(14*u,21*u);lineTo(14*u,14*u);lineTo(10*u,14*u);lineTo(10*u,21*u);lineTo(5*u,21*u);lineTo(5*u,11*u);close()};drawPath(p,color) }
            "ai" -> { val p=Path().apply{moveTo(12*u,2*u);quadraticBezierTo(13*u,10*u,22*u,12*u);quadraticBezierTo(13*u,14*u,12*u,22*u);quadraticBezierTo(10*u,14*u,2*u,12*u);quadraticBezierTo(10*u,10*u,12*u,2*u)};drawPath(p,color,style=Stroke(w)) }
            else -> { drawCircle(color,7*u,Offset(12*u,12*u),style=Stroke(w));drawCircle(color,2.4f*u,Offset(12*u,12*u),style=Stroke(w)); for(i in 0..7){ val angle=i*Math.PI/4; val dx=kotlin.math.cos(angle).toFloat();val dy=kotlin.math.sin(angle).toFloat();line(12+dx*8,12+dy*8,12+dx*10,12+dy*10) } }
        }
    }
}

@Composable
internal fun FileThumbnail(file: FileItem) {
    val resolver = LocalContext.current.contentResolver
    val bitmap by produceState<android.graphics.Bitmap?>(null, file.uri) {
        value = withContext(Dispatchers.IO) {
            if (Build.VERSION.SDK_INT >= 29) runCatching { resolver.loadThumbnail(file.uri, Size(240, 180), null) }.getOrNull() else null
        }
    }
    Box(Modifier.size(112.dp,86.dp).clip(RoundedCornerShape(11.dp)).background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment=Alignment.Center) {
        bitmap?.let { Image(it.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale=ContentScale.Crop) }
            ?: MasterGlyph("image", MaterialTheme.colorScheme.primary)
    }
}
