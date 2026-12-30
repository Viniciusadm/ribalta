package com.archieapps.ribaltareader

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import kotlinx.coroutines.delay

internal enum class Lights { On, Off, Chasing }

private const val ART_WIDTH = 392f
private const val ART_BOTTOM = 300f
private const val ART_HEIGHT = 168f

private fun path(data: String): Path = PathParser().parsePathString(data).toPath()

private class Lamp(beam: String, shell: String, ribs: String, bulb: String, socket: String, val shadow: Float) {
    val beam = path(beam)
    val shell = path(shell)
    val ribs = path(ribs)
    val bulb = path(bulb)
    val socket = path(socket)
}

private val brass = Color(0xffc9761a)
private val unlitShell = Color(0xff4a2608)
private val unlitRibs = Color(0xff2c1808)

@Composable
internal fun Footlights(lights: Lights, reserved: Float, modifier: Modifier) {
    val lamps = remember { lamps() }
    val floor = remember { path(FLOOR) }
    var lit by remember { mutableStateOf(emptySet<Int>()) }
    LaunchedEffect(lights) {
        val all = lamps.indices.toSet()
        when (lights) {
            Lights.Off -> lit = emptySet()
            Lights.On -> for (index in lamps.indices) {
                if (index !in lit) {
                    delay(180)
                    lit = lit + index
                }
            }
            Lights.Chasing -> {
                var dark = 0
                while (true) {
                    lit = all - dark
                    delay(400)
                    dark = (dark + 1) % lamps.size
                }
            }
        }
    }
    Canvas(modifier) {
        val scaleX = size.width / ART_WIDTH
        val scaleY = ((size.height - reserved) / ART_HEIGHT).coerceIn(scaleX * 0.5f, scaleX)
        drawRect(StageColors.shade)
        clipRect {
            withTransform({
                translate(0f, size.height - ART_BOTTOM * scaleY)
                scale(scaleX, scaleY, Offset.Zero)
            }) {
                lamps.forEachIndexed { index, lamp -> if (index in lit) drawPath(lamp.beam, StageColors.ember) }
                for (index in lamps.indices.reversed()) {
                    val lamp = lamps[index]
                    val on = index in lit
                    translate(lamp.shadow, -lamp.shadow * 0.6f) { drawPath(lamp.shell, unlitRibs) }
                    drawPath(lamp.shell, if (on) StageColors.light else unlitShell)
                    drawPath(lamp.ribs, if (on) brass else unlitRibs)
                    drawPath(lamp.bulb, if (on) StageColors.text else StageColors.shade)
                    drawPath(lamp.socket, StageColors.backstage)
                }
                drawPath(floor, StageColors.backstage)
            }
        }
    }
}

