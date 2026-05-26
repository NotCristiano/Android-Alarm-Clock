package pt.uevora.alarm

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.Application
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.icu.util.Calendar
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AlarmViewModel(application: Application) : AndroidViewModel(application) {
    private val alarmDao = AlarmDatabase.getDatabase(application).alarmDao()

    // listamos todos os alarmes e atualiza o UI automaticamente (stateIn)
    val alarms: StateFlow<List<AlarmEntity>> = alarmDao.getAllAlarms().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // coisas 'CRUD'
    fun addAlarm(hour: Int, minute: Int) {
        viewModelScope.launch {
            val newAlarm = AlarmEntity(hour = hour, minute = minute)
            val id = alarmDao.insertAlarm(newAlarm)
            val alarmWithId = newAlarm.copy(id = id.toInt())
            if (alarmWithId.isEnabled) {
                scheduleAlarm(alarmWithId)
            }
        }
    }

    fun toggleAlarm(alarm: AlarmEntity, isEnabled: Boolean) {
        viewModelScope.launch {
            val updatedAlarm = alarm.copy(isEnabled = isEnabled)
            alarmDao.updateAlarm(updatedAlarm)
            if (isEnabled) {
                scheduleAlarm(updatedAlarm)
            } else {
                cancelAlarm(updatedAlarm)
            }
        }
    }

    fun updateAlarm(alarm: AlarmEntity) {
        viewModelScope.launch {
            alarmDao.updateAlarm(alarm)
            if (alarm.isEnabled) {
                scheduleAlarm(alarm)
            } else {
                cancelAlarm(alarm)
            }
        }
    }

    @SuppressLint("ScheduleExactAlarm")
    private fun scheduleAlarm(alarm: AlarmEntity) {
        // intent, ou seja a intenção de criar o alarme
        val alarmManager =
            getApplication<Application>().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(getApplication(), AlarmReceiver::class.java).apply {
            putExtra("ALARM_ID", alarm.id)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            getApplication(),
            alarm.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // lógica dos dias do alarme
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, alarm.hour)
            set(Calendar.MINUTE, alarm.minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)

            // convertemos a string "1 2 3" numa lista [1, 2, 3]
            val selectedDays = if (alarm.daysOfWeek.isNotEmpty()) {
                alarm.daysOfWeek.split(" ").mapNotNull { it.toIntOrNull() }
            } else {
                emptyList()
            }

            if (selectedDays.isEmpty()) {
                // sem dias especificos é a próxima instancia
                // se passar da hora do dia atual adiciona 1 dia e fica
                if (timeInMillis <= System.currentTimeMillis()) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
            } else {
                while (
                    // se já passou o tempo passa para o próximo dia
                    timeInMillis <= System.currentTimeMillis() ||
                    // se não for um dos dias selecionados pulamos um dia
                    !selectedDays.contains(get(Calendar.DAY_OF_WEEK))
                    // get Calendar dá logo parse na estrutura da lista para os dias da semana
                ) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
            }
        }

        // faz com que o dispositivo ainda conte mesmo em idle
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent
                )
            } else {
                // Fallback para alarme não exato se a permissão não estiver concedida
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent
                )
            }
        } else {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent
            )
        }
    }

    // criamos um intent com o mesmo ID e descartamos para cancelar
    private fun cancelAlarm(alarm: AlarmEntity) {
        val alarmManager =
            getApplication<Application>().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(getApplication(), AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            getApplication(),
            alarm.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }
}
