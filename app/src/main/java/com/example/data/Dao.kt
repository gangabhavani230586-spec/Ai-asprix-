package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PrepDao {
    // --- Chapters ---
    @Query("SELECT * FROM chapters ORDER BY subject, id")
    fun getAllChapters(): Flow<List<ChapterEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChapters(chapters: List<ChapterEntity>)

    @Query("UPDATE chapters SET isCompleted = :isCompleted WHERE id = :id")
    suspend fun updateChapterCompletion(id: Int, isCompleted: Boolean)

    @Query("SELECT COUNT(*) FROM chapters")
    suspend fun getChaptersCount(): Int

    // --- Study Logs ---
    @Query("SELECT * FROM study_logs ORDER BY date DESC, id DESC")
    fun getAllStudyLogs(): Flow<List<StudyLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudyLog(log: StudyLogEntity)

    @Query("DELETE FROM study_logs WHERE id = :id")
    suspend fun deleteStudyLog(id: Int)

    // --- Mock Tests ---
    @Query("SELECT * FROM mock_tests ORDER BY date DESC, id DESC")
    fun getAllMockTests(): Flow<List<MockTestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMockTest(test: MockTestEntity)

    @Query("DELETE FROM mock_tests WHERE id = :id")
    suspend fun deleteMockTest(id: Int)

    // --- Chat Messages ---
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    fun getAllChatMessages(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(message: ChatMessageEntity)

    @Query("DELETE FROM chat_messages")
    suspend fun clearChatMessages()

    // --- Revision Items ---
    @Query("SELECT * FROM revision_items WHERE date = :date ORDER BY id")
    fun getRevisionItemsForDate(date: String): Flow<List<RevisionItemEntity>>

    @Query("SELECT * FROM revision_items ORDER BY date DESC, id ASC")
    fun getAllRevisionItems(): Flow<List<RevisionItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRevisionItems(items: List<RevisionItemEntity>)

    @Query("UPDATE revision_items SET isCompleted = :isCompleted WHERE id = :id")
    suspend fun updateRevisionItemCompletion(id: Int, isCompleted: Boolean)

    @Query("DELETE FROM revision_items WHERE date = :date")
    suspend fun deleteRevisionItemsForDate(date: String)

    // --- User Profile ---
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun getUserProfile(): Flow<UserProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(profile: UserProfileEntity)

    // --- Friend Chat Messages ---
    @Query("SELECT * FROM friend_chat_messages ORDER BY timestamp ASC")
    fun getAllFriendChatMessages(): Flow<List<FriendChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFriendChatMessage(message: FriendChatMessageEntity)

    @Query("DELETE FROM friend_chat_messages")
    suspend fun clearFriendChatMessages()

    // --- User Materials ---
    @Query("SELECT * FROM user_materials ORDER BY dateAdded DESC, id DESC")
    fun getAllUserMaterials(): Flow<List<UserMaterialEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserMaterial(material: UserMaterialEntity)

    @Query("DELETE FROM user_materials WHERE id = :id")
    suspend fun deleteUserMaterial(id: Int)

    // --- Wrong Answers Notebook ---
    @Query("SELECT * FROM wrong_answers ORDER BY dateAdded DESC, id DESC")
    fun getAllWrongAnswers(): Flow<List<WrongAnswerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWrongAnswer(item: WrongAnswerEntity)

    @Query("DELETE FROM wrong_answers WHERE id = :id")
    suspend fun deleteWrongAnswer(id: Int)

    @Query("UPDATE wrong_answers SET reviewCount = reviewCount + 1 WHERE id = :id")
    suspend fun incrementWrongAnswerReviewCount(id: Int)

    @Query("DELETE FROM wrong_answers")
    suspend fun clearAllWrongAnswers()
}
