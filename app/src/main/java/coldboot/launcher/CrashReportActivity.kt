package coldboot.launcher

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

/**
 * Zero-dependency pure-View crash diagnostics screen running in a separate :crash process.
 * Displays the exact stack trace on-device with a one-tap Copy button.
 */
class CrashReportActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val report = intent.getStringExtra(EXTRA_REPORT) ?: "Unknown crash (no stack trace available)."
        val pad = (16 * resources.displayMetrics.density).toInt()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.BLACK)
            setPadding(pad, pad * 2, pad, pad)
        }

        val title = TextView(this).apply {
            text = "COLDBOOT // CRASH DIAGNOSTIC"
            setTextColor(Color.rgb(0xF5, 0x9E, 0x0B))
            typeface = Typeface.MONOSPACE
            textSize = 16f
        }
        root.addView(title)

        val subtitle = TextView(this).apply {
            text = "Tap Copy Crash Log and share it so we can fix this immediately."
            setTextColor(Color.LTGRAY)
            textSize = 13f
            setPadding(0, pad / 2, 0, pad)
        }
        root.addView(subtitle)

        val buttonRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val copyBtn = Button(this).apply {
            text = "Copy Crash Log"
            setOnClickListener {
                val cm = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                cm?.setPrimaryClip(ClipData.newPlainText("Coldboot Crash Report", report))
                Toast.makeText(this@CrashReportActivity, "Crash log copied", Toast.LENGTH_SHORT).show()
            }
        }
        val retryBtn = Button(this).apply {
            text = "Retry Launch"
            setOnClickListener {
                startActivity(
                    Intent(this@CrashReportActivity, MainActivity::class.java).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                    },
                )
                finish()
            }
        }
        buttonRow.addView(copyBtn)
        buttonRow.addView(retryBtn)
        root.addView(buttonRow)

        val scroll = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f,
            )
            setPadding(0, pad, 0, 0)
        }
        val logView = TextView(this).apply {
            text = report
            setTextColor(Color.WHITE)
            typeface = Typeface.MONOSPACE
            textSize = 11f
            setTextIsSelectable(true)
        }
        scroll.addView(logView)
        root.addView(scroll)

        setContentView(root)
    }

    companion object {
        const val EXTRA_REPORT = "coldboot.launcher.EXTRA_CRASH_REPORT"
    }
}
