package com.kartik.janvi

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.BatteryManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.Button
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import java.util.Locale

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {
    private lateinit var txtStatus: TextView
    private lateinit var btnMic: Button
    private lateinit var tts: TextToSpeech
    private val appsMap = mapOf(
        "whatsapp" to "com.whatsapp", "instagram" to "com.instagram.android",
        "youtube" to "com.google.android.youtube", "capcut" to "com.lemon.lvoverseas"
    )
    private val micPerm = registerForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) startListening() else speakAndShow("Mic permission chahiye.")
    }
    private val speechLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
        val spoken = res.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()?.trim().orEmpty()
        if (res.resultCode == RESULT_OK && spoken.isNotEmpty()) handleCommand(spoken) else speakAndShow("Kuch sunai nahi diya.")
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        txtStatus = findViewById(R.id.txtStatus); btnMic = findViewById(R.id.btnMic)
        tts = TextToSpeech(this, this)
        btnMic.setOnClickListener {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) startListening()
            else micPerm.launch(Manifest.permission.RECORD_AUDIO)
        }
    }
    override fun onInit(status: Int) { if (status == TextToSpeech.SUCCESS) tts.language = Locale("hi", "IN") }
    private fun startListening() {
        txtStatus.text = "Sun rahi hoon..."
        speechLauncher.launch(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Bolo...")
        })
    }
    private fun handleCommand(text: String) {
        val t = text.lowercase()
        if (t.contains("battery") || t.contains("बैटरी")) {
            val pct = (getSystemService(BATTERY_SERVICE) as BatteryManager).getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
            speakAndShow("Battery $pct percent hai."); return
        }
        for ((name, pkg) in appsMap) {
            if (t.contains(name)) {
                val launch = packageManager.getLaunchIntentForPackage(pkg)
                if (launch != null) { speakAndShow("$name khol rahi hoon."); startActivity(launch) }
                else speakAndShow("$name install nahi mila.")
                return
            }
        }
        speakAndShow("Aapne kaha: $text")
    }
    private fun speakAndShow(msg: String) { txtStatus.text = msg; tts.speak(msg, TextToSpeech.QUEUE_FLUSH, null, "janvi_tts") }
    override fun onDestroy() { tts.stop(); tts.shutdown(); super.onDestroy() }
}
