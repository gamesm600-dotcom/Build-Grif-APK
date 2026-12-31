
package com.example.grif

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.Button
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var tts: TextToSpeech
    private lateinit var statusText: TextView

    private val voiceLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
        val spoken = matches?.firstOrNull()?.lowercase(Locale.ROOT) ?: return@registerForActivityResult
        handleCommand(spoken)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tts = TextToSpeech(this, this)
        statusText = findViewById(R.id.statusText)

        findViewById<Button>(R.id.btnListen).setOnClickListener { startVoiceInput() }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts.language = Locale("ar")
        }
    }

    private fun startVoiceInput() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "قول أمرك لـ جريف...")
        }
        voiceLauncher.launch(intent)
    }

    private fun handleCommand(cmd: String) {
        statusText.text = "الأمر: $cmd"
        when {
            cmd.contains("youtube") || cmd.contains("يوتيوب") -> {
                openPackageOrUri("com.google.android.youtube", "https://www.youtube.com")
                speak("بفتح يوتيوب")
            }
            cmd.contains("spotify") || cmd.contains("سبوتيفاي") -> {
                openPackageOrUri("com.spotify.music", "https://open.spotify.com")
                speak("بفتح سبوتيفاي")
            }
            cmd.contains("open call") || cmd.contains("مكالم") || cmd.contains("اتصال") -> {
                startActivity(Intent(Intent.ACTION_DIAL))
                speak("بفتح واجهة الاتصال")
            }
            else -> speak("مش فاهم الأمر ده لسه")
        }
    }

    private fun openPackageOrUri(pkg: String, fallbackUrl: String) {
        val launchIntent = packageManager.getLaunchIntentForPackage(pkg)
        if (launchIntent != null) {
            startActivity(launchIntent)
        } else {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(fallbackUrl)))
        }
    }

    private fun speak(text: String) {
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "grif_utt")
    }

    override fun onDestroy() {
        tts.stop()
        tts.shutdown()
        super.onDestroy()
    }
}
