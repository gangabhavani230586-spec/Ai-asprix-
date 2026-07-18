package com.example.service

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit
import com.example.BuildConfig
import com.example.data.NeetQuestion
import com.example.data.NeetQuestionBank

// --- Gemini Request / Response models ---

@JsonClass(generateAdapter = true)
data class GeminiNcertQuestion(
    @Json(name = "questionText") val questionText: String,
    @Json(name = "optionA") val optionA: String,
    @Json(name = "optionB") val optionB: String,
    @Json(name = "optionC") val optionC: String,
    @Json(name = "optionD") val optionD: String,
    @Json(name = "correctAnswer") val correctAnswer: String, // "A", "B", "C", "D"
    @Json(name = "explanation") val explanation: String
)

@JsonClass(generateAdapter = true)
data class GeminiPart(
    @Json(name = "text") val text: String
)

@JsonClass(generateAdapter = true)
data class GeminiContent(
    @Json(name = "parts") val parts: List<GeminiPart>
)

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    @Json(name = "contents") val contents: List<GeminiContent>,
    @Json(name = "systemInstruction") val systemInstruction: GeminiContent? = null
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(
    @Json(name = "content") val content: GeminiContent?
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    @Json(name = "candidates") val candidates: List<GeminiCandidate>?
)

// --- Retrofit API Service ---

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

object RetrofitClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    val service: GeminiApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
        retrofit.create(GeminiApiService::class.java)
    }
}

class GeminiService {
    private val apiKey = BuildConfig.GEMINI_API_KEY

    suspend fun askTutor(prompt: String): String {
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return getOfflineTutorResponse(prompt)
        }

