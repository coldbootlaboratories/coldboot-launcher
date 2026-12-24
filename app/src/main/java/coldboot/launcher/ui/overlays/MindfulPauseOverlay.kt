package coldboot.launcher.ui.overlays

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coldboot.launcher.model.AppEntry
import coldboot.launcher.model.HomeState
import coldboot.launcher.model.ThemeId
import coldboot.launcher.ui.theme.ThemePalettes
import kotlinx.coroutines.delay

/**
 * Mindful Launch Delay overlay: introduces an intentional pause before opening
 * distraction-prone apps, styled to match the active Coldboot theme.
 */
@Composable
fun MindfulPauseOverlay(
    app: AppEntry,
    state: HomeState,
    onConfirmLaunch: () -> Unit,
    onCancel: () -> Unit,
) {
    val totalSeconds = state.behavior.mindfulDelaySeconds.coerceAtLeast(3)
    var remainingSeconds by remember(app.componentKey) { mutableIntStateOf(totalSeconds) }

    LaunchedEffect(app.componentKey, totalSeconds) {
        remainingSeconds = totalSeconds
        while (remainingSeconds > 0) {
            delay(1_000L)
            remainingSeconds -= 1
        }
    }

    val isUnlocked = remainingSeconds <= 0
    val isTechTheme = state.themeId == ThemeId.TACTICAL_HUD || state.themeId == ThemeId.TERMINAL
    val palette = ThemePalettes.resolve(state.tokens.paletteId)
    val accent = if (isTechTheme) palette.primary else Color.White
    val fontFamily = if (isTechTheme) FontFamily.Monospace else FontFamily.Default
    val corner = RoundedCornerShape(if (isTechTheme) 2.dp else 16.dp)

    val progressTarget = if (totalSeconds > 0) {
        1f - (remainingSeconds.toFloat() / totalSeconds.toFloat())
    } else {
        1f
    }
    val animatedProgress by animateFloatAsState(
        targetValue = progressTarget,
        animationSpec = tween(durationMillis = 850),
        label = "mindfulProgress",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.96f))
            .padding(28.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, accent.copy(alpha = if (isTechTheme) 0.8f else 0.2f), corner)
                .background(Color.Black, corner)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = if (isTechTheme) "MINDFUL_INTERLOCK" else "Take a breath",
                color = accent.copy(alpha = 0.8f),
                fontFamily = fontFamily,
                fontSize = 12.sp,
                letterSpacing = if (isTechTheme) 2.sp else 0.5.sp,
            )

            // Countdown Ring
            Box(
                modifier = Modifier.size(116.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 3.dp.toPx()
                    val inset = strokeWidth / 2f
                    val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                    val topLeft = Offset(inset, inset)

                    drawArc(
                        color = accent.copy(alpha = 0.16f),
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth),
                    )
                    drawArc(
                        color = accent,
                        startAngle = -90f,
                        sweepAngle = animatedProgress * 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    )
                }

                Text(
                    text = if (isUnlocked) "OK" else "${remainingSeconds}s",
                    color = accent,
                    fontFamily = fontFamily,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Light,
                )
            }

            val opensToday = state.focusStats.launchesFor(app.componentKey)
            Text(
                text = if (isTechTheme) {
                    "CONFIRM LAUNCH: ${app.displayLabel.uppercase()}"
                } else {
                    "Still want to open ${app.displayLabel}?"
                },
                color = Color.White,
                fontFamily = fontFamily,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
            )

            if (opensToday > 0) {
                Text(
                    text = if (isTechTheme) {
                        "SESSIONS_TODAY: $opensToday"
                    } else {
                        "Opened $opensToday ${if (opensToday == 1) "time" else "times"} today"
                    },
                    color = accent.copy(alpha = 0.72f),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Primary action: Stay Focused / Abort
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(accent, corner)
                    .clickable(onClick = onCancel)
                    .padding(vertical = 13.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (isTechTheme) "ABORT LAUNCH" else "Stay Focused",
                    color = Color.Black,
                    fontFamily = fontFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            // Secondary action: Proceed (enabled after countdown)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = if (isUnlocked) 0.35f else 0.12f),
                        shape = corner,
                    )
                    .clickable(enabled = isUnlocked, onClick = onConfirmLaunch)
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = if (isUnlocked) {
                        if (isTechTheme) "OVERRIDE & LAUNCH" else "Open ${app.displayLabel}"
                    } else {
                        if (isTechTheme) "LOCKED (${remainingSeconds}s)" else "Wait ${remainingSeconds}s…"
                    },
                    color = Color.White.copy(alpha = if (isUnlocked) 0.9f else 0.35f),
                    fontFamily = fontFamily,
                    fontSize = 13.sp,
                )
            }
        }
    }
}
