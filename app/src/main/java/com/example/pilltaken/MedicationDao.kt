package com.example.pilltaken

import androidx.room.*


@Dao
interface MedicationDao {

    @Query("SELECT * FROM Medication ORDER BY id ASC")
    suspend fun getAllMedications(): List<Medication>

    @Insert
    suspend fun insertMedication(medication: Medication)

    @Update
    suspend fun updateMedication(medication: Medication)

    @Delete
    suspend fun deleteMedication(medication: Medication)
}