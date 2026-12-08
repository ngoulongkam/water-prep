package com.example.water_prep.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.water_prep.logic.WaterPrepResult
import com.example.water_prep.logic.format2
import com.example.water_prep.reminder.Reminder
import com.example.water_prep.reminder.ReminderScheduler
import java.time.Instant
import java.time.format.DateTimeFormatter
import java.util.Locale

private val reminderFormat: DateTimeFormatter =
    DateTimeFormatter.ofPattern("EEE d MMM, HH:mm", Locale.UK).withZone(ReminderScheduler.LONDON)

@Composable
fun MainScreen(vm: MainViewModel, modifier: Modifier = Modifier) {
    val reminders by vm.reminders.collectAsState()
    var confirmClear by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted -> if (granted) vm.scheduleReminders() else vm.onNotificationPermissionDenied() }

    Column(
        modifier = modifier.verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Water Prep", style = MaterialTheme.typography.headlineMedium)

        NumberField("Width (cm)", "33 cm", vm.width, vm::onWidthChange)
        NumberField("Length (cm)", "48 cm", vm.length, vm::onLengthChange)
        NumberField("Height (cm)", "8 cm", vm.height, vm::onHeightChange)
        vm.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(
            onClick = {
                focusManager.clearFocus() // dismisses the keyboard
                vm.calculate()
            },
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Calculate") }

        vm.result?.let { r ->
            ResultsCard(r)
            if (!vm.resultIsCurrent) {
                Text(
                    "Press Calculate to update the results before setting reminders.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            } else Button(
                onClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        vm.scheduleReminders()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) { Text("I've added Day 1 – remind me") }
            vm.reminderMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        }

        HorizontalDivider()
        RemindersSection(reminders, onClear = { confirmClear = true })
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Clear all reminders?") },
            text = { Text("The scheduled Day 2 and Day 3 reminders will be cancelled.") },
            confirmButton = {
                TextButton(onClick = { vm.clearReminders(); confirmClear = false }) { Text("Clear") }
            },
            dismissButton = { TextButton(onClick = { confirmClear = false }) { Text("Keep") } },
        )
    }
}

@Composable
private fun NumberField(label: String, hint: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        supportingText = { Text("Hint: $hint") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun ResultsCard(r: WaterPrepResult) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            ResultRow("Gallons", r.gallons.format2())
            ResultRow("Litres", r.litres.format2())
            HorizontalDivider()
            ResultRow("Biological Enhancer – Day 1", "${r.dayOneMl.format2()} ml")
            ResultRow("Biological Enhancer – Day 2", "${r.dayTwoMl.format2()} ml")
            ResultRow("Biological Enhancer – Day 3", "${r.dayThreeMl.format2()} ml")
            ResultRow("Water Conditioner", "${r.conditionerMl.format2()} ml")
        }
    }
}

@Composable
private fun ResultRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label)
        Text(value, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun RemindersSection(reminders: List<Reminder>, onClear: () -> Unit) {
    Text("Scheduled reminders", style = MaterialTheme.typography.titleLarge)
    if (reminders.isEmpty()) {
        Text("No reminders set")
    } else {
        reminders.forEach { r ->
            ResultRow(
                "${r.label} – ${reminderFormat.format(Instant.ofEpochMilli(r.fireAtMillis))}",
                "${r.doseMl.format2()} ml",
            )
        }
        OutlinedButton(onClick = onClear, modifier = Modifier.fillMaxWidth()) {
            Text("Clear all reminders")
        }
    }
}
