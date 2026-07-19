package com.example.data.repository

import android.util.Log
import com.example.data.local.TaskDao
import com.example.data.local.GoalDao
import com.example.data.local.ChatDao
import com.example.data.model.TaskEntity
import com.example.data.model.GoalEntity
import com.example.data.model.ChatMessageEntity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class TaskRepository(
    private val taskDao: TaskDao,
    private val firestore: FirebaseFirestore?
) {
    private val repositoryScope = CoroutineScope(Dispatchers.IO)

    fun getTasks(userId: String): Flow<List<TaskEntity>> = taskDao.getTasksForUser(userId)

    suspend fun insertTask(task: TaskEntity) {
        taskDao.insertTask(task)
        syncTaskToFirestore(task)
    }

    suspend fun deleteTask(id: String) {
        taskDao.deleteTask(id)
        try {
            val userId = getCurrentUserId()
            if (userId.isNotEmpty() && firestore != null) {
                firestore.collection("users").document(userId)
                    .collection("tasks").document(id)
                    .delete()
            }
        } catch (e: Exception) {
            Log.e("TaskRepository", "Failed to delete task from firestore", e)
        }
    }

    private suspend fun syncTaskToFirestore(task: TaskEntity) {
        try {
            val userId = getCurrentUserId()
            if (userId.isNotEmpty() && firestore != null) {
                val taskMap = hashMapOf(
                    "id" to task.id,
                    "title" to task.title,
                    "description" to task.description,
                    "isCompleted" to task.isCompleted,
                    "dueDate" to task.dueDate,
                    "category" to task.category,
                    "priority" to task.priority,
                    "userId" to userId,
                    "createdAt" to task.createdAt
                )
                firestore.collection("users").document(userId)
                    .collection("tasks").document(task.id)
                    .set(taskMap, SetOptions.merge())
                    .addOnSuccessListener {
                        repositoryScope.launch {
                            taskDao.markSynced(task.id)
                        }
                    }
            }
        } catch (e: Exception) {
            Log.e("TaskRepository", "Failed to sync task to firestore", e)
        }
    }

    suspend fun syncUnsyncedTasks() {
        val unsynced = taskDao.getUnsyncedTasks()
        for (task in unsynced) {
            syncTaskToFirestore(task)
        }
    }

    suspend fun pullTasksFromFirestore() {
        try {
            val userId = getCurrentUserId()
            if (userId.isNotEmpty() && firestore != null) {
                firestore.collection("users").document(userId)
                    .collection("tasks").get().addOnSuccessListener { result ->
                        val tasks = result.documents.mapNotNull { doc ->
                            val id = doc.getString("id") ?: return@mapNotNull null
                            val title = doc.getString("title") ?: ""
                            val description = doc.getString("description") ?: ""
                            val isCompleted = doc.getBoolean("isCompleted") ?: false
                            val dueDate = doc.getLong("dueDate") ?: System.currentTimeMillis()
                            val category = doc.getString("category") ?: "General"
                            val priority = doc.getString("priority") ?: "Medium"
                            val createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis()
                            TaskEntity(
                                id = id,
                                title = title,
                                description = description,
                                isCompleted = isCompleted,
                                dueDate = dueDate,
                                category = category,
                                priority = priority,
                                userId = userId,
                                synced = true,
                                createdAt = createdAt
                            )
                        }
                        if (tasks.isNotEmpty()) {
                            repositoryScope.launch {
                                taskDao.insertTasks(tasks)
                            }
                        }
                    }
            }
        } catch (e: Exception) {
            Log.e("TaskRepository", "Failed to pull tasks from firestore", e)
        }
    }

    private fun getCurrentUserId(): String {
        return try {
            FirebaseAuth.getInstance().currentUser?.uid ?: ""
        } catch (e: Exception) {
            ""
        }
    }
}