private fun lamps() = listOf(
    Lamp(
        beam = "M-20.0,205.0L-300.0,-2295.0L126.0,-2295.0L158.0,205.0Z",
        shell = "M31.6,293.7L26.5,269.4L-38.9,245.2L-40.2,232.2L-30.2,212.4L-22.0,206.5L-25.6,189.2L-9.0,174.4L6.7,176.2L11.9,160.8L27.5,155.0L43.1,158.8L54.8,148.8L73.9,149.4L83.9,156.5L94.6,146.0L113.8,153.4L119.3,168.2L132.3,171.3L144.8,182.1L151.8,194.7L167.8,194.9L177.6,206.8L168.9,226.4L116.1,271.9L107.1,293.7Z",
        ribs = "M-19.1,214.4L-12.7,209.3L38.9,258.3ZM5.7,184.8L15.5,181.5L50.5,252.5ZM44.0,176.2L49.8,177.6L62.2,248.5ZM78.3,169.8L86.0,173.7L74.9,244.2ZM112.1,177.0L116.0,184.3L86.9,243.9ZM146.0,197.2L146.0,205.0L98.0,253.6Z",
        bulb = "M56.9,273.2L53.5,260.4L41.5,246.3L40.3,229.7L52.7,215.0L73.5,211.1L88.6,216.9L98.7,231.6L95.8,247.6L86.3,260.4L82.5,273.2Z",
        socket = "M50.8,269.4L87.9,267.4L91.8,296.2L47.0,296.2Z",
        shadow = 6f,
    ),
    Lamp(
        beam = "M158.0,210.0L382.0,-2310.0L462.0,-2295.0L270.0,205.0Z",
        shell = "M186.8,267.0L183.4,251.1L144.0,226.0L143.4,216.0L150.2,205.8L157.2,203.0L158.6,191.9L167.9,185.0L178.3,185.3L184.3,177.6L193.5,174.2L203.0,177.0L209.3,172.7L218.8,173.4L225.2,177.6L232.4,170.7L244.3,174.1L248.6,186.8L257.0,185.5L270.5,196.0L269.8,206.5L276.2,210.6L281.7,221.2L280.8,231.8L242.2,252.8L236.4,267.0Z",
        ribs = "M161.1,211.1L166.7,209.5L194.7,243.9ZM178.9,194.0L185.0,193.3L201.1,237.0ZM202.0,188.6L206.5,191.4L209.3,232.0ZM221.2,186.0L226.0,189.0L216.6,233.8ZM243.0,194.2L245.1,197.8L224.6,236.1ZM261.5,211.0L262.0,217.1L231.1,243.5Z",
        bulb = "M203.2,253.6L201.0,245.2L193.8,236.0L193.5,225.0L200.5,215.4L213.7,212.9L224.2,216.6L230.7,226.3L227.8,236.8L221.8,245.2L220.2,253.6Z",
        socket = "M199.4,251.1L223.8,249.8L226.3,268.7L196.9,268.7Z",
        shadow = 4.5f,
    ),
    Lamp(
        beam = "M272.0,212.0L744.0,-2316.0L860.0,-2304.0L340.0,208.0Z",
        shell = "M288.5,249.3L286.3,238.8L261.7,219.9L261.6,214.5L267.7,207.2L271.6,204.8L273.1,196.5L280.5,191.8L288.3,193.2L292.8,187.5L304.3,186.8L309.0,190.1L316.0,189.0L324.1,192.2L329.0,196.7L334.4,196.5L341.5,203.2L342.2,208.6L347.6,212.2L353.0,221.1L350.9,228.8L324.8,239.9L320.9,249.3Z",
        ribs = "M273.0,209.8L276.5,207.8L293.1,231.0ZM288.4,197.2L291.2,198.7L299.9,229.7ZM306.8,194.0L310.6,195.3L306.3,228.8ZM325.6,201.2L326.9,203.5L313.0,229.5ZM339.5,208.3L340.3,213.3L318.1,233.3Z",
        bulb = "M299.3,240.5L297.6,235.0L293.3,228.9L292.7,221.8L298.0,215.5L305.7,213.8L313.0,216.3L317.5,222.6L315.8,229.5L311.8,235.0L310.1,240.5Z",
        socket = "M296.8,238.8L312.7,238.0L314.4,250.4L295.1,250.4Z",
        shadow = 3f,
    ),
    Lamp(
        beam = "M347.0,212.0L1079.0,-2316.0L1372.0,-2310.0L396.0,210.0Z",
        shell = "M356.9,237.2L355.4,230.2L339.8,215.8L339.9,211.3L345.3,206.1L349.9,203.5L352.9,199.3L361.1,196.3L365.0,197.5L369.5,194.8L378.0,196.6L381.5,200.3L386.0,201.2L390.8,205.4L392.6,209.2L395.9,211.7L400.1,220.7L399.4,225.2L381.3,230.9L378.7,237.2Z",
        ribs = "M349.5,205.4L351.8,204.4L362.0,224.7ZM364.0,202.1L366.7,202.6L367.0,223.8ZM379.5,202.0L381.4,204.0L372.4,223.2ZM390.1,209.9L391.3,212.4L376.4,226.4Z",
        bulb = "M364.4,231.3L363.2,227.6L359.9,223.5L359.6,218.7L363.4,214.5L368.8,213.4L373.5,215.0L376.3,219.3L375.4,223.9L372.2,227.6L371.5,231.3Z",
        socket = "M362.4,230.2L373.2,229.6L374.3,238.0L361.3,238.0Z",
        shadow = 2f,
    ),
)

private const val FLOOR = "M-6.0,281.0L58.0,276.0L120.0,263.0L236.0,247.0L301.0,238.0L398.0,222.0L398.0,330.0L-6.0,330.0Z"
