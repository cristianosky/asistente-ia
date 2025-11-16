package com.example.asistente.services
import android.content.Intent

import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.accessibilityservice.AccessibilityService

class MyAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        Log.d("MyAccessibilityService", "🔥 Servicio iniciado")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        if (event.packageName != "com.whatsapp") return
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED &&
            event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return

        val rootNode = rootInActiveWindow ?: return

        // Buscar mensajes nuevos
        val mensajes = findMessages(rootNode)

        for (msg in mensajes) {
            Log.d("IA", "📩 Mensaje detectado: $msg")

            if (msg.lowercase().startsWith("ia ")) {
                procesarComandoIA(msg)
            }
        }
    }

    private fun findMessages(node: AccessibilityNodeInfo): List<String> {
        val lista = mutableListOf<String>()

        if (node.className == "android.widget.TextView" && node.text != null) {
            lista.add(node.text.toString())
        }

        for (i in 0 until node.childCount) {
            val hijo = node.getChild(i) ?: continue
            lista.addAll(findMessages(hijo))
        }

        return lista
    }

    private fun procesarComandoIA(texto: String) {
        Log.d("IA", "🎤 Comando recibido: $texto")

        // Ejemplo: "IA enviale un whatsapp a Juan diciendo hola perro"

        val regex = Regex(
            """ia\s+enviale\s+un\s+whatsapp\s+a\s+([a-zA-Z0-9ÁÉÍÓÚáéíóúñÑ ]+)\s+diciendo\s+(.+)""",
            RegexOption.IGNORE_CASE
        )

        val match = regex.find(texto)
        if (match == null) {
            Log.d("IA", "❌ No coincide con el patrón del comando")
            return
        }

        val nombre = match.groupValues[1].trim()
        val mensaje = match.groupValues[2].trim()

        Log.d("IA", "👤 Contacto: $nombre")
        Log.d("IA", "💬 Mensaje: $mensaje")

        enviarWhatsapp(nombre, mensaje)
    }

    private fun enviarWhatsapp(nombre: String, mensaje: String) {
        Log.d("IA", "📲 Lanzando WhatsApp para enviar mensaje...")

        try {
            val intent = packageManager.getLaunchIntentForPackage("com.whatsapp")
            intent?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)

            // aquí luego automatizamos escribir el mensaje
            // y darle enviar (ese será el paso 5)

        } catch (e: Exception) {
            Log.e("IA", "❌ Error lanzando WhatsApp: ${e.message}")
        }
    }

    override fun onInterrupt() {
        // No necesitas poner nada aquí
    }
}
