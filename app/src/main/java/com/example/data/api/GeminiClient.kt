package com.example.data.api

import android.content.Context
import android.util.Base64
import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
    @Json(name = "contents") val contents: List<Content>,
    @Json(name = "generationConfig") val generationConfig: GenerationConfig? = null,
    @Json(name = "systemInstruction") val systemInstruction: Content? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    @Json(name = "parts") val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class Part(
    @Json(name = "text") val text: String? = null,
    @Json(name = "inlineData") val inlineData: InlineData? = null
)

@JsonClass(generateAdapter = true)
data class InlineData(
    @Json(name = "mimeType") val mimeType: String,
    @Json(name = "data") val data: String
)

@JsonClass(generateAdapter = true)
data class GenerationConfig(
    @Json(name = "temperature") val temperature: Float? = null,
    @Json(name = "imageConfig") val imageConfig: ImageConfig? = null,
    @Json(name = "responseModalities") val responseModalities: List<String>? = null
)

@JsonClass(generateAdapter = true)
data class ImageConfig(
    @Json(name = "aspectRatio") val aspectRatio: String,
    @Json(name = "imageSize") val imageSize: String
)

@JsonClass(generateAdapter = true)
data class GenerateContentResponse(
    @Json(name = "candidates") val candidates: List<Candidate>? = null
)

@JsonClass(generateAdapter = true)
data class Candidate(
    @Json(name = "content") val content: Content? = null
)

interface GeminiApiService {
    @POST("v1beta/models/{model}:generateContent")
    suspend fun generateContent(
        @Path("model") model: String,
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object RetrofitClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    val service: GeminiApiService by lazy {
        val moshi = Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
        retrofit.create(GeminiApiService::class.java)
    }
}

object GeminiHelper {
    private const val TAG = "GeminiHelper"

    // Model Constants
    const val MODEL_FLASH = "gemini-3.5-flash"
    const val MODEL_PRO = "gemini-3.1-pro-preview"
    const val MODEL_LITE = "gemini-3.1-flash-lite-preview"
    const val MODEL_IMAGE = "gemini-3-pro-image-preview"

    private fun getApiKey(): String {
        return try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }
    }

    suspend fun generateText(
        prompt: String,
        model: String = MODEL_FLASH,
        systemInstruction: String? = null
    ): String {
        val apiKey = getApiKey()
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return "Please configure your GEMINI_API_KEY in the Secrets Panel."
        }

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            systemInstruction = systemInstruction?.let { Content(parts = listOf(Part(text = it))) }
        )

        return try {
            val response = RetrofitClient.service.generateContent(model, apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "No response from AI."
        } catch (e: Exception) {
            Log.e(TAG, "Error generating text", e)
            "Error: ${e.localizedMessage}"
        }
    }

    suspend fun generateChatResponse(
        history: List<Pair<String, Boolean>>, // Pair of <MessageText, IsUser>
        newMessage: String,
        model: String = MODEL_FLASH,
        systemInstruction: String? = "You are a friendly, expert AI Productivity Coach."
    ): String {
        val apiKey = getApiKey()
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return "Please configure your GEMINI_API_KEY in the Secrets Panel."
        }

        // Construct complete chat history
        val contents = mutableListOf<Content>()
        for (turn in history) {
            contents.add(
                Content(
                    parts = listOf(Part(text = turn.first))
                )
            )
        }
        // Add the new user message
        contents.add(Content(parts = listOf(Part(text = newMessage))))

        val request = GenerateContentRequest(
            contents = contents,
            systemInstruction = systemInstruction?.let { Content(parts = listOf(Part(text = it))) }
        )

        return try {
            val response = RetrofitClient.service.generateContent(model, apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "No response from AI."
        } catch (e: Exception) {
            Log.e(TAG, "Error generating chat response", e)
            "Error: ${e.localizedMessage}"
        }
    }

    suspend fun generateGoalVisionImage(
        context: Context,
        goalTitle: String,
        goalDescription: String,
        size: String = "1K" // "1K", "2K", "4K"
    ): String {
        val apiKey = getApiKey()
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return "API_KEY_MISSING"
        }

        val prompt = "Create a stunning, motivational, highly detailed aesthetic visualization / vision board for the productivity goal: '$goalTitle'. Goal description: '$goalDescription'. Style: Modern graphic, colorful, elegant, inspiring."

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            generationConfig = GenerationConfig(
                imageConfig = ImageConfig(aspectRatio = "1:1", imageSize = size),
                responseModalities = listOf("TEXT", "IMAGE")
            )
        )

        return try {
            val response = RetrofitClient.service.generateContent(MODEL_IMAGE, apiKey, request)
            
            // Search candidates for image data
            var base64Data: String? = null
            var mimeType = "image/png"

            response.candidates?.forEach { candidate ->
                candidate.content?.parts?.forEach { part ->
                    part.inlineData?.let { inline ->
                        if (inline.mimeType.startsWith("image/")) {
                            base64Data = inline.data
                            mimeType = inline.mimeType
                        }
                    }
                }
            }

            if (base64Data != null) {
                // Save base64 image to local storage
                val fileName = "img_goal_${System.currentTimeMillis()}.${if (mimeType.contains("jpeg")) "jpg" else "png"}"
                val file = File(context.filesDir, fileName)
                val bytes = Base64.decode(base64Data, Base64.DEFAULT)
                
                FileOutputStream(file).use { fos ->
                    fos.write(bytes)
                }
                file.absolutePath
            } else {
                "IMAGE_DATA_MISSING"
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error generating image", e)
            "Error: ${e.localizedMessage}"
        }
    }
}
