package pt.uevora.alarm

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.maxLength
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfigAlarmScreen(alarm: AlarmEntity) {
    // What to have:
    // Top part the clock that can be clickable and changeable
    // General Area:
    // label name
    // days of week to activate (ie string: "1 4 5 6 7")
    // Math? If yes Difficulty
    // Feedback Area:
    // Sound Lvl
    // Vibrate Lvl
    // Media sound

    val timePickerState = rememberTimePickerState(
        initialHour = alarm.hour,
        initialMinute = alarm.minute,
        is24Hour = true
    )

    val days = listOf("M", "T", "W", "T", "F", "S", "S")

    var selectedDays by remember {
        mutableStateOf(
            alarm.daysOfWeek.split(" ")
                .filter { it.isNotBlank() }
                .mapNotNull { it.toIntOrNull() }
                .toSet()
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        // Label
        OutlinedTextField(
            state = rememberTextFieldState(initialText = alarm.label),
            label = { Text("Alarm Name") },
            modifier = Modifier.fillMaxWidth(),
            lineLimits = TextFieldLineLimits.SingleLine,
            inputTransformation = InputTransformation.maxLength(20)

        )

        // Clock and DaysofWeek
        TimeInput(
            state = timePickerState,
            modifier = Modifier.scale(0.8f)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            days.forEachIndexed { index, day ->
                val dayNumber = index + 1
                val isSelected = selectedDays.contains(dayNumber)
                Button(
                    onClick = {
                        selectedDays = if (isSelected) {
                            selectedDays - dayNumber
                        } else {
                            selectedDays + dayNumber
                        }
                    },
                    modifier = Modifier.size(42.dp),
                    shape = CircleShape,
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                ) {
                    Text(day)
                }
            }
        }

        // math, yes or no, if yes difficulty
        Row {
        }

        // Feedback area, sound, vibrat, media sound
        Row {
        }

    }
}


@Preview(showBackground = true)
@Composable
fun ConfigAlarmScreenPreview() {
    ConfigAlarmScreen(
        alarm = AlarmEntity(
            label = "Wake Up",
            hour = 8,
            minute = 30,
            daysOfWeek = "1 2 3 4 5"
        )
    )
}