package coldboot.launcher

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import coldboot.launcher.ui.ColdbootRoot
import coldboot.launcher.ui.LauncherViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: LauncherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applySystemBars(isLightSurface = false)
        setContent {
            ColdbootRoot(
                viewModel = viewModel,
                onSystemBarAppearanceChanged = { isLight ->
                    applySystemBars(isLightSurface = isLight)
                },
            )
        }
    }

    private fun applySystemBars(isLightSurface: Boolean) {
        runCatching {
            if (isLightSurface) {
                val paperBg = Color.rgb(0xF6, 0xF4, 0xEE)
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.light(paperBg, paperBg),
                    navigationBarStyle = SystemBarStyle.light(paperBg, paperBg),
                )
            } else {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.dark(Color.BLACK),
                    navigationBarStyle = SystemBarStyle.dark(Color.BLACK),
                )
            }
        }
    }
}
