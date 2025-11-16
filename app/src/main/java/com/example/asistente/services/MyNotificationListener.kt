package com.example.asistente.services

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class MyNotificationListener : NotificationListenerService() {

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        // Aquí detectarás cuando llegue un WhatsApp
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        // Aquí si quieres detectar cuando borren una notificación
    }
}
