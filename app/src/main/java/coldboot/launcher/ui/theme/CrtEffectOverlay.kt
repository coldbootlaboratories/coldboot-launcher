package coldboot.launcher.ui.theme

import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush

private const val CRT_AGSL_SOURCE = """
    uniform float2 iResolution;
    uniform float scanlineAlpha;

    half4 main(float2 fragCoord) {
        float2 uv = fragCoord / max(iResolution, float2(1.0, 1.0));
        // Smooth horizontal CRT scanlines
        float scan = 0.5 + 0.5 * sin(fragCoord.y * 1.5707963);
        float scanDark = (1.0 - scan) * scanlineAlpha;

        // Subtle CRT corner vignette
        float2 centered = (uv - 0.5) * 2.0;
        float distSq = dot(centered, centered);
        float vignette = smoothstep(0.65, 1.85, distSq) * (scanlineAlpha * 0.65);

        float alpha = clamp(scanDark + vignette, 0.0, 0.85);
        return half4(0.0, 0.0, 0.0, half(alpha));
    }
"""

/**
 * Hardware-accelerated CRT scanline + vignette overlay.
 * Uses AGSL RuntimeShader on Android 13+ (API 33+) and falls back to a lightweight
 * Canvas draw loop on Android 10-12 (API 29-32). Zero continuous animations while idle.
 */
@Composable
fun CrtEffectOverlay(
    scanlineOpacity: Float,
    modifier: Modifier = Modifier,
) {
    val clampedAlpha = scanlineOpacity.coerceIn(0f, 0.7f)
    if (clampedAlpha <= 0.01f) return

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        AgslCrtOverlay(scanlineAlpha = clampedAlpha, modifier = modifier)
    } else {
        CanvasCrtFallback(scanlineAlpha = clampedAlpha, modifier = modifier)
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@Composable
private fun AgslCrtOverlay(
    scanlineAlpha: Float,
    modifier: Modifier,
) {
    val shader = remember { runCatching { RuntimeShader(CRT_AGSL_SOURCE) }.getOrNull() }
    if (shader == null) {
        CanvasCrtFallback(scanlineAlpha = scanlineAlpha, modifier = modifier)
        return
    }
    val brush = remember(shader) { ShaderBrush(shader) }

    Canvas(modifier = modifier) {
        shader.setFloatUniform("iResolution", size.width, size.height)
        shader.setFloatUniform("scanlineAlpha", scanlineAlpha)
        drawRect(brush = brush)
    }
}

@Composable
private fun CanvasCrtFallback(
    scanlineAlpha: Float,
    modifier: Modifier,
) {
    Canvas(modifier = modifier) {
        val step = 4f * density
        val lineHeight = 1.5f * density
        var y = 0f
        val scanColor = Color.Black.copy(alpha = scanlineAlpha)
        while (y < size.height) {
            drawLine(
                color = scanColor,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = lineHeight,
            )
            y += step
        }

        // Subtle edge vignette
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.Transparent,
                    Color.Black.copy(alpha = scanlineAlpha * 0.45f),
                ),
                center = center,
                radius = maxOf(size.width, size.height) * 0.72f,
            ),
        )
    }
}
