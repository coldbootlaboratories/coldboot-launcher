package coldboot.launcher.ui.overlays

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coldboot.launcher.model.AppEntry
import coldboot.launcher.model.AppGroup
import coldboot.launcher.model.HomeState
import coldboot.launcher.model.ThemeId
import coldboot.launcher.ui.theme.ThemePalettes

@Composable
fun GroupModalOverlay(
    group: AppGroup,
    state: HomeState,
    onLaunchApp: (AppEntry) -> Unit,
    onOpenDrawer: () -> Unit,
    onDismiss: () -> Unit,
) {
    val isHud = state.themeId == ThemeId.TACTICAL_HUD
    val palette = ThemePalettes.resolve(state.tokens.paletteId)
    val accent = if (isHud) palette.primary else Color.White
    val fontFamily = if (isHud) FontFamily.Monospace else FontFamily.Default
    val corner = RoundedCornerShape(if (isHud) 2.dp else 14.dp)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.88f))
            .clickable(onClick = onDismiss)
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Black, corner)
                .border(1.5.dp, accent, corner)
                .clickable(enabled = false) {}
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column {
                    Text(
                        text = group.code,
                        color = accent.copy(alpha = 0.7f),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                    )
                    Text(
                        text = group.name.uppercase(),
                        color = accent,
                        fontFamily = fontFamily,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                    )
                }
                Text(
                    text = "✕",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 16.sp,
                    modifier = Modifier
                        .clickable(onClick = onDismiss)
                        .padding(4.dp),
                )
            }

            if (group.apps.isEmpty()) {
                Text(
                    text = "No apps assigned to ${group.name} yet. Open All Apps and tap ⋯ on any app to assign it here.",
                    color = Color.White.copy(alpha = 0.6f),
                    fontFamily = fontFamily,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, accent, corner)
                        .clickable {
                            onDismiss()
                            onOpenDrawer()
                        }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "OPEN ALL APPS",
                        color = accent,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    group.apps.forEach { app ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, accent.copy(alpha = 0.35f), corner)
                                .clickable {
                                    onLaunchApp(app)
                                    onDismiss()
                                }
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = if (isHud) app.displayLabel.uppercase() else app.displayLabel,
                                color = Color.White,
                                fontFamily = fontFamily,
                                fontSize = 15.sp,
                            )
                            Text(
                                text = "RUN ↗",
                                color = accent.copy(alpha = 0.7f),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                            )
                        }
                    }
                }
            }
        }
    }
}
