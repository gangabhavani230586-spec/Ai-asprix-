package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.repository.PrepRepository
import com.example.service.GeminiService
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import java.text.SimpleDateFormat
import java.util.*

class PrepViewModel(
    application: Application,
    private val repository: PrepRepository
) : AndroidViewModel(application) {

    private val geminiService = GeminiService()

    // --- State Flows ---
    val allChapters = repository.allChapters.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allStudyLogs = repository.allStudyLogs.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allMockTests = repository.allMockTests.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allChatMessages = repository.allChatMessages.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val userProfile = repository.userProfile.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    
    val allFriendChatMessages = repository.allFriendChatMessages.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allUserMaterials = repository.allUserMaterials.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allWrongAnswers = repository.allWrongAnswers.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Current Date Formatted "YYYY-MM-DD"
    private val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val todayDateStr: String = sdf.format(Date())

    // Tomorrow's Date Formatted
    val tomorrowDateStr: String = sdf.format(Date(System.currentTimeMillis() + 24 * 60 * 60 * 1000))

    // Revision items for tomorrow
    val tomorrowRevisionItems = repository.getRevisionItemsForDate(tomorrowDateStr)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- UI Local States ---
    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading = _isChatLoading.asStateFlow()

    private val _isFriendChatLoading = MutableStateFlow(false)
    val isFriendChatLoading = _isFriendChatLoading.asStateFlow()

    private val _isRevisionLoading = MutableStateFlow(false)
    val isRevisionLoading = _isRevisionLoading.asStateFlow()

    // --- Pomodoro State ---
    private val _pomodoroTimeLeft = MutableStateFlow(1500L) // 25 minutes standard
    val pomodoroTimeLeft = _pomodoroTimeLeft.asStateFlow()

    private val _isPomodoroRunning = MutableStateFlow(false)
    val isPomodoroRunning = _isPomodoroRunning.asStateFlow()

    private val _isBreakMode = MutableStateFlow(false)
    val isBreakMode = _isBreakMode.asStateFlow()

    private var pomodoroJob: Job? = null
    val pomodoroTotalDuration = 1500L
    val breakDuration = 300L // 5 minutes

    // --- Interactive Study Session (Stopwatch) State ---
    private val _isStudySessionActive = MutableStateFlow(false)
    val isStudySessionActive = _isStudySessionActive.asStateFlow()

    private val _currentSessionSubject = MutableStateFlow("General")
    val currentSessionSubject = _currentSessionSubject.asStateFlow()

    private val _studySessionElapsedSeconds = MutableStateFlow(0L)
    val studySessionElapsedSeconds = _studySessionElapsedSeconds.asStateFlow()

    private var studySessionJob: Job? = null

    init {
        viewModelScope.launch {
            // Guarantee prepopulation of database
            repository.prepopulateIfEmpty()
        }
    }

    // --- Core Helper Calculations ---

    // Calculate Biology, Physics, Chemistry progress based on chapter checklist
    val biologyProgress = allChapters.map { list ->
        val bio = list.filter { it.subject == "Biology" }
        if (bio.isEmpty()) 0 else (bio.count { it.isCompleted } * 100) / bio.size
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val physicsProgress = allChapters.map { list ->
        val phy = list.filter { it.subject == "Physics" }
        if (phy.isEmpty()) 0 else (phy.count { it.isCompleted } * 100) / phy.size
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val chemistryProgress = allChapters.map { list ->
        val chem = list.filter { it.subject == "Chemistry" }
        if (chem.isEmpty()) 0 else (chem.count { it.isCompleted } * 100) / chem.size
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val overallProgress = allChapters.map { list ->
        if (list.isEmpty()) 0 else (list.count { it.isCompleted } * 100) / list.size
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // Calculate total study time logged for today (seconds)
    val studySecondsToday = allStudyLogs.map { list ->
        list.filter { it.date == todayDateStr }.sumOf { it.durationSeconds }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    // --- Chapter Actions ---
    fun toggleChapter(chapterId: Int, isCompleted: Boolean) {
        viewModelScope.launch {
            repository.updateChapterCompletion(chapterId, isCompleted)
        }
    }

    // --- Study Log Actions ---
    fun addStudyLog(subject: String, durationSeconds: Long, date: String = todayDateStr) {
        viewModelScope.launch {
            repository.insertStudyLog(
                StudyLogEntity(
                    date = date,
                    durationSeconds = durationSeconds,
                    subject = subject
                )
            )
            // If logged for today, trigger a potential streak update
            updateStreakOnStudyAdded()
        }
    }

    fun deleteStudyLog(logId: Int) {
        viewModelScope.launch {
            repository.deleteStudyLog(logId)
        }
    }

    // --- Mock Test Actions ---
    fun addMockTest(name: String, score: Int, bio: Int, phy: Int, chem: Int) {
        viewModelScope.launch {
            repository.insertMockTest(
                MockTestEntity(
                    testName = name,
                    date = todayDateStr,
                    score = score,
                    biologyScore = bio,
                    physicsScore = phy,
                    chemistryScore = chem
                )
            )
        }
    }

    fun deleteMockTest(testId: Int) {
        viewModelScope.launch {
            repository.deleteMockTest(testId)
        }
    }

    // --- Chat Tutor Actions ---
    fun askAiTutor(prompt: String) {
        if (prompt.isBlank()) return
        viewModelScope.launch {
            // Save user message to database
            repository.insertChatMessage(ChatMessageEntity(sender = "user", text = prompt))
            _isChatLoading.value = true

            // Ask Gemini API
            val response = geminiService.askTutor(prompt)
            
            // Save AI message to database
            repository.insertChatMessage(ChatMessageEntity(sender = "ai", text = response))
            _isChatLoading.value = false
        }
    }

    fun clearChat() {
        viewModelScope.launch {
            repository.clearChatMessages()
        }
    }

    // --- Friend Chatbot Actions ---
    fun askFriendChat(prompt: String) {
        if (prompt.isBlank()) return
        viewModelScope.launch {
            // Save user message to database
            repository.insertFriendChatMessage(FriendChatMessageEntity(sender = "user", text = prompt))
            _isFriendChatLoading.value = true

            // Ask Gemini API
            val response = geminiService.askFriend(prompt)
            
            // Save Friend message to database
            repository.insertFriendChatMessage(FriendChatMessageEntity(sender = "friend", text = response))
            _isFriendChatLoading.value = false
        }
    }

    fun clearFriendChat() {
        viewModelScope.launch {
            repository.clearFriendChatMessages()
        }
    }

    // --- User Study Materials Upload Actions ---
    fun addUserMaterial(name: String, category: String, subject: String, fileUri: String, fileSize: String, fileType: String) {
        viewModelScope.launch {
            repository.insertUserMaterial(
                UserMaterialEntity(
                    name = name,
                    category = category,
                    subject = subject,
                    fileUri = fileUri,
                    dateAdded = todayDateStr,
                    fileSize = fileSize,
                    fileType = fileType
                )
            )
        }
    }

    fun deleteUserMaterial(id: Int) {
        viewModelScope.launch {
            repository.deleteUserMaterial(id)
        }
    }

    // --- Wrong Answers Notebook Actions ---
    fun addWrongAnswer(
        questionId: Int,
        subject: String,
        chapter: String,
        questionText: String,
        optionA: String,
        optionB: String,
        optionC: String,
        optionD: String,
        correctAnswer: String,
        explanation: String,
        userSelectedAnswer: String
    ) {
        viewModelScope.launch {
            val exists = allWrongAnswers.value.any { it.questionId == questionId }
            if (!exists) {
                repository.insertWrongAnswer(
                    WrongAnswerEntity(
                        questionId = questionId,
                        subject = subject,
                        chapter = chapter,
                        questionText = questionText,
                        optionA = optionA,
                        optionB = optionB,
                        optionC = optionC,
                        optionD = optionD,
                        correctAnswer = correctAnswer,
                        explanation = explanation,
                        userSelectedAnswer = userSelectedAnswer,
                        dateAdded = todayDateStr,
                        reviewCount = 0
                    )
                )
            }
        }
    }

    fun deleteWrongAnswer(id: Int) {
        viewModelScope.launch {
            repository.deleteWrongAnswer(id)
        }
    }

    fun incrementWrongAnswerReviewCount(id: Int) {
        viewModelScope.launch {
            repository.incrementWrongAnswerReviewCount(id)
        }
    }

    fun clearAllWrongAnswers() {
        viewModelScope.launch {
            repository.clearAllWrongAnswers()
        }
    }

    // --- AI Revision Planner Actions ---
    fun generateRevisionPlan() {
        viewModelScope.launch {
            _isRevisionLoading.value = true
            
            // Collect completion state
            val chapters = allChapters.first()
            val completed = chapters.filter { it.isCompleted }.joinToString(", ") { it.chapterName }
            val pending = chapters.filter { !it.isCompleted }.joinToString(", ") { it.chapterName }

            val plan = geminiService.generateRevisionPlan(completed, pending)
            
            // Clear existing revision items for tomorrow
            repository.deleteRevisionItemsForDate(tomorrowDateStr)

            // Parse plan into distinct RevisionItemEntity checklist items
            val lines = plan.lines()
                .map { it.replace(Regex("^[^a-zA-Z✔💯🏆⚡🔥]*"), "").trim() }
                .filter { it.isNotBlank() }

            val itemsToInsert = mutableListOf<RevisionItemEntity>()
            for (line in lines) {
                var cleanLine = line
                if (cleanLine.startsWith("✔")) {
                    cleanLine = cleanLine.substring(1).trim()
                }
                
                // Classify subject
                val subject = when {
                    cleanLine.lowercase().contains("biology") || cleanLine.lowercase().contains("bio") -> "Biology"
                    cleanLine.lowercase().contains("physics") || cleanLine.lowercase().contains("phy") -> "Physics"
                    cleanLine.lowercase().contains("chemistry") || cleanLine.lowercase().contains("chem") -> "Chemistry"
                    else -> "Biology" // Default to Biology
                }

                itemsToInsert.add(
                    RevisionItemEntity(
                        date = tomorrowDateStr,
                        taskDescription = cleanLine,
                        isCompleted = false,
                        subject = subject
                    )
                )
            }

            if (itemsToInsert.isNotEmpty()) {
                repository.insertRevisionItems(itemsToInsert)
            } else {
                // Insert some default items as backup
                repository.insertRevisionItems(listOf(
                    RevisionItemEntity(date = tomorrowDateStr, taskDescription = "Revise Human Physiology diagrams", subject = "Biology"),
                    RevisionItemEntity(date = tomorrowDateStr, taskDescription = "Solve 45 Electrostatics numericals", subject = "Physics"),
                    RevisionItemEntity(date = tomorrowDateStr, taskDescription = "Practice named reactions of Alcohols Phenols", subject = "Chemistry")
                ))
            }
            _isRevisionLoading.value = false
        }
    }

    fun toggleRevisionItem(itemId: Int, isCompleted: Boolean) {
        viewModelScope.launch {
            repository.updateRevisionItemCompletion(itemId, isCompleted)
        }
    }

    // --- Pomodoro Action Handlers ---
    fun startPomodoro() {
        if (_isPomodoroRunning.value) return
        _isPomodoroRunning.value = true
        pomodoroJob = viewModelScope.launch {
            while (_pomodoroTimeLeft.value > 0) {
                delay(1000)
                _pomodoroTimeLeft.value -= 1
            }
            // Finished! Toggle break mode or standard work mode
            togglePomodoroMode()
        }
    }

    fun pausePomodoro() {
        _isPomodoroRunning.value = false
        pomodoroJob?.cancel()
    }

    fun resetPomodoro() {
        pausePomodoro()
        _isBreakMode.value = false
        _pomodoroTimeLeft.value = pomodoroTotalDuration
    }

    private fun togglePomodoroMode() {
        pausePomodoro()
        if (_isBreakMode.value) {
            // Finished break! Start working again
            _isBreakMode.value = false
            _pomodoroTimeLeft.value = pomodoroTotalDuration
        } else {
            // Finished work! Log a Study Log entry automatically for Pomodoro (25 minutes)!
            addStudyLog(
                subject = "General",
                durationSeconds = pomodoroTotalDuration
            )
            // Start break
            _isBreakMode.value = true
            _pomodoroTimeLeft.value = breakDuration
        }
        startPomodoro()
    }

    // --- Active Study Session Stopwatch Handlers ---
    fun startStudySession(subject: String) {
        if (_isStudySessionActive.value) return
        _isStudySessionActive.value = true
        _currentSessionSubject.value = subject
        _studySessionElapsedSeconds.value = 0L

        studySessionJob = viewModelScope.launch {
            while (_isStudySessionActive.value) {
                delay(1000)
                _studySessionElapsedSeconds.value += 1
            }
        }
    }

    fun stopStudySession() {
        if (!_isStudySessionActive.value) return
        _isStudySessionActive.value = false
        studySessionJob?.cancel()

        val elapsed = _studySessionElapsedSeconds.value
        if (elapsed > 5) { // Only log if session is more than 5 seconds
            addStudyLog(
                subject = _currentSessionSubject.value,
                durationSeconds = elapsed
            )
        }
        _studySessionElapsedSeconds.value = 0L
    }

    // --- Streak & Profile Logic ---
    private suspend fun updateStreakOnStudyAdded() {
        val profile = repository.userProfile.firstOrNull() ?: return
        val lastActive = profile.lastActiveDate
        
        if (lastActive != todayDateStr) {
            // Study added for a new day! Increment streak!
            val newStreak = profile.currentStreak + 1
            val longest = if (newStreak > profile.longestStreak) newStreak else profile.longestStreak
            repository.insertUserProfile(
                profile.copy(
                    currentStreak = newStreak,
                    longestStreak = longest,
                    lastActiveDate = todayDateStr
                )
            )
        }
    }

    fun updateProfileName(newName: String) {
        viewModelScope.launch {
            val current = repository.userProfile.firstOrNull() ?: UserProfileEntity()
            repository.insertUserProfile(current.copy(name = newName))
        }
    }

    fun updateDailyGoalHours(hours: Float) {
        viewModelScope.launch {
            val current = repository.userProfile.firstOrNull() ?: UserProfileEntity()
            repository.insertUserProfile(current.copy(dailyGoalHours = hours))
        }
    }

    // --- AI Mock Exam Engine ---
    var examSourceMode = "Local" // "Local" or "Gemini"
    var examQuestionCount = 5

    private val _isGeneratingExam = MutableStateFlow(false)
    val isGeneratingExam = _isGeneratingExam.asStateFlow()

    private val _aiExamQuestions = MutableStateFlow<List<NeetQuestion>>(emptyList())
    val aiExamQuestions = _aiExamQuestions.asStateFlow()

    fun generateNcertExam(subject: String, chapter: String, difficulty: String, numQuestions: Int = 5) {
        viewModelScope.launch {
            _isGeneratingExam.value = true
            try {
                val generated = geminiService.generateNcertExamQuestions(subject, chapter, difficulty, numQuestions)
                _aiExamQuestions.value = generated
            } catch (e: Exception) {
                e.printStackTrace()
                _aiExamQuestions.value = emptyList()
            } finally {
                _isGeneratingExam.value = false
            }
        }
    }

    fun saveMockTestResult(
        testName: String,
        score: Int,
        bioScore: Int,
        phyScore: Int,
        chemScore: Int,
        notes: String,
        onComplete: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            // 1. Save to local Room Database
            val localTest = MockTestEntity(
                testName = testName,
                date = todayDateStr,
                score = score,
                biologyScore = bioScore,
                physicsScore = phyScore,
                chemistryScore = chemScore,
                notes = notes
            )
            repository.insertMockTest(localTest)

            // 2. Upload to Google Cloud Firestore (Dual-Sync Scheme)
            try {
                val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                val testData = hashMapOf(
                    "testName" to testName,
                    "date" to todayDateStr,
                    "score" to score,
                    "biologyScore" to bioScore,
                    "physicsScore" to phyScore,
                    "chemistryScore" to chemScore,
                    "notes" to notes,
                    "studentEmail" to "gangabhavani230586@gmail.com",
                    "devicePlatform" to "Android"
                )
                db.collection("mock_tests_progress")
                    .add(testData)
                    .addOnCompleteListener { task ->
                        onComplete(task.isSuccessful)
                    }
            } catch (e: Exception) {
                e.printStackTrace()
                // Handle uninitialized Firebase app case gracefully
                onComplete(false)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        pomodoroJob?.cancel()
        studySessionJob?.cancel()
    }
}

class PrepViewModelFactory(
    private val application: Application,
    private val repository: PrepRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PrepViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PrepViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
