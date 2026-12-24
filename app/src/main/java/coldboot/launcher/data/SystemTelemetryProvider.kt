package coldboot.launcher.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.core.content.ContextCompat
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

data class SystemTelemetry(
    val now: ZonedDateTime = ZonedDateTime.now(),
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false,
) {
    fun formatTime(use24h: Boolean): String {
        val pattern = if (use24h) "HH:mm" else "h:mm"
        return now.format(DateTimeFormatter.ofPattern(pattern, Locale.getDefault()))
    }

    fun formatDate(): String {
        val day = now.dayOfMonth
        val suffix = when {
            day in 11..13 -> "th"
            day % 10 == 1 -> "st"
            day % 10 == 2 -> "nd"
            day % 10 == 3 -> "rd"
            else -> "th"
        }
        val dayOfWeek = now.format(DateTimeFormatter.ofPattern("EEEE", Locale.getDefault()))
        val month = now.format(DateTimeFormatter.ofPattern("MMM", Locale.getDefault()))
        return "$dayOfWeek, $day$suffix $month"
    }
}

/**
 * Event-driven battery and minute-tick observer. Uses system broadcasts instead of polling
 * so the launcher consumes negligible battery while idle.
 */
class SystemTelemetryProvider(
    private val context: Context,
) {
    fun observeTelemetry(): Flow<SystemTelemetry> = callbackFlow {
        var latestBattery = readInitialBattery()
        trySend(SystemTelemetry(ZonedDateTime.now(), latestBattery.first, latestBattery.second))

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                when (intent?.action) {
                    Intent.ACTION_BATTERY_CHANGED -> {
                        latestBattery = parseBattery(intent)
                        trySend(SystemTelemetry(ZonedDateTime.now(), latestBattery.first, latestBattery.second))
                    }
                    Intent.ACTION_TIME_TICK,
                    Intent.ACTION_TIME_CHANGED,
                    Intent.ACTION_TIMEZONE_CHANGED,
                    -> {
                        trySend(SystemTelemetry(ZonedDateTime.now(), latestBattery.first, latestBattery.second))
                    }
                }
            }
        }

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        }
        val registered = runCatching {
            ContextCompat.registerReceiver(
                context,
                receiver,
                filter,
                ContextCompat.RECEIVER_NOT_EXPORTED,
            )
            true
        }.getOrDefault(false)

        awaitClose {
            if (registered) {
                runCatching { context.unregisterReceiver(receiver) }
            }
        }
    }

    private fun readInitialBattery(): Pair<Int, Boolean> {
        val intent = runCatching {
            ContextCompat.registerReceiver(
                context,
                null,
                IntentFilter(Intent.ACTION_BATTERY_CHANGED),
                ContextCompat.RECEIVER_NOT_EXPORTED,
            )
        }.getOrNull()
        return if (intent != null) parseBattery(intent) else 100 to false
    }

    private fun parseBattery(intent: Intent): Pair<Int, Boolean> {
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
        val pct = if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else 100
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        return pct to charging
    }
}
