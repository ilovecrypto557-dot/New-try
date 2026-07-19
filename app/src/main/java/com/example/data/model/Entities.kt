package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String,
    val isCompleted: Boolean = false,
    val dueDate: Long = System.currentTimeMillis(),
    val category: String = "General",
    val priority: String = "Medium",
    val userId: String = "",
    val synced: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String,
    val currentValue: Float = 0f,
    val targetValue: Float = 100f,
    val unit: String = "%",
    val targetDate: Long = System.currentTimeMillis() + 7 * 24 * 3600 * 1000L, // 1 week default
    val isCompleted: Boolean = false,
    val imageUrl: String = "",
    val userId: String = "",
    val synced: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis(),
    val userId: String = ""
)
