package com.example.pilltaken
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.room.TypeConverter
import java.time.LocalDate

class Converters {

    // ---------- LocalDate ----------

    @TypeConverter
    fun fromLocalDate(date: LocalDate?): String? {
        return date?.toString()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    @TypeConverter
    fun toLocalDate(value: String?): LocalDate? {
        return value?.let { LocalDate.parse(it) }
    }

    // ---------- List<Day> ----------

    @TypeConverter
    fun fromDayList(days: List<Day>): String {
        return days.joinToString(",") { it.name }
    }

    @TypeConverter
    fun toDayList(value: String): List<Day> {
        if (value.isEmpty()) return emptyList()

        return value.split(",").map { Day.valueOf(it) }
    }
}