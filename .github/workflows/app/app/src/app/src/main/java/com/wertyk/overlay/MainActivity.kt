package com.wertyk.overlay

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1)
        }

        val ll = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 40, 40, 40)
        }
        val title = TextView(this).apply {
            text = "WERTYK"
            textSize = 26f
            setPadding(0, 0, 0, 30)
        }
        val btnPerm = Button(this).apply {
            text = "1. Разрешить оверлей"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")))
            }
        }
        val swFps     = Switch(this).apply { text = "FPS-счётчик"; isChecked = true }
        val swSnow    = Switch(this).apply { text = "Снег"; isChecked = true }
        val swStretch = Switch(this).apply { text = "Растяжение"; isChecked = false }
        val btnStart = Button(this).apply {
            text = "2. Запустить WERTYK"
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    Toast.makeText(this@MainActivity,
                        "Сначала разреши оверлей!", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                val i = Intent(this@MainActivity, WertykService::class.java).apply {
                    putExtra("fps", swFps.isChecked)
                    putExtra("snow", swSnow.isChecked)
                    putExtra("stretch", swStretch.isChecked)
                }
                startForegroundService(i)
                Toast.makeText(this@MainActivity, "WERTYK запущен",
                    Toast.LENGTH_SHORT).show()
            }
        }
        val btnStop = Button(this).apply {
            text = "3. Остановить"
            setOnClickListener {
                stopService(Intent(this@MainActivity, WertykService::class.java))
            }
        }
        val btnCopyTg = Button(this).apply {
            text = "📋 Скопировать @WERTYKgame"
            setOnClickListener {
                val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("tg", "@WERTYKgame"))
                Toast.makeText(this@MainActivity,
                    "@WERTYKgame скопирован", Toast.LENGTH_SHORT).show()
            }
        }
        val btnOpenTg = Button(this).apply {
            text = "✈️ Открыть Telegram-канал"
            setOnClickListener {
                try {
                    startActivity(Intent(Intent.ACTION_VIEW,
                        Uri.parse("https://t.me/WERTYKgame")))
                } catch (e: Exception) {
                    Toast.makeText(this@MainActivity,
                        "Telegram не установлен", Toast.LENGTH_SHORT).show()
                }
            }
        }
        val footer = TextView(this).apply {
            text = "WERTYK • @WERTYKgame"
            textSize = 14f
            setPadding(0, 30, 0, 0)
        }

        listOf(title, btnPerm, swFps, swSnow, swStretch, btnStart, btnStop,
               btnCopyTg, btnOpenTg, footer).forEach { ll.addView(it) }
        setContentView(ll)
    }
}
