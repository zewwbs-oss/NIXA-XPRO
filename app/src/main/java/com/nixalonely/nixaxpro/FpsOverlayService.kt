package com.nixalonely.nixaxpro

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.app.ActivityManager
import android.view.Gravity
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import java.io.RandomAccessFile
import java.util.Locale

/** Floating PC-style monitor. Android does not expose another app's true game FPS
 * through a general public API, so FPS/frame-time remain N/A instead of fabricated. */
class FpsOverlayService : Service() {
    private lateinit var windowManager: WindowManager
    private var overlay: LinearLayout? = null
    private var statsText: TextView? = null
    private val handler = Handler(Looper.getMainLooper())
    private var previousCpu: Pair<Long, Long>? = null

    private val updater = object : Runnable {
        override fun run() {
            statsText?.text = buildStats()
            handler.postDelayed(this, 1000L)
        }
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification())
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        showOverlay()
        handler.post(updater)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY

    override fun onDestroy() {
        handler.removeCallbacks(updater)
        overlay?.let { runCatching { windowManager.removeView(it) } }
        overlay = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    @Suppress("DEPRECATION")
    private fun showOverlay() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(9), dp(12), dp(9))
            setBackgroundColor(Color.argb(225, 12, 14, 18))
        }
        val heading = TextView(this).apply {
            text = "NIXA XPRO  •  PERFORMANCE"
            textSize = 10f
            setTextColor(Color.rgb(150, 160, 175))
        }
        val fps = TextView(this).apply {
            text = "FPS  N/A"
            textSize = 23f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setTextColor(Color.WHITE)
        }
        val stats = TextView(this).apply {
            textSize = 11f
            setTextColor(Color.rgb(220, 225, 232))
            setLineSpacing(dp(2).toFloat(), 1f)
        }
        root.addView(heading)
        root.addView(fps)
        root.addView(stats)
        statsText = stats
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE
        val params = WindowManager.LayoutParams(
            dp(190), WindowManager.LayoutParams.WRAP_CONTENT, type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.BOTTOM or Gravity.END
            x = dp(12)
            y = dp(72)
        }
        runCatching {
            windowManager.addView(root, params)
            overlay = root
        }.onFailure { stopSelf() }
    }

    private fun buildStats(): String {
        val cpu = readCpuPercent()?.let { "$it%" } ?: "N/A"
        val memory = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val info = ActivityManager.MemoryInfo()
        memory.getMemoryInfo(info)
        val used = (info.totalMem - info.availMem).coerceAtLeast(0L)
        val ram = if (info.totalMem > 0) "${(used * 100 / info.totalMem).toInt()}%" else "N/A"
        val refresh = (getSystemService(Context.WINDOW_SERVICE) as WindowManager)
            .defaultDisplay.refreshRate
        val display = String.format(Locale.US, "%.0f Hz display", refresh)
        return "Frame time   N/A\nCPU              $cpu\nRAM             $ram\nDisplay         $display\nTemp             N/A"
    }

    private fun readCpuPercent(): Int? = runCatching {
        RandomAccessFile("/proc/stat", "r").use { file ->
            val parts = file.readLine().trim().split(Regex("\\s+"))
            val values = parts.drop(1).map { it.toLong() }
            val idle = values[3] + (values.getOrNull(4) ?: 0L)
            val total = values.sum()
            val old = previousCpu
            previousCpu = total to idle
            if (old == null) null else {
                val totalDiff = total - old.first
                val idleDiff = idle - old.second
                if (totalDiff <= 0) null else
                    (((totalDiff - idleDiff).coerceAtLeast(0) * 100) / totalDiff).toInt()
            }
        }
    }.getOrNull()

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID, "NIXA XPRO FPS Monitor", NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            Notification.Builder(this, CHANNEL_ID) else Notification.Builder(this)
        return builder.setContentTitle("NIXA XPRO FPS Monitor")
            .setContentText("PC Gaming overlay aktif — FPS game mungkin tidak tersedia")
            .setSmallIcon(android.R.drawable.ic_menu_info_details)
            .setOngoing(true).build()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    companion object {
        const val ACTION_START = "com.nixalonely.nixaxpro.FPS_START"
        const val ACTION_STOP = "com.nixalonely.nixaxpro.FPS_STOP"
        private const val CHANNEL_ID = "nixa_fps_monitor"
        private const val NOTIFICATION_ID = 7301
    }
}
