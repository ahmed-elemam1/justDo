package com.ahmedelemam.justdo.core.database.converter

import androidx.room3.ColumnTypeConverter
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime

/**
 * java.time ↔ SQLite primitives. Chosen so values sort correctly in SQL:
 * Instant → epoch millis, LocalDate → epoch day, LocalTime → second of day.
 */
internal object JustDoConverters {
    @ColumnTypeConverter
    fun instantToLong(value: Instant?): Long? = value?.toEpochMilli()

    @ColumnTypeConverter
    fun longToInstant(value: Long?): Instant? = value?.let(Instant::ofEpochMilli)

    @ColumnTypeConverter
    fun localDateToLong(value: LocalDate?): Long? = value?.toEpochDay()

    @ColumnTypeConverter
    fun longToLocalDate(value: Long?): LocalDate? = value?.let(LocalDate::ofEpochDay)

    @ColumnTypeConverter
    fun localTimeToInt(value: LocalTime?): Int? = value?.toSecondOfDay()

    @ColumnTypeConverter
    fun intToLocalTime(value: Int?): LocalTime? = value?.let { LocalTime.ofSecondOfDay(it.toLong()) }
}