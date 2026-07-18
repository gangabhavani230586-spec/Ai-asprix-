package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chapters")
data class ChapterEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subject: String, // "Biology", "Physics", "Chemistry"
    val chapterName: String,
    val isCompleted: Boolean = false,
    val isImportant: Boolean = false
)

@Entity(tableName = "study_logs")
data class StudyLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String, // "YYYY-MM-DD"
    val durationSeconds: Long,
    val subject: String // "Biology", "Physics", "Chemistry", "General"
)

@Entity(tableName = "mock_tests")
data class MockTestEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val testName: String,
    val date: String, // "YYYY-MM-DD"
    val score: Int, // e.g. 620 (max 720)
    val biologyScore: Int = 0,
    val physicsScore: Int = 0,
    val chemistryScore: Int = 0,
    val notes: String = ""
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sender: String, // "user", "ai"
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

// Dedicated chat history for the supportive friend chatbot
@Entity(tableName = "friend_chat_messages")
data class FriendChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sender: String, // "user", "friend"
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

// Custom study materials uploaded by students (PDFs, Images, Notes, Question Banks, Strategy Guides)
@Entity(tableName = "user_materials")
data class UserMaterialEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val category: String, // "Notes", "Study Material", "Strategy", "Question Bank"
    val subject: String,  // "Biology", "Physics", "Chemistry", "General"
    val fileUri: String,  // Uri or simulated local path
    val dateAdded: String,// "YYYY-MM-DD"
    val fileSize: String, // e.g. "2.4 MB" or "840 KB"
    val fileType: String  // "PDF" or "Image"
)

@Entity(tableName = "revision_items")
data class RevisionItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String, // "YYYY-MM-DD"
    val taskDescription: String,
    val isCompleted: Boolean = false,
    val subject: String // "Biology", "Physics", "Chemistry"
)

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1, // Single row
    val name: String = "Ganga",
    val dailyGoalHours: Float = 8.0f,
    val currentStreak: Int = 29,
    val longestStreak: Int = 35,
    val lastActiveDate: String = "2026-07-17"
)

@Entity(tableName = "wrong_answers")
data class WrongAnswerEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val questionId: Int,
    val subject: String,
    val chapter: String,
    val questionText: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctAnswer: String, // e.g., "A", "B" etc.
    val explanation: String,
    val userSelectedAnswer: String, // what they actually answered
    val dateAdded: String, // "YYYY-MM-DD"
    val reviewCount: Int = 0
)