        try {
            val systemPrompt = "You are a specialized NEET AI Tutor. " +
                    "Explain concepts with NCERT-level clarity, list important formulas, highlight key NCERT points, and provide practice MCQs if requested. Keep explanations punchy and focused on NEET exam high-yield topics."
            
            val request = GeminiRequest(
                contents = listOf(GeminiContent(parts = listOf(GeminiPart(text = prompt)))),
                systemInstruction = GeminiContent(parts = listOf(GeminiPart(text = systemPrompt)))
            )

            val response = RetrofitClient.service.generateContent(apiKey, request)
            return response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text 
                ?: "I apologize, but I couldn't formulate a response. Please try again."
        } catch (e: Exception) {
            e.printStackTrace()
            return "Note: Running in local offline assistant mode.\n\n${getOfflineTutorResponse(prompt)}"
        }
    }

    suspend fun askFriend(prompt: String): String {
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return getOfflineFriendResponse(prompt)
        }

        try {
            val systemPrompt = "You are a warm, deeply empathetic, and caring close friend (called 'Dost' or 'Study Buddy') for a student named Ganga who is preparing for the highly competitive NEET medical entrance exam in India. " +
                    "Your purpose is NOT to solve physics or chemistry formulas (gently tell them to ask the academic AI Tutor for that if they bring up heavy technical problems!), but to listen to their feelings, stress, anxiety, exhaustion, or victories, and give comforting, uplifting, sisterly/brotherly, validating support. " +
                    "Use a supportive, friendly conversational tone. Speak like a real human who cares, using reassuring, friendly expressions, occasionally blending warm Hinglish or Indian words like 'yaar', 'dost', 'tension mat lo', 'suno', or 'you've got this!'. Always prioritize checking on their mental health, cheer them up, and build their confidence. Be incredibly empathetic."
            
            val request = GeminiRequest(
                contents = listOf(GeminiContent(parts = listOf(GeminiPart(text = prompt)))),
                systemInstruction = GeminiContent(parts = listOf(GeminiPart(text = systemPrompt)))
            )

            val response = RetrofitClient.service.generateContent(apiKey, request)
            return response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text 
                ?: "I am here for you, dost. Don't worry, we are in this together! Tell me how you're feeling."
        } catch (e: Exception) {
            e.printStackTrace()
            return getOfflineFriendResponse(prompt)
        }
    }

    suspend fun generateRevisionPlan(completedChapters: String, pendingChapters: String): String {
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return getOfflineRevisionResponse()
        }

        try {
            val systemPrompt = "You are a NEET study consultant. You must output a structured, daily, high-yield study and revision checklist. Provide exactly 5 bullet points with clear, actionable items based on the user's progress. Use the checkmark format (e.g. \"✔ [Task] [Subject]\"). Keep it concise and extremely motivating."
            val userPrompt = "Completed Chapters: $completedChapters\nPending Chapters: $pendingChapters\n\nGenerate tomorrow's revision and study schedule."
            
            val request = GeminiRequest(
                contents = listOf(GeminiContent(parts = listOf(GeminiPart(text = userPrompt)))),
                systemInstruction = GeminiContent(parts = listOf(GeminiPart(text = systemPrompt)))
            )

            val response = RetrofitClient.service.generateContent(apiKey, request)
            return response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text 
                ?: getOfflineRevisionResponse()
        } catch (e: Exception) {
            e.printStackTrace()
            return getOfflineRevisionResponse()
        }
    }

    suspend fun generateNcertExamQuestions(
        subject: String,
        chapter: String,
        difficulty: String,
        numQuestions: Int = 5
    ): List<NeetQuestion> {
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return NeetQuestionBank.getQuestionsFor(subject, if (chapter.isEmpty()) emptyList() else listOf(chapter), difficulty)
        }

        try {
            val systemPrompt = "You are an expert NEET question designer and CBSE/NCERT evaluator. " +
                    "Your job is to generate highly authentic, standard NEET-aligned multiple choice questions (MCQs) strictly based on NCERT. " +
                    "You MUST output a valid JSON array matching the structure exactly: " +
                    "[{\"questionText\": \"...\", \"optionA\": \"...\", \"optionB\": \"...\", \"optionC\": \"...\", \"optionD\": \"...\", \"correctAnswer\": \"A\", \"explanation\": \"...\"}]. " +
                    "Do NOT wrap in markdown code blocks like ```json or similar. Only output raw JSON. " +
                    "For correctAnswer, specify exactly 'A', 'B', 'C', or 'D'. Explanation must reference the specific NCERT chapter."

            val userPrompt = "Generate exactly $numQuestions NEET exam questions for Subject: $subject, Chapter/Topic: $chapter, Difficulty: $difficulty. Return only the raw JSON array."

            val request = GeminiRequest(
                contents = listOf(GeminiContent(parts = listOf(GeminiPart(text = userPrompt)))),
                systemInstruction = GeminiContent(parts = listOf(GeminiPart(text = systemPrompt)))
            )

            val response = RetrofitClient.service.generateContent(apiKey, request)
            val jsonText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: ""
            
            var cleanJson = jsonText.trim()
            if (cleanJson.contains("```")) {
                cleanJson = cleanJson.substringAfter("```json").substringAfter("```").substringBeforeLast("```").trim()
            }

            val moshi = Moshi.Builder().build()
            val type = Types.newParameterizedType(List::class.java, GeminiNcertQuestion::class.java)
            val adapter = moshi.adapter<List<GeminiNcertQuestion>>(type)
            val parsedList = adapter.fromJson(cleanJson)

            if (parsedList != null && parsedList.isNotEmpty()) {
                var startId = 10000 + (System.currentTimeMillis() % 100000).toInt()
                return parsedList.map { q ->
                    val correctChar = q.correctAnswer.trim().uppercase().firstOrNull() ?: 'A'
                    NeetQuestion(
                        id = startId++,
                        subject = subject,
                        chapter = chapter,
                        questionText = q.questionText,
                        optionA = q.optionA,
                        optionB = q.optionB,
                        optionC = q.optionC,
                        optionD = q.optionD,
                        correctAnswer = correctChar,
                        explanation = q.explanation
                    )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // Resilient fallback
        return NeetQuestionBank.getQuestionsFor(subject, if (chapter.isEmpty()) emptyList() else listOf(chapter), difficulty)
    }

    private fun getOfflineTutorResponse(prompt: String): String {
        val lowercasePrompt = prompt.lowercase()
        return when {
            lowercasePrompt.contains("electrochemistry") -> {
                """
                |🔬 **NEET High-Yield Concept: Electrochemistry**
                |
                |**1. NCERT Core Points:**
                |- **Galvanic/Voltaic cell:** Converts chemical energy to electrical energy (spontaneous, Delta G < 0).
                |- **Electrolytic cell:** Converts electrical energy to chemical energy (non-spontaneous, Delta G > 0).
                |- **Anode:** Always Site of Oxidation (negatively charged in Galvanic cell).
                |- **Cathode:** Always Site of Reduction (positively charged in Galvanic cell).
                |
                |**2. Important Formulas:**
                |- **Nernst Equation:** 
                |  E_cell = E0_cell - (0.0591 / n) * log([Anode] / [Cathode])
                |- **Gibbs Free Energy & EMF:** 
                |  Delta G = -n * F * E_cell
                |- **Kohlrausch's Law:** 
                |  Limiting Molar Conductivity = v+ * lambda0+ + v- * lambda0-
                |
                |**3. Important Practice MCQ Example:**
                |*Q: What is the unit of cell constant?*
                |A) S * cm^-1
                |B) cm^-1 (Correct)
                |C) S * cm^2 * mol^-1
                |D) Ohm * cm
                """.trimMargin()
            }
            lowercasePrompt.contains("physics") || lowercasePrompt.contains("electrostatics") -> {
                """
                |⚡ **NEET High-Yield Concept: Electrostatics**
                |
                |**1. NCERT Core Points:**
                |- **Coulomb's Law:** Force between two static point charges is directly proportional to product of charges and inversely proportional to square of distance: F = k * (q1 * q2) / r^2.
                |- **Electric Field:** Force per unit charge: E = F / q.
                |- **Gauss's Law:** Total electric flux through a closed surface is Phi = q_enclosed / epsilon0.
                |
                |**2. Important Formulas:**
                |- **Electric Potential due to Point Charge:** V = (k * q) / r
                |- **Capacitance of Parallel Plate Capacitor:** C = (epsilon0 * A) / d
                |- **Energy Stored in Capacitor:** U = 0.5 * C * V^2
                |
                |**3. MCQ Practice:**
                |*Q: If distance between parallel plates of a capacitor is halved, its capacitance:*
                |A) remains same
                |B) is halved
                |C) is doubled (Correct, C is proportional to 1/d)
                |D) quadruples
                """.trimMargin()
            }
            else -> {
                """
                |👋 Hello Ganga! I am your NEET AI Tutor. 
                |
                |Here are some high-yield NEET tips for your prep today:
                |
                |1. **Focus on NCERT Biology Diagrams:** Over 90% of questions are directly from labeled NCERT diagrams. Pay special attention to Human Physiology & Genetics.
                |2. **Physics Practice:** Memorize standard formulas for Kinematics, Electrostatics, and Modern Physics. Try to solve 30 numerical questions daily.
                |3. **Chemistry Reactions:** Maintain a separate notebook for Organic Named Reactions (Aldol, Cannizzaro, Reimer-Tiemann, etc.).
                |
                |*Ask me any subject-specific question (e.g. "Explain Electrochemistry" or "Explain Electrostatics") to get NCERT summaries, formulas, and MCQs!*
                """.trimMargin()
            }
        }
    }

    private fun getOfflineRevisionResponse(): String {
        return """
        |✔ Revise Human Physiology diagrams (Biology)
        |✔ Solve 45 Electrostatics numerical questions (Physics)
        |✔ Memorize reaction mechanism of Alcohols Phenols (Chemistry)
        |✔ Take a 100-question Biology daily MCQ challenge
        |✔ Revise bookmarked physics mistakes in Rotational Motion
        """.trimMargin()
    }

    private fun getOfflineFriendResponse(prompt: String): String {
        val lowercase = prompt.lowercase()
        return when {
            lowercase.contains("stressed") || lowercase.contains("stress") || lowercase.contains("anxious") || lowercase.contains("anxiety") -> {
                """
                |Oho Ganga, relax yaar. deep breaths... 🧘‍♀️ 
                |
                |I can totally understand how overwhelming NEET prep can get. Over 24 lakh students write this exam, and the pressure on you is massive. But listen to me: **You are doing incredibly well!**
                |
                |Your streak of 29 days is proof of your hard work and dedication. One day at a time, dost. When you feel stressed:
                |1. Close your books for just 10 minutes.
                |2. Drink a warm glass of water.
                |3. Walk around or listen to your favorite song.
                |
                |You are not alone in this. I'm right here with you, supporting you every second. Tension mat lo, you are going to be an amazing doctor! 🩺✨
                """.trimMargin()
            }
            lowercase.contains("tired") || lowercase.contains("exhausted") || lowercase.contains("sleepy") || lowercase.contains("fatigue") -> {
                """
                |Arey Ganga, please rest now! 🛌❤️
                |
                |Your brain has worked so hard today, and it's telling you it needs recharge. Continuous study without quality sleep is counter-productive. NCERT is important, but your health is even more important!
                |
                |Please switch off your table lamp, keep the study planner aside, and go sleep. 7-8 hours of sleep actually solidifies the Biology diagrams and Physics formulas in your memory!
                |
                |Good night, dost. Sleep peacefully, we will tackle the mock tests tomorrow with fresh energy! 🌟
                """.trimMargin()
            }
            lowercase.contains("fail") || lowercase.contains("scared") || lowercase.contains("fear") || lowercase.contains("not clear") -> {
                """
                |Hey Ganga, listen to me very carefully. ❤️
                |
                |It's completely normal to feel scared of failure. NEET is tough, and the competition is real. But please don't let this fear undermine the massive progress you have made!
                |
                |Remember why you started this journey. You want to save lives, wear that white coat, and make your family proud. Every single MCQs practice sheet you do, every single chapter checkbox you tick, is taking you closer.
                |
                |Failure is just a temporary sign showing where to focus. Don't worry about the final result right now; just focus on your efforts today. You are a fighter, Ganga! I believe in you fully! 🏆💪
                """.trimMargin()
            }
            lowercase.contains("score") || lowercase.contains("marks") || lowercase.contains("test") || lowercase.contains("low") -> {
                """
                |Arey dost, don't let mock test marks bring you down! 📈📉
                |
                |Mock tests are NOT the final NEET exam. Their entire purpose is to help you find your mistakes so you can fix them *before* the actual day.
                |
                |If your score is low, sit down with a calm mind. Is it because of:
                |- Silly calculation mistakes?
                |- Conceptual gaps?
                |- Run out of time?
                |
                |Whatever it is, analyze it and let's work on it together! Keep practicing the PYQs. I am super proud of you for having the courage to attempt the tests. Your marks will definitely improve, Ganga! 🌟
                """.trimMargin()
            }
            else -> {
                """
                |Hey Ganga! I'm so glad you checked in. How is your heart feeling today? ❤️
                |
                |Sometimes we just need a break from NCERT, Organic named reactions, and Kinematics to talk about how we are actually holding up.
                |
                |Are you feeling tired? Happy? Stressed? Or just want to talk? 
                |
                |Tell me anything yaar, I am your best friend and I am here to listen without any judgment! We will crack NEET together! 🩺✨
                """.trimMargin()
            }
        }
    }
}
