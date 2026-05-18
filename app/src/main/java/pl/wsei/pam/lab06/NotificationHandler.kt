package pl.wsei.pam.lab06

import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import pl.wsei.pam.lab01.R

// Klasa odpowiedzialna za wysyłanie powiadomień natychmiastowych
class NotificationHandler(private val context: Context) {
    private val notificationManager =
        context.getSystemService(NotificationManager::class.java)

    fun showSimpleNotification() {
        val notification = NotificationCompat.Builder(context, channelID)
            .setContentTitle("Proste powiadomienie")
            .setContentText("Tekst powiadomienia z Lab06")
            .setSmallIcon(R.mipmap.ic_launcher)
            .setPriority(NotificationManager.IMPORTANCE_HIGH)
            .setAutoCancel(true)
            .build()
        notificationManager.notify(notificationID, notification)
    }
}