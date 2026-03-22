package com.example.pilltaken
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity
data class Medication (
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val scheduledDays: List<Day>,
    var lastTaken: LocalDate?
)

enum class Day {
    Monday,
    Tuesday,
    Wednesday,
    Thursday,
    Friday,
    Saturday,
    Sunday
}
