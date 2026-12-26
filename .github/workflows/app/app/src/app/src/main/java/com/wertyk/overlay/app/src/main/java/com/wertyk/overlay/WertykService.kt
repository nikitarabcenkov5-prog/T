package com.wertyk.overlay

import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.*
import android.os.*
import android.view.*
import androidx.core.app.NotificationCompat
import kotlin.math.sin
import kotlin.random.Random

class WertykService : Service() {

    private lateinit var wm: WindowManager
    private lateinit var overlay: OverlayView
    private val handler = Handler(Looper.getMainLooper())
    private var lastFrame = System.nanoTime()
    private var frames = 0
    private var fps = 0

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        overlay = OverlayView(this)

        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )
        wm.addView(overlay, lp)

        startForeground(1, buildNotif())
        tick()
    }

    private fun buildNotif(): Notification {
        val ch = NotificationChannel("wertyk", "WERTYK", NotificationManager.IMPORTANCE_LOW)
        (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(ch)
        return NotificationCompat.Builder(this, "wertyk")
            .setContentTitle("WERTYK активен")
            .setContentText("Оверлей работает • @WERTYKgame")
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .setOngoing(true)
            .build()
    }

    private fun tick() {
        handler.postDelayed({
            val now = System.nanoTime()
            frames++
            if (now - lastFrame >= 1_000_000_000L) {
                fps = frames
                frames = 0
                lastFrame = now
            }
            overlay.invalidate()
            tick()
        }, 16)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        overlay.showFps     = intent?.getBooleanExtra("fps", true) ?: true
        overlay.showSnow    = intent?.getBooleanExtra("snow", true) ?: true
        overlay.showStretch = intent?.getBooleanExtra("stretch", false) ?: false
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
        runCatching { wm.removeView(overlay) }
    }

    override fun onBind(intent: Intent?) = null

    inner class OverlayView(ctx: Context) : View(ctx) {
        var showFps = true
        var showSnow = true
        var showStretch = false

        private val paintText = Paint().apply {
            color = Color.GREEN
            textSize = 48f
            isAntiAlias = true
            setShadowLayer(4f, 2f, 2f, Color.BLACK)
        }
        private val paintWatermark = Paint().apply {
            color = Color.argb(180, 0, 200, 255)
            textSize = 36f
            isAntiAlias = true
            setShadowLayer(4f, 2f, 2f, Color.BLACK)
        }
        private val snowPaint = Paint().apply {
            color = Color.WHITE
            isAntiAlias = true
        }
        private val borderPaint = Paint().apply {
            style = Paint.Style.STROKE
            strokeWidth = 20f
            color = Color.argb(120, 255, 0, 200)
        }
        private val flakes = List(120) {
            Flake(Random.nextFloat(), Random.nextFloat(),
                Random.nextFloat() * 6f + 2f,
                Random.nextFloat() * 3f + 1f)
        }
        private var phase = 0f
        private val matrix = Matrix()

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val w = width.toFloat()
            val h = height.toFloat()

            if (showFps) canvas.drawText("FPS: $fps", 30f, 90f, paintText)

            if (showSnow) {
                flakes.forEach { f ->
                    f.y += f.speed / h
                    if (f.y > 1f) { f.y = 0f; f.x = Random.nextFloat() }
                    canvas.drawCircle(f.x * w, f.y * h, f.r, snowPaint)
                }
            }

            if (showStretch) {
                phase += 0.05f
                val scale = 1f + 0.05f * sin(phase)
                matrix.setScale(scale, scale, w / 2, h / 2)
                canvas.save()
                canvas.concat(matrix)
                canvas.drawRect(0f, 0f, w, h, borderPaint)
                canvas.restore()
            }

            canvas.drawText("@WERTYKgame", 30f, h - 40f, paintWatermark)
        }

        data class Flake(var x: Float, var y: Float, var speed: Float, var r: Float)
    }
}
