package coldboot.launcher

import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import coldboot.launcher.ui.ColdbootRoot
import coldboot.launcher.ui.LauncherViewModel
import java.io.PrintWriter
import java.io.StringWriter

class MainActivity : ComponentActivity() {
    private val viewModel: LauncherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            applySystemBars(isLightSurface = false)
            setContent {
                MaterialTheme(colorScheme = darkColorScheme()) {
                    ColdbootRoot(
                        viewModel = viewModel,
                        onSystemBarAppearanceChanged = { isLight ->
                            applySystemBars(isLightSurface = isLight)
                        },
                    )
                }
            }
        } catch (t: Throwable) {
            launchCrashReport(t)
        }
    }

    private fun launchCrashReport(throwable: Throwable) {
        val sw = StringWriter()
        throwable.printStackTrace(PrintWriter(sw))
        val report = buildString {
            appendLine("Coldboot Launcher Crash Report (MainActivity.onCreate)")
            appendLine("Version: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
            appendLine("Device: ${Build.MANUFACTURER} ${Build.MODEL}")
            appendLine("Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
            appendLine()
            append(sw.toString())
        }
        startActivity(
            Intent(this, CrashReportActivity::class.java).apply {
                putExtra(CrashReportActivity.EXTRA_REPORT, report)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            },
        )
        finish()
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
