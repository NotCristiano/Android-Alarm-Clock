package pt.uevora.alarm

import android.icu.util.Calendar
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddAlarmScreen(onNavigateBack: () -> Unit) {
    val currentTime = Calendar.getInstance()
    val timePickerState = rememberTimePickerState(
        initialHour = currentTime.get(Calendar.HOUR_OF_DAY),
        initialMinute = currentTime.get(Calendar.MINUTE),
        is24Hour = true
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(text = "Create an alarm", style = MaterialTheme.typography.titleLarge)
        }

        /*Spacer(modifier = Modifier.height(24.dp))

        TextField(
            state = rememberTextFieldState(initialText = ""),
            lineLimits = TextFieldLineLimits.SingleLine,
            placeholder = { Text("Wake Up") },
            label = { Text("Alarm Name") },
            modifier = Modifier.fillMaxWidth()
        )*/

        Spacer(modifier = Modifier.height(24.dp))

        TimePicker(
            state = timePickerState,
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {},
            modifier = Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp)
        ) {
            Text("Confirm")
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

// TODO:
//  Generics: Alarm Label, Time Select, Days of Week, Math? If yes How Hard, Vibrate?, Number of Snoozes, Snooze Duration, Check if Awake
//  Media: Tone (Spotify), Volume, Gradually Increase Volume

@Preview(showBackground = true)
@Composable
fun AddAlarmScreenPreview() {
    AddAlarmScreen(onNavigateBack = {})
}

