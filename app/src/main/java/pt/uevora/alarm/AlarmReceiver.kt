package pt.uevora.alarm

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat

// é executado automaticamente pelo android, broadcast
class AlarmReceiver : BroadcastReceiver() {
    @SuppressLint("MissingPermission", "FullScreenIntentPolicy")
    override fun onReceive(context: Context, intent: Intent) {
        // extrai o id do alarme da app
        val alarmId = intent.getIntExtra("ALARM_ID", -1)

        // se o alarme existir, abre a página de parar o alarme e força a abrir
        if (alarmId != -1) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channelId = "alarm_channel"

            // android >8 notificações precisam de um canal
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    channelId,
                    "Alarms",
                    NotificationManager.IMPORTANCE_HIGH // alta para poder ficar por cima
                ).apply {
                    description = "Canal para as notificaçõees"
                    // tanto faz os alertas, só usamos a notificação para a janela
                    setSound(null, null)
                    enableVibration(false)
                }
                notificationManager.createNotificationChannel(channel)
            }

            val activityIntent = Intent(context, AlarmTriggerActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("ALARM_ID", alarmId)
            }

            // usamos full screen intent para garantir que o alarme apareça mesmo com o ecrã bloqueado
            val pendingIntent = PendingIntent.getActivity(
                context,
                alarmId,
                activityIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val notification = NotificationCompat.Builder(context, channelId)
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle("Alarm")
                .setContentText("Wake up!")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setFullScreenIntent(pendingIntent, true)
                .setAutoCancel(true)
                .build()

            notificationManager.notify(alarmId, notification)

            // não deve ser necessário já que temos a setFullScreenIntent mas para garantir fazemos à forma antiga
            try {
                context.startActivity(activityIntent)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
