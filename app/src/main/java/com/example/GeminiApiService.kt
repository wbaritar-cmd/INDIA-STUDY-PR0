package com.example

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.http.Path
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.booleanOrNull
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory

@Serializable
data class GenerateContentRequest(
    val contents: List<Content>,
    @SerialName("system_instruction") val systemInstruction: Content? = null
)

@Serializable
data class Content(
    val parts: List<Part>
)

@Serializable
data class Part(
    val text: String? = null
)

@Serializable
data class GenerateContentResponse(
    val candidates: List<Candidate>? = null
)

@Serializable
data class Candidate(
    val content: Content? = null
)

@Serializable
data class GenerateVideosRequest(
    val prompt: String,
    val config: VeoConfig? = null
)

@Serializable
data class VeoConfig(
    val numberOfVideos: Int? = null,
    val resolution: String? = null,
    val aspectRatio: String? = null
)

interface GeminiApiService {
    @POST("v1beta/models/gemini-2.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse

    @POST("v1beta/models/{model}:generateVideos")
    suspend fun generateVideos(
        @Path("model") model: String,
        @Query("key") apiKey: String,
        @Body request: GenerateVideosRequest
    ): JsonObject

    @retrofit2.http.GET("v1beta/{name}")
    suspend fun getOperation(
        @retrofit2.http.Path(value = "name", encoded = true) name: String,
        @Query("key") apiKey: String
    ): JsonObject
}

object RetrofitClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .writeTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .build()

    val service: GeminiApiService by lazy {
        val json = Json { ignoreUnknownKeys = true }
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
        retrofit.create(GeminiApiService::class.java)
    }
}

suspend fun generateImportantQuestions(board: String, className: String, subject: String, chapter: String, unit: String): String = withContext(Dispatchers.IO) {
    val apiKey = BuildConfig.GEMINI_API_KEY
    if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
        return@withContext "API Key is missing. Please configure it in the Secrets panel."
    }
    
    val systemPrompt = """
        You are an expert AI teacher for Indian Education Boards.
        CRITICAL RULE: You MUST provide the output in the PRIMARY LOCAL LANGUAGE of the specified board.
        For example:
        - West Bengal Board -> BENGALI
        - Maharashtra Board -> MARATHI
        - Gujarat Board -> GUJARATI
        - CBSE/UP/Bihar/MP -> HINDI
        - Tamil Nadu -> TAMIL
        - Kerala -> MALAYALAM
        (Unless the subject itself is an English language subject).
        Provide rich, detailed commentary and encouragement in that specific local language.
        Use the latest syllabus, exam pattern, marking scheme, and chapter list of the specified board.
        Generate a list of 5-10 highly important questions and their detailed answers for the given Subject, Class, Chapter, and Unit of that Board.
    """.trimIndent()

    val prompt = "Board: $board\nClass: $className\nSubject: $subject\nChapter: $chapter\nUnit: $unit"

    val request = GenerateContentRequest(
        contents = listOf(Content(
            parts = listOf(Part(text = prompt))
        )),
        systemInstruction = Content(
            parts = listOf(Part(text = systemPrompt))
        )
    )
    
    try {
        val response = RetrofitClient.service.generateContent(apiKey, request)
        response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: "No response received."
    } catch (e: Exception) {
        "Error: ${e.message}"
    }
}

@Serializable
data class MockTestQuestion(
    val question: String,
    val options: List<String>,
    val correctOptionIndex: Int,
    val explanation: String
)

@Serializable
data class MockTest(
    val questions: List<MockTestQuestion>
)

suspend fun generateMockTest(board: String, className: String, subject: String, chapter: String, unit: String): MockTest? = withContext(Dispatchers.IO) {
    val apiKey = BuildConfig.GEMINI_API_KEY
    if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
        return@withContext null
    }

    val systemPrompt = """
        You are an expert examiner for the specified Indian Education Board.
        Create a timed mock test (5 multiple choice questions) for the given Subject, Class, Chapter, and Unit.
        The questions and options MUST be in the primary local language of the board (e.g. Bengali for West Bengal Board, Hindi for CBSE).
        
        Respond ONLY with a valid JSON object matching this schema:
        {
          "questions": [
            {
              "question": "String (The question text)",
              "options": ["String", "String", "String", "String"],
              "correctOptionIndex": Int (0 to 3),
              "explanation": "String (Why the answer is correct)"
            }
          ]
        }
        Do not use markdown formatting like ```json in the output. Just raw JSON.
    """.trimIndent()

    val prompt = "Board: $board\nClass: $className\nSubject: $subject\nChapter: $chapter\nUnit: $unit"

    val request = GenerateContentRequest(
        contents = listOf(Content(
            parts = listOf(Part(text = prompt))
        )),
        systemInstruction = Content(
            parts = listOf(Part(text = systemPrompt))
        )
    )
    
    try {
        val response = RetrofitClient.service.generateContent(apiKey, request)
        val jsonString = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: ""
        val json = Json { ignoreUnknownKeys = true; isLenient = true }
        json.decodeFromString<MockTest>(jsonString.trim('`', '\n', ' ', 'j', 's', 'o', 'n'))
    } catch (e: Exception) {
        null
    }
}

