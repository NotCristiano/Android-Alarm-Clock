package pt.uevora.alarm

import androidx.room.Entity
import androidx.room.PrimaryKey

// nem todos os campos estão a ser usados, fica para o futuro
@Entity(tableName = "alarms")
data class AlarmEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val hour: Int,
    val minute: Int,
    val isEnabled: Boolean = true,
    val label: String = "New Alarm",
    val hasMath: Boolean = false,
    val levelMath: Int = 0,
    val vibrateLevel: Int = 65,
    val soundLevel: Int = 65,
    val canSnooze: Boolean = true,
    val timeSnooze: Int = 10,
    val checkAwake: Boolean = false,
    val daysOfWeek: String = "",
    val ringtoneUri: String = ""
)