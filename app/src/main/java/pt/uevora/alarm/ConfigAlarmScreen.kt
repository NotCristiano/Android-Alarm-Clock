package pt.uevora.alarm

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.maxLength
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TimeInput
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
import pt.uevora.alarm.ui.theme.AlarmTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfigAlarmScreen(
    alarm: AlarmEntity,
    onNavigateBack: () -> Unit,
    onConfirm: (AlarmEntity) -> Unit
) {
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

    // lembrar da hora escolhida
    val timePickerState = rememberTimePickerState(
        initialHour = alarm.hour, initialMinute = alarm.minute, is24Hour = true
    )

    val days = listOf("S", "M", "T", "W", "T", "F", "S")

    // para facilitar o loop fazemos uma lista invés da string
    var selectedDays by remember {
        mutableStateOf(alarm.daysOfWeek.split(" ").filter { it.isNotBlank() }
            .mapNotNull { it.toIntOrNull() }.toSet())
    }

    // para lembrar do soundLvl e do vibrationLvl
    var soundLevel by remember { mutableFloatStateOf(alarm.soundLevel.toFloat()) }
    var vibrationLevel by remember { mutableFloatStateOf(alarm.vibrateLevel.toFloat()) }

    // lembrar do nome
    val labelState = rememberTextFieldState(initialText = alarm.label)

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // Label, aqui mudamos o nome do alarme, limitado a 20 char
            OutlinedTextField(
                state = labelState,
                label = { Text("Alarm Name") },
                modifier = Modifier.fillMaxWidth(),
                lineLimits = TextFieldLineLimits.SingleLine,
                inputTransformation = InputTransformation.maxLength(20)

            )

            // Clock and DaysofWeek, relógio mais simples
            TimeInput(
                state = timePickerState, modifier = Modifier.scale(0.8f)
            )

            Row(
                modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // loop que faz um botão para cada dia da semana
                days.forEachIndexed { index, day ->
                    val dayNumber = index + 1
                    val isSelected = selectedDays.contains(dayNumber)
                    Button(
                        // lógica se selecionar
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

            // math, yes or no, if yes difficulty, para o futuro
            // Row {}

            // Feedback area, sound, vibrate
            // aqui são os dois slides para o som e vibração
            Column(
                modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Sound Level: ${soundLevel.toInt()}%",
                    style = MaterialTheme.typography.labelLarge
                )
                Slider(
                    value = soundLevel,
                    onValueChange = { soundLevel = it },
                    valueRange = 0f..100f,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Vibration Level: ${vibrationLevel.toInt()}%",
                    style = MaterialTheme.typography.labelLarge
                )
                Slider(
                    value = vibrationLevel,
                    onValueChange = { vibrationLevel = it },
                    valueRange = 0f..100f,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // botões de concluir e cancelar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedButton(
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateBack
                ) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = null,
                        modifier = Modifier.size(ButtonDefaults.IconSize)
                    )
                    Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                    Text("Cancel")
                }

                Button(
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onConfirm(
                            alarm.copy(
                                label = labelState.text.toString(),
                                hour = timePickerState.hour,
                                minute = timePickerState.minute,
                                daysOfWeek = selectedDays.sorted().joinToString(" "),
                                soundLevel = soundLevel.toInt(),
                                vibrateLevel = vibrationLevel.toInt()
                            )
                        )
                    },
                ) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(ButtonDefaults.IconSize)
                    )
                    Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                    Text("Confirm")
                }
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun ConfigAlarmScreenPreview() {
    AlarmTheme {
        ConfigAlarmScreen(
            alarm = AlarmEntity(
                label = "Wake Up",
                hour = 8,
                minute = 30,
                daysOfWeek = "1 2 3 4 5",
                soundLevel = 40,
                vibrateLevel = 65
            ),
            onNavigateBack = {},
            onConfirm = {}
        )
    }
}

