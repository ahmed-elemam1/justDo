package com.ahmedelemam.justdo.core.database

import androidx.room3.ColumnTypeConverters
import androidx.room3.Database
import androidx.room3.RoomDatabase
import com.ahmedelemam.justdo.core.database.converter.JustDoConverters
import com.ahmedelemam.justdo.core.database.dao.ProjectDao
import com.ahmedelemam.justdo.core.database.dao.TaskDao
import com.ahmedelemam.justdo.core.database.entity.ProjectEntity
import com.ahmedelemam.justdo.core.database.entity.TaskEntity

@Database(
    entities = [ProjectEntity::class, TaskEntity::class],
    version = 1,
    exportSchema = true,
)
@ColumnTypeConverters(JustDoConverters::class)
abstract class JustDoDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun projectDao(): ProjectDao
}