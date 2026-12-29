package com.archieapps.ribaltareader

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.archieapps.ribalta.render.Fonts

internal object StageColors {
    val backstage = Color(0xff1a130d)
    val light = Color(0xffffc979)
    val amber = Color(0xffe98f1c)
    val ember = Color(0xff9f5406)
    val text = Color(0xfffff6ea)
    val muted = Color(0xffcdbba6)
    val alert = Color(0xff3a1712)
}

@Composable
internal fun HomeScreen(
    fonts: Fonts,
    english: Boolean,
    loading: Boolean,
    failure: String?,
    onOpenFile: () -> Unit,
    onOpenSample: () -> Unit,
) {
    val body = remember(fonts) { fonts.family("DM Sans") }
    Stage(loading) { wide ->
        val title: @Composable (Modifier) -> Unit = { modifier ->
            Column(modifier) {
                Text(
                    "Ribalta",
                    color = StageColors.text,
                    style = TextStyle(fontFamily = fonts.family("Archivo Black"), fontSize = 60.sp, lineHeight = 64.sp, letterSpacing = (-1).sp),
                )
                Text("Reader", color = StageColors.light, fontFamily = body, fontWeight = FontWeight.Light, fontSize = 40.sp, lineHeight = 44.sp)
                Spacer(Modifier.height(20.dp))
                Text(
                    if (english) "Open a .ribalta file and put it on stage." else "Abra um arquivo .ribalta e coloque em cena.",
                    color = StageColors.muted,
                    fontFamily = body,
                    fontSize = 18.sp,
                    lineHeight = 26.sp,
                    modifier = Modifier.widthIn(max = 280.dp),
                )
            }
        }
        val actions: @Composable (Modifier) -> Unit = { modifier ->
            Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (failure != null) {
                    Column(Modifier.fillMaxWidth().background(StageColors.alert, RoundedCornerShape(12.dp)).padding(16.dp)) {
                        Text(if (english) "Could not open the file" else "Não foi possível abrir o arquivo", color = StageColors.text, fontFamily = body, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(failure, color = StageColors.muted, fontFamily = body, fontSize = 13.sp, maxLines = 4)
                    }
                    Spacer(Modifier.height(4.dp))
                }
                PrimaryButton(
                    when {
                        loading -> if (english) "Opening…" else "Abrindo…"
                        english -> "Open file"
                        else -> "Abrir arquivo"
                    },
                    body,
                    enabled = !loading,
                    onClick = onOpenFile,
                )
                QuietButton(if (english) "See the sample" else "Ver o exemplo", body, enabled = !loading, onClick = onOpenSample)
            }
        }
        if (wide) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(48.dp)) {
                title(Modifier.weight(1f))
                actions(Modifier.weight(1f).widthIn(max = 360.dp))
            }
        } else {
            Column(Modifier.widthIn(max = 420.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(48.dp)) {
                title(Modifier)
                actions(Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
internal fun EmptyDocument(fonts: Fonts, english: Boolean, onBack: () -> Unit) {
    val body = remember(fonts) { fonts.family("DM Sans") }
    Stage(loading = false) {
        Column(Modifier.widthIn(max = 420.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(
                if (english) "Empty stage" else "Palco vazio",
                color = StageColors.text,
                style = TextStyle(fontFamily = fonts.family("Archivo Black"), fontSize = 36.sp, lineHeight = 42.sp),
            )
            Text(
                if (english) "This file has no pages. Add content to it or open another one." else "Este arquivo não tem páginas. Escreva algum conteúdo nele ou abra outro.",
                color = StageColors.muted,
                fontFamily = body,
                fontSize = 18.sp,
                lineHeight = 26.sp,
            )
            Spacer(Modifier.height(16.dp))
            PrimaryButton(if (english) "Back" else "Voltar", body, enabled = true, onClick = onBack)
        }
    }
}

@Composable
internal fun ErrorPanel(fonts: Fonts, english: Boolean, errors: List<Pair<Int, String>>, modifier: Modifier, onClose: () -> Unit) {
    val body = remember(fonts) { fonts.family("DM Sans") }
    Column(
        modifier.fillMaxWidth().background(StageColors.alert, RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            .windowInsetsPadding(WindowInsets.navigationBars).padding(start = 20.dp, end = 12.dp, top = 8.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                if (english) "The file has errors" else "O arquivo tem erros",
                color = StageColors.text,
                fontFamily = body,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                modifier = Modifier.weight(1f),
            )
            QuietButton(if (english) "Close" else "Fechar", body, enabled = true, onClick = onClose)
        }
        for ((line, message) in errors) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(if (english) "Line $line" else "Linha $line", color = StageColors.light, fontFamily = body, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.widthIn(min = 64.dp))
                Text(message, color = StageColors.text, fontFamily = body, fontSize = 13.sp, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun PrimaryButton(label: String, font: FontFamily, enabled: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = StageColors.ember,
            contentColor = Color.White,
            disabledContainerColor = StageColors.ember,
            disabledContentColor = Color.White,
        ),
        modifier = Modifier.fillMaxWidth().heightIn(min = 58.dp),
    ) {
        Text(label, fontFamily = font, fontWeight = FontWeight.Bold, fontSize = 17.sp)
    }
}

@Composable
private fun QuietButton(label: String, font: FontFamily, enabled: Boolean, onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.textButtonColors(contentColor = StageColors.light, disabledContentColor = StageColors.muted),
        modifier = Modifier.heightIn(min = 48.dp),
    ) {
        Text(label, fontFamily = font, fontWeight = FontWeight.Medium, fontSize = 16.sp)
    }
}

@Composable
private fun Stage(loading: Boolean, content: @Composable (wide: Boolean) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize().background(StageColors.backstage)) {
        val wide = maxWidth > maxHeight
        val lamps = if (wide) 110.dp else 190.dp
        Footlights(loading, Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(lamps + 40.dp))
        Box(
            Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(bottom = if (wide) 48.dp else 96.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 32.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            content(wide)
        }
    }
}

@Composable
private fun Footlights(loading: Boolean, modifier: Modifier) {
    val opening = remember { Animatable(0f) }
    val chase = remember { Animatable(0f) }
    LaunchedEffect(Unit) { opening.animateTo(1f, tween(1100, delayMillis = 150, easing = LinearEasing)) }
    LaunchedEffect(loading) {
        if (loading) {
            chase.animateTo(1f, infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart))
        } else {
            chase.snapTo(0f)
        }
    }
    Canvas(modifier) {
        val count = (size.width / 76.dp.toPx()).toInt().coerceAtLeast(4)
        val spacing = size.width / count
        for (index in 0 until count) {
            val lit = (opening.value * (count + 2) - index).coerceIn(0f, 2f) / 2f
            val level = if (loading) {
                val distance = (chase.value * count - index).mod(count.toFloat())
                (1f - distance / 3f).coerceAtLeast(0.2f)
            } else {
                lit
            }
            lamp(spacing * (index + 0.5f), spacing, level)
        }
    }
}

private fun DrawScope.lamp(x: Float, spacing: Float, level: Float) {
    val floor = size.height - 28.dp.toPx()
    val radius = 17.dp.toPx()
    val beam = Path().apply {
        moveTo(x - radius * 0.7f, floor - radius * 0.6f)
        lineTo(x - spacing * 0.85f, 0f)
        lineTo(x + spacing * 0.85f, 0f)
        lineTo(x + radius * 0.7f, floor - radius * 0.6f)
        close()
    }
    drawPath(beam, Brush.verticalGradient(listOf(Color.Transparent, StageColors.amber.copy(alpha = 0.2f * level)), startY = 0f, endY = floor))
    drawCircle(
        Brush.radialGradient(listOf(StageColors.light.copy(alpha = 0.55f * level), Color.Transparent), Offset(x, floor - radius * 0.7f), radius * 2f),
        radius * 2f,
        Offset(x, floor - radius * 0.7f),
    )
    drawArc(
        color = Color(0xff3b2a1a),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(x - radius, floor - radius),
        size = Size(radius * 2f, radius * 2f),
    )
    drawRect(Color(0xff0e0a07), Offset(x - spacing / 2f, floor), Size(spacing + 1f, size.height - floor))
    drawRect(StageColors.light.copy(alpha = 0.15f + 0.85f * level), Offset(x - radius * 0.8f, floor - radius - 1.dp.toPx()), Size(radius * 1.6f, 3.dp.toPx()))
}
