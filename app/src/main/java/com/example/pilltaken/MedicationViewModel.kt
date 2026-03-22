package com.example.pilltaken

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate

class MedicationViewModel(
    private val dao: MedicationDao
) : ViewModel() {

    var medications by mutableStateOf(listOf<Medication>())
        private set

    init {
        loadMedications()
    }

    fun loadMedications() {
        viewModelScope.launch(Dispatchers.IO) {
            medications = dao.getAllMedications()
        }
    }

    fun addMedication(medication: Medication) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertMedication(medication)
            medications = dao.getAllMedications()
        }
    }

    fun deleteMedication(medication: Medication) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteMedication(medication)
            medications = dao.getAllMedications()
        }
    }

    fun markTaken(medication: Medication) {
        viewModelScope.launch(Dispatchers.IO) {
            val updatedMedication = medication.copy(lastTaken = LocalDate.now())
            dao.updateMedication(updatedMedication)
            medications = dao.getAllMedications()
        }
    }

    fun undo(medication: Medication) {
        viewModelScope.launch(Dispatchers.IO) {
            val updatedMedication = medication.copy(lastTaken = null)
            dao.updateMedication(updatedMedication)
            medications = dao.getAllMedications()
        }
    }
}