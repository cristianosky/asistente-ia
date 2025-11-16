package com.example.asistente

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat

class VoiceCommandActivity : AppCompatActivity() {

    private var speech: SpeechRecognizer? = null
    private val handler = Handler(Looper.getMainLooper())
    private val TAG = "VoiceCmd"

    private val permisoLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) iniciarEscucha()
        else Log.w(TAG, "Permiso RECORD_AUDIO denegado")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Pedir permiso si no está dado
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED) {
            permisoLauncher.launch(Manifest.permission.RECORD_AUDIO)
        } else {
            iniciarEscucha()
        }
    }

    private fun iniciarEscucha() {
        if (speech == null) {
            speech = SpeechRecognizer.createSpeechRecognizer(this)
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-CO") // ajustá si querés otro
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
        }

        speech?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                Log.d(TAG, "Listo para hablar")
            }

            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {
                Log.d(TAG, "RMS: $rmsdB")
            }
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onPartialResults(partialResults: Bundle?) {
                // opcional: ver resultados parciales
            }

            override fun onResults(results: Bundle?) {
                val texto = results
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull() ?: ""
                Log.d(TAG, "Resultado: $texto")
                procesarComando(texto)
                // Reiniciar escucha rápido
                reiniciarEscuchaConDelay(250)
            }

            override fun onError(error: Int) {
                Log.w(TAG, "Error reconocimiento: $error")
                // Reiniciar escucha con pequeño delay
                reiniciarEscuchaConDelay(400)
            }

            override fun onEndOfSpeech() {
                // Reiniciar para mantener escucha continua
                reiniciarEscuchaConDelay(150)
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        // startListening al final
        speech?.startListening(intent)
    }

    private fun reiniciarEscuchaConDelay(ms: Long) {
        handler.removeCallbacksAndMessages(null)
        handler.postDelayed({
            try {
                speech?.cancel()
                speech?.startListening(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-CO")
                })
            } catch (e: Exception) {
                Log.e(TAG, "No se pudo reiniciar escucha: ${e.message}")
            }
        }, ms)
    }

    private fun procesarComando(texto: String) {
        val t = texto.lowercase().trim()
        if (!t.startsWith("ia")) {
            Log.d(TAG, "No es comando IA")
            return
        }

        // Normalizar: quitar comas innecesarias
        val limpio = t.replace(Regex("[,]"), " ")

        // Intentamos varios patrones
        // Patrón 1: "ia envíale un whatsapp a <contacto> dile que <mensaje>"
        val regex1 = Regex("ia\\s+.*whatsap?p?\\s+a\\s+([\\w\\sÁÉÍÓÚáéíóúñÑ]+)\\s+(dile que|di que|:)?\\s*(.*)", RegexOption.IGNORE_CASE)
        val m1 = regex1.find(limpio)
        if (m1 != null) {
            val contacto = m1.groupValues[1].trim()
            val mensaje = m1.groupValues.getOrNull(3)?.trim() ?: ""
            Log.d(TAG, "Comando detectado -> contacto: $contacto | mensaje: $mensaje")
            lanzarAccion(contacto, mensaje)
            return
        }

        // Patrón 2: "ia envia whatsapp a x mensaje..."
        val regex2 = Regex("ia\\s+.*envia(r|le)?\\s+whatsap?p?\\s+a\\s+([\\w\\sÁÉÍÓÚáéíóúñÑ]+)\\s*(.*)", RegexOption.IGNORE_CASE)
        val m2 = regex2.find(limpio)
        if (m2 != null) {
            val contacto = m2.groupValues[2].trim()
            val mensaje = m2.groupValues.getOrNull(3)?.trim() ?: ""
            Log.d(TAG, "Comando detectado -> contacto: $contacto | mensaje: $mensaje")
            lanzarAccion(contacto, mensaje)
            return
        }

        Log.d(TAG, "No coincidió ningún patrón")
    }

    // Aquí llamamos a la parte que realizará la acción.
    // Por ahora lanzamos una Activity o Service; lo definimos después.
    private fun lanzarAccion(contacto: String, mensaje: String) {
        Log.d(TAG, "Lanzando acción hacia: $contacto con mensaje: $mensaje")
        // Ejemplo: mandar broadcast o iniciar activity/servicio que procese el envío.
        // Intent para manejarlo:
        val i = Intent("com.example.asistente.ACTION_SEND_WHATSAPP").apply {
            putExtra("contacto", contacto)
            putExtra("mensaje", mensaje)
        }
        sendBroadcast(i)
    }

    override fun onDestroy() {
        speech?.destroy()
        speech = null
        super.onDestroy()
    }
}
