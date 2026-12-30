package com.archieapps.ribaltareader

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.archieapps.ribalta.render.Fonts

internal object StageColors {
    val backstage = Color(0xff1a130d)
    val light = Color(0xffffc979)
    val ember = Color(0xff9f5406)
    val shade = Color(0xff7d3f05)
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
    Poster(
        fonts,
        if (loading) Lights.Chasing else Lights.On,
        "Ribalta\nReader",
    ) {
        Text(
            if (english) "Open a .ribalta file and put it on stage." else "Abra um arquivo .ribalta\ne coloque em cena.",
            color = StageColors.muted,
            fontFamily = body,
            fontSize = 18.sp,
            lineHeight = 26.sp,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(16.dp))
        if (failure != null) {
            Column(Modifier.fillMaxWidth().background(StageColors.alert, RoundedCornerShape(12.dp)).padding(16.dp)) {
                Text(if (english) "Could not open the file" else "Não foi possível abrir o arquivo", color = StageColors.text, fontFamily = body, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(failure, color = StageColors.muted, fontFamily = body, fontSize = 13.sp, maxLines = 4)
            }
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

@Composable
internal fun EmptyDocument(fonts: Fonts, english: Boolean, onBack: () -> Unit) {
    val body = remember(fonts) { fonts.family("DM Sans") }
    Poster(
        fonts,
        Lights.Off,
        if (english) "Empty\nstage" else "Palco\nvazio",
    ) {
        Text(
            if (english) "This file has no pages. Add content to it or open another one." else "Este arquivo não tem páginas. Escreva algum conteúdo nele ou abra outro.",
            color = StageColors.muted,
            fontFamily = body,
            fontSize = 18.sp,
            lineHeight = 26.sp,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(16.dp))
        PrimaryButton(if (english) "Back" else "Voltar", body, enabled = true, onClick = onBack)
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
private fun Poster(
    fonts: Fonts,
    lights: Lights,
    headline: String,
    actions: @Composable ColumnScope.() -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxSize().background(StageColors.backstage)) {
        val wide = maxWidth > maxHeight
        val field: @Composable (Modifier) -> Unit = { modifier ->
            BoxWithConstraints(modifier) {
                val fontSize = with(LocalDensity.current) { ((maxWidth - 64.dp).coerceAtMost(360.dp) / 3.95f).toSp() }
                var reserved by remember { mutableFloatStateOf(0f) }
                Footlights(lights, reserved, Modifier.fillMaxSize())
                Text(
                    headline,
                    color = Color.White,
                    style = TextStyle(fontFamily = fonts.family("Archivo Black"), fontSize = fontSize, lineHeight = 1.02.em, letterSpacing = (-0.03).em),
                    softWrap = false,
                    modifier = Modifier.onSizeChanged { reserved = it.height.toFloat() }
                        .windowInsetsPadding(WindowInsets.safeDrawing.only(if (wide) WindowInsetsSides.Top + WindowInsetsSides.Start else WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                        .padding(start = 32.dp, end = 32.dp, top = 28.dp, bottom = 8.dp),
                )
            }
        }
        val controls: @Composable (Modifier) -> Unit = { modifier ->
            Box(modifier, contentAlignment = Alignment.Center) {
                Column(
                    Modifier.verticalScroll(rememberScrollState())
                        .windowInsetsPadding(WindowInsets.safeDrawing.only(if (wide) WindowInsetsSides.Vertical + WindowInsetsSides.End else WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
                        .padding(horizontal = 32.dp, vertical = 24.dp)
                        .widthIn(max = 420.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    content = actions,
                )
            }
        }
        if (wide) {
            Row(Modifier.fillMaxSize()) {
                field(Modifier.weight(1f).fillMaxHeight())
                controls(Modifier.weight(1f).fillMaxHeight())
            }
        } else {
            Column(Modifier.fillMaxSize()) {
                field(Modifier.weight(1f).fillMaxWidth())
                controls(Modifier.fillMaxWidth())
            }
        }
    }
}