class GoalRepository(
    private val goalDao: GoalDao,
    private val firestore: FirebaseFirestore?
) {
    private val repositoryScope = CoroutineScope(Dispatchers.IO)

    fun getGoals(userId: String): Flow<List<GoalEntity>> = goalDao.getGoalsForUser(userId)

    suspend fun insertGoal(goal: GoalEntity) {
        goalDao.insertGoal(goal)
        syncGoalToFirestore(goal)
    }

    suspend fun deleteGoal(id: String) {
        goalDao.deleteGoal(id)
        try {
            val userId = getCurrentUserId()
            if (userId.isNotEmpty() && firestore != null) {
                firestore.collection("users").document(userId)
                    .collection("goals").document(id)
                    .delete()
            }
        } catch (e: Exception) {
            Log.e("GoalRepository", "Failed to delete goal from firestore", e)
        }
    }

    private suspend fun syncGoalToFirestore(goal: GoalEntity) {
        try {
            val userId = getCurrentUserId()
            if (userId.isNotEmpty() && firestore != null) {
                val goalMap = hashMapOf(
                    "id" to goal.id,
                    "title" to goal.title,
                    "description" to goal.description,
                    "currentValue" to goal.currentValue,
                    "targetValue" to goal.targetValue,
                    "unit" to goal.unit,
                    "targetDate" to goal.targetDate,
                    "isCompleted" to goal.isCompleted,
                    "imageUrl" to goal.imageUrl,
                    "userId" to userId,
                    "createdAt" to goal.createdAt
                )
                firestore.collection("users").document(userId)
                    .collection("goals").document(goal.id)
                    .set(goalMap, SetOptions.merge())
                    .addOnSuccessListener {
                        repositoryScope.launch {
                            goalDao.markSynced(goal.id)
                        }
                    }
            }
        } catch (e: Exception) {
            Log.e("GoalRepository", "Failed to sync goal to firestore", e)
        }
    }

    suspend fun syncUnsyncedGoals() {
        val unsynced = goalDao.getUnsyncedGoals()
        for (goal in unsynced) {
            syncGoalToFirestore(goal)
        }
    }

    suspend fun pullGoalsFromFirestore() {
        try {
            val userId = getCurrentUserId()
            if (userId.isNotEmpty() && firestore != null) {
                firestore.collection("users").document(userId)
                    .collection("goals").get().addOnSuccessListener { result ->
                        val goals = result.documents.mapNotNull { doc ->
                            val id = doc.getString("id") ?: return@mapNotNull null
                            val title = doc.getString("title") ?: ""
                            val description = doc.getString("description") ?: ""
                            val currentValue = doc.getDouble("currentValue")?.toFloat() ?: 0f
                            val targetValue = doc.getDouble("targetValue")?.toFloat() ?: 100f
                            val unit = doc.getString("unit") ?: "%"
                            val targetDate = doc.getLong("targetDate") ?: System.currentTimeMillis()
                            val isCompleted = doc.getBoolean("isCompleted") ?: false
                            val imageUrl = doc.getString("imageUrl") ?: ""
                            val createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis()
                            GoalEntity(
                                id = id,
                                title = title,
                                description = description,
                                currentValue = currentValue,
                                targetValue = targetValue,
                                unit = unit,
                                targetDate = targetDate,
                                isCompleted = isCompleted,
                                imageUrl = imageUrl,
                                userId = userId,
                                synced = true,
                                createdAt = createdAt
                            )
                        }
                        if (goals.isNotEmpty()) {
                            repositoryScope.launch {
                                goalDao.insertGoals(goals)
                            }
                        }
                    }
            }
        } catch (e: Exception) {
            Log.e("GoalRepository", "Failed to pull goals from firestore", e)
        }
    }

    private fun getCurrentUserId(): String {
        return try {
            FirebaseAuth.getInstance().currentUser?.uid ?: ""
        } catch (e: Exception) {
            ""
        }
    }
}

class ChatRepository(
    private val chatDao: ChatDao
) {
    fun getChatMessages(userId: String): Flow<List<ChatMessageEntity>> = chatDao.getChatMessages(userId)

    suspend fun insertMessage(message: ChatMessageEntity) {
        chatDao.insertMessage(message)
    }

    suspend fun clearHistory(userId: String) {
        chatDao.clearChatHistory(userId)
    }
}
