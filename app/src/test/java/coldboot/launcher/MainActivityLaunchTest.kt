package coldboot.launcher

import android.os.Looper
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MainActivityLaunchTest {

    @Test
    fun mainActivity_launchesAndCollectsFlowsWithoutCrashing() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        val activity = controller.get()
        assertNotNull(activity)

        // Let background DataStore / LauncherApps / Telemetry flows emit and recompose
        Thread.sleep(250)
        shadowOf(Looper.getMainLooper()).idle()

        controller.pause().stop().destroy()
    }
}
