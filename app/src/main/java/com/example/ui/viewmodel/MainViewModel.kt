package com.example.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.data.api.GeminiHelper
import com.example.data.local.AppDatabase
import com.example.data.model.ChatMessageEntity
import com.example.data.model.GoalEntity
import com.example.data.model.TaskEntity
import com.example.data.repository.ChatRepository
import com.example.data.repository.GoalRepository
import com.example.data.repository.TaskRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = Room.databaseBuilder(
        application,
        AppDatabase::class.java, "productivity_db"
    ).fallbackToDestructiveMigration().build()

    private val firestore: FirebaseFirestore? = try {
        FirebaseFirestore.getInstance()
    } catch (e: Exception) {
        Log.w("MainViewModel", "Firestore not available, running in offline mode: ${e.message}")
        null
    }

    private val auth: FirebaseAuth? = try {
        FirebaseAuth.getInstance()
    } catch (e: Exception) {
        Log.w("MainViewModel", "FirebaseAuth not available: ${e.message}")
        null
    }

    private val taskRepository = TaskRepository(db.taskDao(), firestore)
    private val goalRepository = GoalRepository(db.goalDao(), firestore)
    private val chatRepository = ChatRepository(db.chatDao())

    // UI States
    private val _isPremium = MutableStateFlow(false)
    val isPremium: StateFlow<Boolean> = _isPremium.asStateFlow()

    private val _currentUserId = MutableStateFlow("guest_user")
    val currentUserId: StateFlow<String> = _currentUserId.asStateFlow()

    private val _userEmail = MutableStateFlow("guest@example.com")
    val userEmail: StateFlow<String> = _userEmail.asStateFlow()

    private val _userName = MutableStateFlow("Guest User")
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _isUserLoggedIn = MutableStateFlow(false)
    val isUserLoggedIn: StateFlow<Boolean> = _isUserLoggedIn.asStateFlow()

    // Observe Firebase Auth Changes
    init {
        try {
            auth?.addAuthStateListener { firebaseAuth ->
                val currentUser = firebaseAuth.currentUser
                if (currentUser != null) {
                    _currentUserId.value = currentUser.uid
                    _userEmail.value = currentUser.email ?: "user@example.com"
                    _userName.value = currentUser.displayName ?: "Firebase User"
                    _isUserLoggedIn.value = true
                    
                    // Sync upon sign in
                    viewModelScope.launch {
                        taskRepository.pullTasksFromFirestore()
                        goalRepository.pullGoalsFromFirestore()
                        taskRepository.syncUnsyncedTasks()
                        goalRepository.syncUnsyncedGoals()
                    }
                } else {
                    _currentUserId.value = "guest_user"
                    _userEmail.value = "guest@example.com"
                    _userName.value = "Guest User"
                    _isUserLoggedIn.value = false
                }
            }
        } catch (e: Exception) {
            Log.e("MainViewModel", "Error setting up auth state listener", e)
        }
    }

    // Reactive Tasks Flow
    @OptIn(ExperimentalCoroutinesApi::class)
    val tasks: StateFlow<List<TaskEntity>> = _currentUserId
        .flatMapLatest { userId ->
            taskRepository.getTasks(userId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Reactive Goals Flow
    @OptIn(ExperimentalCoroutinesApi::class)
    val goals: StateFlow<List<GoalEntity>> = _currentUserId
        .flatMapLatest { userId ->
            goalRepository.getGoals(userId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Reactive Chat Messages Flow
    @OptIn(ExperimentalCoroutinesApi::class)
    val chatMessages: StateFlow<List<ChatMessageEntity>> = _currentUserId
        .flatMapLatest { userId ->
            chatRepository.getChatMessages(userId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Advanced Analytics calculations combined reactively
    val analyticsState: StateFlow<AnalyticsData> = combine(tasks, goals) { tasksList, goalsList ->
        val totalTasks = tasksList.size
        val completedTasks = tasksList.count { it.isCompleted }
        val completionRate = if (totalTasks > 0) completedTasks.toFloat() / totalTasks else 0f

        // Priority breakdown
        val highPriority = tasksList.count { it.priority.equals("High", ignoreCase = true) }
        val mediumPriority = tasksList.count { it.priority.equals("Medium", ignoreCase = true) }
        val lowPriority = tasksList.count { it.priority.equals("Low", ignoreCase = true) }

        // Category breakdown
        val categoryMap = tasksList.groupBy { it.category }
            .mapValues { it.value.size }

        // Goal progress
        val totalGoals = goalsList.size
        val completedGoals = goalsList.count { it.isCompleted }
        val avgGoalProgress = if (totalGoals > 0) {
            goalsList.map { (it.currentValue / it.targetValue).coerceIn(0f, 1f) }.average().toFloat()
        } else {
            0f
        }

        AnalyticsData(
            totalTasks = totalTasks,
            completedTasks = completedTasks,
            completionRate = completionRate,
            highPriorityCount = highPriority,
            mediumPriorityCount = mediumPriority,
            lowPriorityCount = lowPriority,
            categoryBreakdown = categoryMap,
            totalGoals = totalGoals,
            completedGoals = completedGoals,
            averageGoalProgress = avgGoalProgress
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AnalyticsData())

    // Chatbot States
    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    // Image generation States for Goals
    private val _isImageGenerating = MutableStateFlow<String?>(null) // Goal ID currently generating
    val isImageGenerating: StateFlow<String?> = _isImageGenerating.asStateFlow()

    // AI suggestions States
    private val _aiSuggestion = MutableStateFlow<String?>(null)
    val aiSuggestion: StateFlow<String?> = _aiSuggestion.asStateFlow()

    private val _isSuggestionLoading = MutableStateFlow(false)
    val isSuggestionLoading: StateFlow<Boolean> = _isSuggestionLoading.asStateFlow()

    // Task CRUD Operations
    fun addTask(title: String, description: String, category: String, priority: String, dueDate: Long) {
        viewModelScope.launch {
            val task = TaskEntity(
                title = title,
                description = description,
                category = category,
                priority = priority,
                dueDate = dueDate,
                userId = _currentUserId.value
            )
            taskRepository.insertTask(task)
        }
    }

    fun toggleTaskCompletion(task: TaskEntity) {
        viewModelScope.launch {
            val updated = task.copy(isCompleted = !task.isCompleted)
            taskRepository.insertTask(updated)
        }
    }

    fun editTask(task: TaskEntity) {
        viewModelScope.launch {
            taskRepository.insertTask(task)
        }
    }

    fun deleteTask(id: String) {
        viewModelScope.launch {
            taskRepository.deleteTask(id)
        }
    }

    // Goal CRUD Operations
    fun addGoal(title: String, description: String, targetValue: Float, unit: String, targetDate: Long) {
        viewModelScope.launch {
            val goal = GoalEntity(
                title = title,
                description = description,
                targetValue = targetValue,
                unit = unit,
                targetDate = targetDate,
                userId = _currentUserId.value
            )
            goalRepository.insertGoal(goal)
        }
    }

    fun updateGoalProgress(goal: GoalEntity, newValue: Float) {
        viewModelScope.launch {
            val isCompleted = newValue >= goal.targetValue
            val updated = goal.copy(
                currentValue = newValue,
                isCompleted = isCompleted
            )
            goalRepository.insertGoal(updated)
        }
    }

    fun editGoal(goal: GoalEntity) {
        viewModelScope.launch {
            goalRepository.insertGoal(goal)
        }
    }

    fun deleteGoal(id: String) {
        viewModelScope.launch {
            goalRepository.deleteGoal(id)
        }
    }

    // Chat Actions
    fun sendChatMessage(text: String) {
        if (text.trim().isEmpty()) return
        
        val userId = _currentUserId.value
        val userMessage = ChatMessageEntity(
            text = text,
            isUser = true,
            userId = userId
        )

        viewModelScope.launch {
            // Insert user message
            chatRepository.insertMessage(userMessage)
            _isChatLoading.value = true

            // Gather conversation context
            val history = chatMessages.value.takeLast(10).map { Pair(it.text, it.isUser) }

            // Call Gemini
            val replyText = GeminiHelper.generateChatResponse(
                history = history,
                newMessage = text,
                model = GeminiHelper.MODEL_FLASH,
                systemInstruction = "You are an encouraging, professional, and elite AI Productivity Coach. Help the user prioritize their daily tasks, suggest realistic habits, overcome procrastination, and review their goals. Keep responses structured, elegant, concise, and focused on user-facing action."
            )

            val aiMessage = ChatMessageEntity(
                text = replyText,
                isUser = false,
                userId = userId
            )
            chatRepository.insertMessage(aiMessage)
            _isChatLoading.value = false
        }
    }

    fun clearChatHistory() {
        viewModelScope.launch {
            chatRepository.clearHistory(_currentUserId.value)
        }
    }

    // Generate Goal Vision Board Image
    fun generateVisionBoardForGoal(goal: GoalEntity, size: String = "1K") {
        _isImageGenerating.value = goal.id
        viewModelScope.launch {
            val context = getApplication<Application>().applicationContext
            val localPath = GeminiHelper.generateGoalVisionImage(
                context = context,
                goalTitle = goal.title,
                goalDescription = goal.description,
                size = size
            )

            if (localPath != "API_KEY_MISSING" && localPath != "IMAGE_DATA_MISSING" && !localPath.startsWith("Error")) {
                val updated = goal.copy(imageUrl = localPath)
                goalRepository.insertGoal(updated)
            } else {
                Log.e("MainViewModel", "Failed to generate image: $localPath")
            }
            _isImageGenerating.value = null
        }
    }

    // Generate AI Suggestions / Task Optimizer
    fun generateTaskOptimizationSuggestion() {
        _isSuggestionLoading.value = true
        viewModelScope.launch {
            val taskSummary = tasks.value.joinToString("\n") { 
                "- [${if (it.isCompleted) "Completed" else "Pending"}] ${it.title} (Priority: ${it.priority}, Category: ${it.category})"
            }
            val goalSummary = goals.value.joinToString("\n") {
                "- ${it.title}: Progress ${it.currentValue}/${it.targetValue} ${it.unit}"
            }

            val prompt = """
                Here is my current task list:
                $taskSummary
                
                Here are my current goals:
                $goalSummary
                
                Using these details, perform a quick schedule optimization. Provide:
                1. A brief 1-sentence motivation.
                2. The 3 most critical focus items for today.
                3. A suggested simple daily plan.
                
                Keep it beautifully structured and short.
            """.trimIndent()

            val reply = GeminiHelper.generateText(
                prompt = prompt,
                model = GeminiHelper.MODEL_LITE, // Use fast model for instant responses
                systemInstruction = "You are a stellar task optimizer. Format output cleanly in short bullets with bold words. Avoid verbose text."
            )
            _aiSuggestion.value = reply
            _isSuggestionLoading.value = false
        }
    }

    fun clearAiSuggestion() {
        _aiSuggestion.value = null
    }

    // Premium Features Unlocking (Mock payment flow)
    fun togglePremiumStatus() {
        _isPremium.value = !_isPremium.value
    }

    // Sign in Mock (Firebase Auth is active but let's provide simulated Sign In to allow instant local testing, as well as Firebase Auth integrations!)
    fun signInWithFirebaseSimulated() {
        _isUserLoggedIn.value = true
        _currentUserId.value = "simulated_user_123"
        _userEmail.value = "developer@example.com"
        _userName.value = "Productive Developer"
        
        // Sync simulated data
        viewModelScope.launch {
            // Pull or pre-populate some elegant tasks and goals if they don't exist yet!
            val tasksList = taskRepository.getTasks("simulated_user_123")
            // Prefill standard goals/tasks for a neat out-of-the-box demo
            viewModelScope.launch {
                taskRepository.insertTask(TaskEntity(
                    title = "Launch New Product",
                    description = "Deploy the beta version of Zen Productivity",
                    category = "Work",
                    priority = "High",
                    userId = "simulated_user_123"
                ))
                taskRepository.insertTask(TaskEntity(
                    title = "Daily Cardio Run",
                    description = "Run 5k in the morning",
                    category = "Health",
                    priority = "Medium",
                    userId = "simulated_user_123"
                ))
                goalRepository.insertGoal(GoalEntity(
                    title = "Launch Beta Version",
                    description = "Successfully release the first build of the applet",
                    currentValue = 40f,
                    targetValue = 100f,
                    unit = "%",
                    userId = "simulated_user_123"
                ))
            }
        }
    }

    fun signOut() {
        try {
            auth?.signOut()
        } catch (e: Exception) {
            Log.e("MainViewModel", "Auth sign out failed", e)
        }
        _isUserLoggedIn.value = false
        _currentUserId.value = "guest_user"
        _userEmail.value = "guest@example.com"
        _userName.value = "Guest User"
    }
}

data class AnalyticsData(
    val totalTasks: Int = 0,
    val completedTasks: Int = 0,
    val completionRate: Float = 0f,
    val highPriorityCount: Int = 0,
    val mediumPriorityCount: Int = 0,
    val lowPriorityCount: Int = 0,
    val categoryBreakdown: Map<String, Int> = emptyMap(),
    val totalGoals: Int = 0,
    val completedGoals: Int = 0,
    val averageGoalProgress: Float = 0f
)
