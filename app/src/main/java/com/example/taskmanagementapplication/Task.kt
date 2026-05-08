package com.example.taskmanagementapplication

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String = "",
    val startTime: Long = 0,
    val endTime: Long = 0,
    val category: String = "General",
    val isCompleted: Boolean = false,
    val completionDate: Long? = null,
    val lastUpdated: Long = System.currentTimeMillis()
) {
    // No-argument constructor for Firestore
    constructor() : this(0, "", 0, 0, "General", false, null, System.currentTimeMillis())
}
