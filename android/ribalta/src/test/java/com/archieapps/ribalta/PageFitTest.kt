package com.archieapps.ribalta

import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.unit.Density
import com.archieapps.ribalta.compiler.RibaltaCompiler
import com.archieapps.ribalta.ir.IrParser
import com.archieapps.ribalta.render.Fonts
import com.archieapps.ribalta.render.Images
import com.archieapps.ribalta.render.PageView
import com.archieapps.ribalta.render.RenderContext
import com.archieapps.ribalta.render.pageBackground
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(NativeSharingRobolectricRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w1920dp-h1080dp-mdpi")
class PageFitTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun aCrowdedPageKeepsItsLastLineInside() {
        val source = (1..30).joinToString("\n\n") { "Jogador $it" }
        val document = IrParser.compilation(RibaltaCompiler.compileJson(source)).document
        val page = document.pages[0]
        compose.setContent {
            val fonts = Fonts(LocalContext.current.applicationContext)
            val render = RenderContext(document.theme, fonts, document.icons, Images(null), pageBackground(document, page), false)
            CompositionLocalProvider(LocalDensity provides Density(1f)) { PageView(document, page, render) }
        }
        compose.waitForIdle()
        val last = compose.onAllNodesWithText("Jogador 30", useUnmergedTree = true).fetchSemanticsNodes().single { it.layoutInfo.isPlaced }
        val bottom = last.positionInRoot.y + last.size.height
        assertTrue("$bottom", last.size.height > 0 && bottom <= page.height!!)
    }
}
