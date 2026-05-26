package pt.uevora.alarm

import android.annotation.SuppressLint
import android.app.KeyguardManager
import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import pt.uevora.alarm.ui.theme.AlarmTheme
import androidx.core.net.toUri

class AlarmTriggerActivity : ComponentActivity() {
    private var mediaPlayer: MediaPlayer? = null
    private var vibrator: Vibrator? = null

    @SuppressLint("ServiceCast")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // garantimos que a janela apareça mesmo com o ecrã bloqueado
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1)
        {
            // se o android for >8.1 usamos as devidas configs
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            val keyguardManager = getSystemService(KEYGUARD_SERVICE) as KeyguardManager
            keyguardManager.requestDismissKeyguard(this, null)
        } else {
            // se o android for <8.1 usamos as flags necessárias
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or WindowManager.LayoutParams.FLAG_ALLOW_LOCK_WHILE_SCREEN_ON or WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }

        val alarmId = intent.getIntExtra("ALARM_ID", -1)
        startAlarm(alarmId)

        setContent {
            AlarmTheme {
                AlarmTriggerScreen(
                    onDismiss = {
                        stopAlarm()
                        finish()
                    })
            }
        }
    }

    private fun startAlarm(alarmId: Int) {
        if (alarmId == -1) return

        // criamos uma corrotina para aceder à BD
        lifecycleScope.launch {
            val db = AlarmDatabase.getDatabase(applicationContext)
            val alarm = db.alarmDao().getAlarmById(alarmId) ?: return@launch // se não for encontrado retorna

            // não existe seletor de música, portanto vai sempre dar default para o default do android, no futuro quando houver escolha já está pronto
            val ringtoneUri = if (alarm.ringtoneUri.isEmpty()) {
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            } else {
                alarm.ringtoneUri.toUri()
            }

            try {
                mediaPlayer = MediaPlayer().apply {
                    setDataSource(applicationContext, ringtoneUri)
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    isLooping = true // continua a tocar

                    val volume = alarm.soundLevel / 100f
                    setVolume(volume, volume)

                    // carrega e começa o som
                    prepare()
                    start()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

            // se ativou vibração vamos à lógica
            if (alarm.vibrateLevel > 0) {
                // vibração mudou a partir do android 12 por isso temos 2 lógicas
                vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val vibratorManager = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                    vibratorManager.defaultVibrator
                } else {
                    @Suppress("DEPRECATION")
                    getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                }

                // regra de 3 simples, passa de base 100 para base 255
                val intensity = (alarm.vibrateLevel * 255 / 100).coerceIn(1, 255)

                // a partir do android 8 foi implementado controlo de força
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val timings = longArrayOf(0, 500, 500)
                    val amplitudes = intArrayOf(0, intensity, 0)
                    // vibra 500ms, pausa 500ms, e repete
                    vibrator?.vibrate(VibrationEffect.createWaveform(timings, amplitudes, 0))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(longArrayOf(0, 500, 500), 0)
                }
            }
        }
    }

    // para música, tira da ram e para vibração
    private fun stopAlarm() {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
        
        vibrator?.cancel()
        vibrator = null
    }

    override fun onDestroy() {
        super.onDestroy()
        stopAlarm()
    }
}

// parte visual simples
@Composable
fun AlarmTriggerScreen(onDismiss: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "WAKIE WAKIE!", style = MaterialTheme.typography.displayLarge
            )
            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = onDismiss, modifier = Modifier.padding(16.dp)
            ) {
                Text("I'M AWAKE!")
            }
        }
    }

}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun AlarmTriggerScreenPreview() {
    AlarmTheme {
        AlarmTriggerScreen { }
    }
}
