package com.example.pilltaken

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.room.Room
import com.example.pilltaken.ui.theme.PillTakenTheme
import java.time.DayOfWeek
import java.time.LocalDate
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "medication_db"
        )
            .fallbackToDestructiveMigration()
            .build()

        val dao = db.medicationDao()
        val factory = MedicationViewModelFactory(dao)
        setContent {
            val viewModel: MedicationViewModel = viewModel(factory = factory)
            PillTakenTheme {
                Scaffold( modifier = Modifier.fillMaxSize() ) { innerPadding ->
                    MedicationScreen(
                        medications = viewModel.medications,
                        onAddMedication = { viewModel.addMedication(it) },
                        onDeleteMedication = {viewModel.deleteMedication(it)},
                        onMarkTaken = { viewModel.markTaken(it) },
                        onUndo = { viewModel.undo(it) },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicationScreen(
    medications: List<Medication>,
    onAddMedication: (Medication) -> Unit,
    onDeleteMedication: (Medication) -> Unit,
    onMarkTaken: (Medication) -> Unit,
    onUndo: (Medication) -> Unit,
    modifier: Modifier = Modifier
) {
    var showSheet by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(30.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Medication Tracker",
            style = MaterialTheme.typography.headlineLarge
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(5.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            medications.forEach { pill ->
                MedicationItem(
                    medication = pill,
                    onMarkTaken = { onMarkTaken(pill) },
                    onDeleteMedication = { onDeleteMedication(pill) },
                    onUndo = { onUndo(pill) }
                )
            }

            IconButton(onClick = { showSheet = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add medication")
            }

            if (showSheet) {
                ModalBottomSheet(
                    onDismissRequest = { showSheet = false }
                ) {
                    AddMedicationSheet(
                        onClose = { showSheet = false },
                        onAddMedication = { newMedication ->
                            onAddMedication(newMedication)
                        }
                    )
                }
            }
        }
    }
}


@Composable
fun MedicationItem(
    medication: Medication,
    onDeleteMedication: () -> Unit,
    onMarkTaken: () -> Unit,
    onUndo: () -> Unit
) {
    val today = LocalDate.now()
    val todayDay = when (today.dayOfWeek) {
        DayOfWeek.MONDAY -> Day.Monday
        DayOfWeek.TUESDAY -> Day.Tuesday
        DayOfWeek.WEDNESDAY -> Day.Wednesday
        DayOfWeek.THURSDAY -> Day.Thursday
        DayOfWeek.FRIDAY -> Day.Friday
        DayOfWeek.SATURDAY -> Day.Saturday
        DayOfWeek.SUNDAY -> Day.Sunday
    }

    val takenToday = medication.lastTaken == today
    val isScheduledToday = todayDay in medication.scheduledDays

    val scheduledDaysText = medication.scheduledDays
        .joinToString(", ") { it.name }

    Column(
        modifier = Modifier
            .border(
                width = 2.dp,
                color = Color.Gray,
                shape = RoundedCornerShape(15.dp)
            )
            .fillMaxWidth()
            .padding(15.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = if (takenToday) {
                "You took your ${medication.name} medication today"
            } else if (!isScheduledToday) {
                "${medication.name} is not scheduled today"
            } else {
                "You haven't taken your ${medication.name} today"
            },
            style = MaterialTheme.typography.bodyLarge
        )

        Text(
            text = "Scheduled: $scheduledDaysText",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!takenToday && isScheduledToday) {
                    Button(onClick = onMarkTaken) {
                        Text("Mark as taken")
                    }
                } else if (takenToday) {
                    Button(onClick = onUndo) {
                        Text("Undo")
                    }
                }
            }

            IconButton(onClick = onDeleteMedication) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete medication"
                )
            }
        }
    }
}

@Composable
fun AddMedicationSheet(
    onClose: () -> Unit,
    onAddMedication: (Medication) -> Unit
) {
    var text by remember { mutableStateOf("") }
    var selectedDays by remember { mutableStateOf(setOf<Day>()) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Add Medication",
            style = MaterialTheme.typography.headlineSmall
        )

        TextField(
            value = text,
            onValueChange = { newText -> text = newText },
            label = { Text("Enter name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = "Select days",
            style = MaterialTheme.typography.titleMedium
        )

        val days = Day.entries

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                days.take(4).forEach { day ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedDays =
                                    if (day in selectedDays) selectedDays - day
                                    else selectedDays + day
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = day in selectedDays,
                            onCheckedChange = {
                                selectedDays =
                                    if (it) selectedDays + day
                                    else selectedDays - day
                            }
                        )
                        Text(text = day.name)
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                days.drop(4).forEach { day ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedDays =
                                    if (day in selectedDays) selectedDays - day
                                    else selectedDays + day
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = day in selectedDays,
                            onCheckedChange = {
                                selectedDays =
                                    if (it) selectedDays + day
                                    else selectedDays - day
                            }
                        )
                        Text(text = day.name)
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onClose,
                modifier = Modifier.weight(1f)
            ) {
                Text("Cancel")
            }

            Button(
                onClick = {
                    if (text.isNotBlank() && selectedDays.isNotEmpty()) {
                        onAddMedication(
                            Medication(
                                name = text.trim(),
                                scheduledDays = selectedDays.toList(),
                                lastTaken = null
                            )
                        )
                        onClose()
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Add")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MedicationScreenPreview() {
    PillTakenTheme {
        MedicationScreen(
            medications = listOf(
                Medication(0,"VitaminD", listOf(Day.Monday, Day.Wednesday), null),
                Medication(0,"VitaminC", listOf(Day.Friday), null)
            ),
            onAddMedication = {},
            onDeleteMedication = {},
            onMarkTaken = {},
            onUndo = {}
        )
    }
}