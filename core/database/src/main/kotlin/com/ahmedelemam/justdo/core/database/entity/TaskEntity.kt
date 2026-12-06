package com.ahmedelemam.justdo.core.database.entity

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import com.ahmedelemam.justdo.core.model.Category
import com.ahmedelemam.justdo.core.model.Task
import com.ahmedelemam.justdo.core.model.TaskStatus
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime

@Entity(
    tableName = "tasks",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE, // deleting a project deletes its tasks
        ),
    ],
    indices = [
        Index("projectId"), // project detail screen
        Index("dueDate"),   // Home + Calendar query by day
    ],
)
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val projectId: Long?,
    val category: Category,
    val status: TaskStatus,
    val dueDate: LocalDate?,
    val dueTime: LocalTime?,
    val reminderMinutesBefore: Int?,
    val createdAt: Instant,
    val completedAt: Instant?,
)

fun TaskEntity.asExternalModel() = Task(
    id = id,
    title = title,
    description = description,
    projectId = projectId,
    category = category,
    status = status,
    dueDate = dueDate,
    dueTime = dueTime,
    reminderMinutesBefore = reminderMinutesBefore,
    createdAt = createdAt,
    completedAt = completedAt,
)

fun Task.asEntity() = TaskEntity(
    id = id,
    title = title,
    description = description,
    projectId = projectId,
    category = category,
    status = status,
    dueDate = dueDate,
    dueTime = dueTime,
    reminderMinutesBefore = reminderMinutesBefore,
    createdAt = createdAt,
    completedAt = completedAt,
)