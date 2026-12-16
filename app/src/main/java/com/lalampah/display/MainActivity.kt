package com.lalampah.display

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.lalampah.display.ui.DisplayMainScreen
import com.lalampah.display.ui.theme.LalampahDisplayTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Ensure display never sleeps in the bus
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        WindowCompat.setDecorFitsSystemWindows(window, false)

        // Kiosk Security: If provisioned on a dedicated head unit, lock task mode safely
        try {
            val dpm = getSystemService(android.app.admin.DevicePolicyManager::class.java)
            if (dpm != null && dpm.isLockTaskPermitted(packageName)) {
                startLockTask()
            }
        } catch (e: Throwable) {
            // Graceful fallback for non-managed emulators/tablets
        }

        setContent {
            LalampahDisplayTheme {
                DisplayMainScreen()
            }
        }

        hideSystemBars()
    }

    override fun onResume() {
        super.onResume()
        hideSystemBars()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            hideSystemBars()
        }
    }

    private fun hideSystemBars() {
        try {
            val decorView = window.peekDecorView() ?: window.decorView ?: return
            val controller = WindowCompat.getInsetsController(window, decorView)
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } catch (e: Throwable) {
            // Safe fallback so app never crashes on edge Android versions
            e.printStackTrace()
        }
    }
}
