package com.example.repository

import com.example.data.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class PrepRepository(private val prepDao: PrepDao) {

    val allChapters: Flow<List<ChapterEntity>> = prepDao.getAllChapters()
    val allStudyLogs: Flow<List<StudyLogEntity>> = prepDao.getAllStudyLogs()
    val allMockTests: Flow<List<MockTestEntity>> = prepDao.getAllMockTests()
    val allChatMessages: Flow<List<ChatMessageEntity>> = prepDao.getAllChatMessages()
    val userProfile: Flow<UserProfileEntity?> = prepDao.getUserProfile()
    
    val allFriendChatMessages: Flow<List<FriendChatMessageEntity>> = prepDao.getAllFriendChatMessages()
    val allUserMaterials: Flow<List<UserMaterialEntity>> = prepDao.getAllUserMaterials()
    val allWrongAnswers: Flow<List<WrongAnswerEntity>> = prepDao.getAllWrongAnswers()

    suspend fun insertWrongAnswer(item: WrongAnswerEntity) =
        prepDao.insertWrongAnswer(item)

    suspend fun deleteWrongAnswer(id: Int) =
        prepDao.deleteWrongAnswer(id)

    suspend fun incrementWrongAnswerReviewCount(id: Int) =
        prepDao.incrementWrongAnswerReviewCount(id)

    suspend fun clearAllWrongAnswers() =
        prepDao.clearAllWrongAnswers()

    fun getRevisionItemsForDate(date: String): Flow<List<RevisionItemEntity>> =
        prepDao.getRevisionItemsForDate(date)

    fun getAllRevisionItems(): Flow<List<RevisionItemEntity>> =
        prepDao.getAllRevisionItems()

    suspend fun updateChapterCompletion(id: Int, isCompleted: Boolean) =
        prepDao.updateChapterCompletion(id, isCompleted)

    suspend fun insertStudyLog(log: StudyLogEntity) =
        prepDao.insertStudyLog(log)

    suspend fun deleteStudyLog(id: Int) =
        prepDao.deleteStudyLog(id)

    suspend fun insertMockTest(test: MockTestEntity) =
        prepDao.insertMockTest(test)

    suspend fun deleteMockTest(id: Int) =
        prepDao.deleteMockTest(id)

    suspend fun insertChatMessage(message: ChatMessageEntity) =
        prepDao.insertChatMessage(message)

    suspend fun clearChatMessages() =
        prepDao.clearChatMessages()

    suspend fun insertFriendChatMessage(message: FriendChatMessageEntity) =
        prepDao.insertFriendChatMessage(message)

    suspend fun clearFriendChatMessages() =
        prepDao.clearFriendChatMessages()

    suspend fun insertUserMaterial(material: UserMaterialEntity) =
        prepDao.insertUserMaterial(material)

    suspend fun deleteUserMaterial(id: Int) =
        prepDao.deleteUserMaterial(id)

    suspend fun insertRevisionItems(items: List<RevisionItemEntity>) =
        prepDao.insertRevisionItems(items)

    suspend fun updateRevisionItemCompletion(id: Int, isCompleted: Boolean) =
        prepDao.updateRevisionItemCompletion(id, isCompleted)

    suspend fun deleteRevisionItemsForDate(date: String) =
        prepDao.deleteRevisionItemsForDate(date)

    suspend fun insertUserProfile(profile: UserProfileEntity) =
        prepDao.insertUserProfile(profile)

    // Prepopulate data if database is empty
    suspend fun prepopulateIfEmpty() {
        if (prepDao.getChaptersCount() == 0) {
            val initialChapters = listOf(
                // Biology
                ChapterEntity(subject = "Biology", chapterName = "Human Physiology", isCompleted = true, isImportant = true),
                ChapterEntity(subject = "Biology", chapterName = "Genetics and Evolution", isCompleted = false, isImportant = true),
                ChapterEntity(subject = "Biology", chapterName = "Cell Structure and Function", isCompleted = true, isImportant = false),
                ChapterEntity(subject = "Biology", chapterName = "Plant Physiology", isCompleted = false, isImportant = true),
                ChapterEntity(subject = "Biology", chapterName = "Ecology and Environment", isCompleted = false, isImportant = false),
                ChapterEntity(subject = "Biology", chapterName = "Biomolecules", isCompleted = true, isImportant = false),
                ChapterEntity(subject = "Biology", chapterName = "Structural Organisation in Animals", isCompleted = false, isImportant = false),
                ChapterEntity(subject = "Biology", chapterName = "Reproduction", isCompleted = false, isImportant = true),
                
                // Physics
                ChapterEntity(subject = "Physics", chapterName = "Electrostatics", isCompleted = false, isImportant = true),
                ChapterEntity(subject = "Physics", chapterName = "Current Electricity", isCompleted = true, isImportant = true),
                ChapterEntity(subject = "Physics", chapterName = "Ray Optics and Optical Instruments", isCompleted = false, isImportant = true),
                ChapterEntity(subject = "Physics", chapterName = "Thermodynamics", isCompleted = false, isImportant = false),
                ChapterEntity(subject = "Physics", chapterName = "Rotational Motion", isCompleted = false, isImportant = true),
                ChapterEntity(subject = "Physics", chapterName = "Kinematics", isCompleted = true, isImportant = false),
                ChapterEntity(subject = "Physics", chapterName = "Dual Nature of Matter", isCompleted = true, isImportant = false),
                ChapterEntity(subject = "Physics", chapterName = "Semiconductor Electronics", isCompleted = false, isImportant = true),

                // Chemistry
                ChapterEntity(subject = "Chemistry", chapterName = "Electrochemistry", isCompleted = true, isImportant = true),
                ChapterEntity(subject = "Chemistry", chapterName = "Alcohols Phenols and Ethers", isCompleted = false, isImportant = true),
                ChapterEntity(subject = "Chemistry", chapterName = "Chemical Bonding", isCompleted = true, isImportant = false),
                ChapterEntity(subject = "Chemistry", chapterName = "Coordination Compounds", isCompleted = false, isImportant = true),
                ChapterEntity(subject = "Chemistry", chapterName = "Aldehydes Ketones and Carboxylic Acids", isCompleted = false, isImportant = true),
                ChapterEntity(subject = "Chemistry", chapterName = "Thermodynamics & Thermochemistry", isCompleted = false, isImportant = false),
                ChapterEntity(subject = "Chemistry", chapterName = "Equilibrium", isCompleted = false, isImportant = true),
                ChapterEntity(subject = "Chemistry", chapterName = "Hydrocarbons", isCompleted = true, isImportant = false)
            )
            prepDao.insertChapters(initialChapters)
        }

        // Prepopulate profile if not exists
        val currentProfile = userProfile.firstOrNull()
        if (currentProfile == null) {
            prepDao.insertUserProfile(
                UserProfileEntity(
                    id = 1,
                    name = "Ganga",
                    dailyGoalHours = 8.0f,
                    currentStreak = 29,
                    longestStreak = 35,
                    lastActiveDate = "2026-07-17"
                )
            )
        }

        // Add some initial mock study logs to show in graphs and dashboard
        val initialLogs = prepDao.getAllStudyLogs().firstOrNull()
        if (initialLogs.isNullOrEmpty()) {
            prepDao.insertStudyLog(StudyLogEntity(date = "2026-07-12", durationSeconds = 18000, subject = "Biology")) // 5 hours
            prepDao.insertStudyLog(StudyLogEntity(date = "2026-07-13", durationSeconds = 21600, subject = "Physics")) // 6 hours
            prepDao.insertStudyLog(StudyLogEntity(date = "2026-07-14", durationSeconds = 25200, subject = "Chemistry")) // 7 hours
            prepDao.insertStudyLog(StudyLogEntity(date = "2026-07-15", durationSeconds = 14400, subject = "Biology")) // 4 hours
            prepDao.insertStudyLog(StudyLogEntity(date = "2026-07-16", durationSeconds = 28800, subject = "Physics")) // 8 hours
            prepDao.insertStudyLog(StudyLogEntity(date = "2026-07-17", durationSeconds = 24000, subject = "Chemistry")) // 6h 40m
        }

        // Add an initial mock test result to show in mock test lists
        val initialTests = prepDao.getAllMockTests().firstOrNull()
        if (initialTests.isNullOrEmpty()) {
            prepDao.insertMockTest(
                MockTestEntity(
                    testName = "Full Syllabus Mock Test #1",
                    date = "2026-07-10",
                    score = 635,
                    biologyScore = 340,
                    physicsScore = 145,
                    chemistryScore = 150,
                    notes = "Great job on Biology! Need to improve rotational physics."
                )
            )
            prepDao.insertMockTest(
                MockTestEntity(
                    testName = "Physics & Chemistry Unit Test",
                    date = "2026-07-15",
                    score = 280, // out of maybe 360? Let's keep it as scores out of 720
                    biologyScore = 0,
                    physicsScore = 140,
                    chemistryScore = 140,
                    notes = "Balanced performance. Time management was much better."
                )
            )
        }
    }
}
