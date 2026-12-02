package ch.sonnhalde.fotobox.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

/** Dauer eines vollen Durchlaufs in Millisekunden. Alle Bewegungen sind ganzzahlige Vielfache davon, die Schleife ist also nahtlos. */
private const val LOOP_MS = 48_000

private class Mote(val x: Float, val size: Float, val speed: Int, val phase: Float, val sway: Float, val swayPhase: Float)

/**
 * Warme Standard-Animation fuer den Startbildschirm (statt des blauen Verlaufs): goldener Verlauf,
 * langsam drehende Sonnenstrahlen oben rechts, weich treibende Lichtflecken und aufsteigende Lichtpunkte.
 * Gezeichnet wird nur im Canvas (kein Neuaufbau der Oberflaeche pro Bild).
 */
@Composable
fun StartBackground(modifier: Modifier = Modifier.fillMaxSize()) {
    val transition = rememberInfiniteTransition(label = "start-bg")
    val t = transition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(LOOP_MS, easing = LinearEasing), RepeatMode.Restart),
        label = "t",
    )
    val motes = remember {
        val r = Random(7)
        List(18) {
            Mote(
                x = r.nextFloat(), size = 3f + r.nextFloat() * 7f, speed = 1 + r.nextInt(3), phase = r.nextFloat(),
                sway = 0.01f + r.nextFloat() * 0.02f, swayPhase = r.nextFloat(),
            )
        }
    }

    Canvas(modifier) {
        val p = t.value // Lesen nur hier: loest nur ein Neuzeichnen aus
        val w = size.width
        val h = size.height

        drawRect(
            Brush.verticalGradient(
                0f to Color(0xFFF6D488),
                0.5f to Color(0xFFE3AC40),
                1f to Color(0xFFB48425),
            ),
        )

        // Sonne oben rechts mit atmendem Schein und drehenden Strahlen
        val sun = Offset(w * 0.84f, h * 0.16f)
        val reach = hypot(w, h) * 1.2f
        rotate(degrees = p * 360f, pivot = sun) { drawRays(sun, reach, count = 12, color = Color(0x1FFFFFFF)) }
        rotate(degrees = -p * 360f * 2f, pivot = sun) { drawRays(sun, reach * 0.8f, count = 8, color = Color(0x14FFFFFF)) }
        val breathe = 1f + 0.06f * sin(2 * PI.toFloat() * p * 6f)
        drawGlow(sun, h * 0.55f * breathe, Color(0xCCFFF3CF))
        drawGlow(sun, h * 0.16f, Color(0xFFFFFBEF))

        // Grosse weiche Lichtflecken, die langsam wandern
        drawGlow(Offset(w * (0.30f + 0.20f * sin(2 * PI.toFloat() * p)), h * (0.62f + 0.12f * cos(2 * PI.toFloat() * p * 2f))), h * 0.75f, Color(0x55FFE9B0))
        drawGlow(Offset(w * (0.70f + 0.18f * cos(2 * PI.toFloat() * p * 2f)), h * (0.78f + 0.10f * sin(2 * PI.toFloat() * p))), h * 0.65f, Color(0x40FFD27A))
        drawGlow(Offset(w * (0.12f + 0.10f * sin(2 * PI.toFloat() * p * 3f)), h * (0.28f + 0.10f * cos(2 * PI.toFloat() * p))), h * 0.45f, Color(0x33FFFFFF))

        // Aufsteigende Lichtpunkte
        val dp = density
        for (m in motes) {
            val f = (p * m.speed + m.phase) % 1f
            val x = w * (m.x + m.sway * sin(2 * PI.toFloat() * (p * m.speed * 2f + m.swayPhase)))
            val y = h * (1.05f - 1.1f * f)
            val alpha = sin(PI.toFloat() * f).coerceIn(0f, 1f)
            val r = m.size * dp
            drawGlow(Offset(x, y), r * 2.4f, Color(0x66FFF3CF), alpha)
            drawCircle(Color.White.copy(alpha = 0.75f * alpha), r * 0.6f, Offset(x, y))
        }
    }
}

private fun DrawScope.drawGlow(center: Offset, radius: Float, color: Color, alpha: Float = 1f) {
    if (alpha <= 0f) return
    drawCircle(
        Brush.radialGradient(
            0f to color.copy(alpha = color.alpha * alpha),
            1f to color.copy(alpha = 0f),
            center = center, radius = radius,
        ),
        radius = radius, center = center,
    )
}

/** [count] Strahlen (Dreiecke) vom Mittelpunkt, jeder halb so breit wie der Abstand zum naechsten. */
private fun DrawScope.drawRays(center: Offset, length: Float, count: Int, color: Color) {
    val step = 2 * PI.toFloat() / count
    val half = step / 4f
    val path = Path()
    for (i in 0 until count) {
        val a = i * step
        path.moveTo(center.x, center.y)
        path.lineTo(center.x + length * cos(a - half), center.y + length * sin(a - half))
        path.lineTo(center.x + length * cos(a + half), center.y + length * sin(a + half))
        path.close()
    }
    drawPath(path, color)
}
