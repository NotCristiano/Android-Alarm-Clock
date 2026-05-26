package pt.uevora.alarm

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.icu.util.Calendar
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch
import pt.uevora.alarm.ui.theme.AlarmTheme

class MainActivity : ComponentActivity() {
    // pedimos permissão de notificação
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // request de permissões só iniciou no android 13
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // verifica se já tem a permissão
            if (ContextCompat.checkSelfPermission(
                    this, Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        setContent {
            AlarmTheme {
                AlarmAppNavigation()
            }
        }
    }
}

@SuppressLint("ConfigurationScreenWidthHeight")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmMainContent(
    alarmList: List<AlarmEntity>,
    onToggleAlarm: (AlarmEntity, Boolean) -> Unit,
    onAddAlarm: (Int, Int) -> Unit,
    onAlarmClick: (AlarmEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    // guarda posição do scroll e animações assincronas
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()

    // se o sheet de fazer alarmes está visivel ou não
    var showAddAlarmSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // como temos o botão flutuante precisamos do scaffold
    Scaffold(
        modifier = modifier.fillMaxSize(), floatingActionButtonPosition = FabPosition.Center,
        // botão de add
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddAlarmSheet = true },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                shape = CircleShape
            ) {
                Icon(
                    imageVector = Icons.Filled.Add, contentDescription = "Add Alarm"
                )
            }
        }) { innerPadding ->
        // para a lista de alarmes e o loop que busca esses alarmes
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(scrollState)
        ) {
            alarmList.forEach { alarm ->
                AlarmCard(alarm = alarm, onCheckedChange = { isChecked ->
                    onToggleAlarm(alarm, isChecked)
                }, onClick = { onAlarmClick(alarm) })
            }

        }
    }

    // logica do sheet
    if (showAddAlarmSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAddAlarmSheet = false },
            sheetState = sheetState,
            dragHandle = null
        ) {
            AddAlarmScreen(onNavigateBack = {
                scope.launch {
                    sheetState.hide()
                    showAddAlarmSheet = false
                }
            }, onConfirm = { hour, minute ->
                onAddAlarm(hour, minute)
                scope.launch {
                    sheetState.hide()
                    showAddAlarmSheet = false
                }
            })
        }
    }
}

@SuppressLint("DefaultLocale")
@Composable
fun AlarmCard(alarm: AlarmEntity, onCheckedChange: (Boolean) -> Unit, onClick: () -> Unit) {
    // formata a hora para ficar bonito
    val formatedTime = String.format("%02d:%02d", alarm.hour, alarm.minute)

    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .alpha(if (alarm.isEnabled) 1f else 0.5f)
    ) {
        // estrutura do card
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                if (alarm.label.isNotBlank()) {
                    Text(
                        text = alarm.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Text(
                    text = formatedTime, style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = parseDaysOfWeek(alarm),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }

            Switch(
                checked = alarm.isEnabled, onCheckedChange = onCheckedChange
            )
        }
    }
}

fun parseDaysOfWeek(alarm: AlarmEntity): String {
    // se não tem dias vamos se é hoje ou amanhã
    if (alarm.daysOfWeek.isEmpty()) {
        val currentTime = Calendar.getInstance()
        val currentHour = currentTime.get(Calendar.HOUR_OF_DAY)
        val currentMinute = currentTime.get(Calendar.MINUTE)

        val isPast = when {
            alarm.hour < currentHour -> true
            alarm.hour == currentHour -> alarm.minute <= currentMinute
            else -> false
        }
        return if (isPast) "Tomorrow" else "Today"
    }

    // se tem dias separamos numa lista
    val days =
        alarm.daysOfWeek.split(" ").filter { it.isNotEmpty() }.mapNotNull { it.toIntOrNull() }
            .sorted()

    return when {
        days.isEmpty() -> ""
        days.size == 7 -> "Daily" // todos os dias
        days == listOf(2, 3, 4, 5, 6) -> "Weekdays" // dias da semana
        days == listOf(1, 7) -> "Weekends" // dias do fim de semana
        else -> {
            // correlaciona 1, 2, 3 etc para o respetivo dia e coloca no card
            val dayNames = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
            days.joinToString(", ") { dayNames.getOrElse(it - 1) { "?" } }
        }
    }
}

@Composable
fun AlarmAppNavigation() {
    val navController = rememberNavController()
    // Cria/grab a lista de alarmes e atualiza
    val alarmViewModel: AlarmViewModel = viewModel()
    val alarmList by alarmViewModel.alarms.collectAsState()

    // estas são as rotas do navigate, config de alarme e main screen, default é main screen
    NavHost(navController = navController, startDestination = "main_screen") {
        composable("main_screen") {
            AlarmMainContent(
                alarmList = alarmList,
                onToggleAlarm = { alarm, isEnabled ->
                    alarmViewModel.toggleAlarm(
                        alarm,
                        isEnabled
                    )
                },
                onAddAlarm = { hour, minute -> alarmViewModel.addAlarm(hour, minute) },
                onAlarmClick = { alarm ->
                    navController.navigate("config_screen/${alarm.id}")
                })
        }
        composable("config_screen/{alarmId}") { backStackEntry ->
            val alarmId = backStackEntry.arguments?.getString("alarmId")?.toIntOrNull()
            val alarm = alarmList.find { it.id == alarmId }
            if (alarm != null) {
                ConfigAlarmScreen(
                    alarm = alarm,
                    onNavigateBack = { navController.popBackStack() },
                    onConfirm = { updatedAlarm ->
                        alarmViewModel.updateAlarm(updatedAlarm)
                        navController.popBackStack()
                    })
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    AlarmTheme {
        AlarmMainContent(
            alarmList = listOf(
            AlarmEntity(id = 1, hour = 8, minute = 0, isEnabled = true, daysOfWeek = "1 2 4"),
            AlarmEntity(id = 2, hour = 9, minute = 30, isEnabled = false, label = "Feed Cat")
        ), onToggleAlarm = { _, _ -> }, onAddAlarm = { _, _ -> }, onAlarmClick = {})
    }
}