@Serializable
data class VideoRecommendation(
    val title: String,
    val description: String,
    val duration: String,
    val language: String,
    val search_query: String
)

@Serializable
data class VideoRecommendationsList(
    val videos: List<VideoRecommendation>
)

suspend fun generateVideoRecommendations(board: String, className: String, subject: String, chapter: String, unit: String): List<VideoRecommendation> = withContext(Dispatchers.IO) {
    val apiKey = BuildConfig.GEMINI_API_KEY
    if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
        return@withContext emptyList()
    }
    
    val systemPrompt = """
        You are an educational content curator.
        Recommend 3-5 real or highly plausible educational YouTube videos for the given subject, class, chapter, and unit of the specified Indian Board.
        The videos should be in the primary local language of the board (e.g. Bengali for West Bengal Board, Hindi for CBSE).
        Respond ONLY with a valid JSON object matching this schema:
        {
          "videos": [
            {
              "title": "String",
              "description": "String",
              "duration": "String (e.g., '15:30')",
              "language": "String",
              "search_query": "String (best YouTube search query to find this video)"
            }
          ]
        }
        Do not use markdown formatting like ```json in the output. Just raw JSON.
    """.trimIndent()

    val prompt = "Board: $board\nClass: $className\nSubject: $subject\nChapter: $chapter\nUnit: $unit"

    val request = GenerateContentRequest(
        contents = listOf(Content(
            parts = listOf(Part(text = prompt))
        )),
        systemInstruction = Content(
            parts = listOf(Part(text = systemPrompt))
        )
    )
    
    try {
        val response = RetrofitClient.service.generateContent(apiKey, request)
        val jsonString = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: ""
        // Parse the JSON string
        val json = Json { ignoreUnknownKeys = true; isLenient = true }
        json.decodeFromString<VideoRecommendationsList>(jsonString.trim('`', '\n', ' ', 'j', 's', 'o', 'n')).videos
    } catch (e: Exception) {
        emptyList()
    }
}

@Serializable
data class AnimatedScene(
    val id: Int,
    val visual_emoji: String,
    val visual_description: String,
    val narrator_text: String
)

@Serializable
data class AnimatedLesson(
    val title: String,
    val scenes: List<AnimatedScene>
)

suspend fun generateVeoVideo(board: String, className: String, subject: String, chapter: String, unit: String): String? = withContext(Dispatchers.IO) {
    val apiKey = BuildConfig.GEMINI_API_KEY
    if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
        return@withContext null
    }

    val lang = when {
        board.contains("CBSE") || board.contains("UP") || board.contains("Bihar") -> "Hindi"
        board.contains("West Bengal") -> "Bengali"
        board.contains("Maharashtra") -> "Marathi"
        board.contains("Gujarat") -> "Gujarati"
        else -> "local language"
    }

    val prompt = "A short, cartoon-style educational animation explaining $chapter ($unit) of $subject for class $className. The style should be vibrant and child-friendly. Include clear on-screen text in $lang explaining the key concepts."

    val request = GenerateVideosRequest(
        prompt = prompt,
        config = VeoConfig(
            numberOfVideos = 1,
            aspectRatio = "16:9",
            resolution = "1080p"
        )
    )

    try {
        val initialResponse = RetrofitClient.service.generateVideos(
            model = "veo-3.1-fast-generate-preview",
            apiKey = apiKey,
            request = request
        )
        
        var operationName = initialResponse["name"]?.jsonPrimitive?.content
            ?: return@withContext null
            
        // The API returns the operation name as "operations/{id}".
        // Retrofit @Path encoded=true handles it, but let's just make sure we extract just the name if needed.
        if (operationName.startsWith("operations/")) {
            operationName = operationName.substringAfter("operations/")
        }

        var done = false
        var attempts = 0
        while (!done && attempts < 30) { // Max 30 attempts * 5s = 150 seconds wait
            kotlinx.coroutines.delay(5000)
            val operation = RetrofitClient.service.getOperation("operations/$operationName", apiKey)
            done = operation["done"]?.jsonPrimitive?.booleanOrNull ?: false
            
            if (done) {
                val responseObj = operation["response"]?.jsonObject
                val videosArray = responseObj?.get("generatedVideos")?.jsonArray
                val videoObj = videosArray?.getOrNull(0)?.jsonObject?.get("video")?.jsonObject
                return@withContext videoObj?.get("uri")?.jsonPrimitive?.content
            }
            attempts++
        }
        null
    } catch (e: Exception) {
        null
    }
}

