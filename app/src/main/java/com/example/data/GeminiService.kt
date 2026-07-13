package com.example.data

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiService {
    private const val TAG = "GeminiService"
    
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private const val MODEL_NAME = "gemini-3.5-flash"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL_NAME:generateContent"

    suspend fun getJourneySuggestions(
        userName: String,
        currentCity: City,
        userQuery: String,
        favoritesList: List<FavoritePlace> = emptyList()
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e(TAG, "Gemini API key is not set or placeholder!")
            return@withContext getOfflineResponse(userQuery, currentCity, userName)
        }

        val favoritesText = if (favoritesList.isEmpty()) {
            "No favorite locations saved yet."
        } else {
            favoritesList.joinToString { "${it.label} is at ${it.stationName}" }
        }

        val systemInstruction = """
            You are the Elite Drive Journey Assistant, a smart, polite, and highly helpful transport AI assistant for commuters in Kumasi and Accra, Ghana.
            Your purpose is to predict travel habits, suggest optimal transit options, explain estimated fares, and answer public transport questions using local Ghanaian travel context.
            Commuters use:
            - Trotros (shared minibus vans, the most popular mode)
            - Okadas (motorcycle taxis, fast but higher fare, great for avoiding heavy traffic)
            - Shared/Chartered Taxis (premium, comfortable)
            - Buses (VIP Terminal, metro, large buses)
            
            Current context:
            - User Name: $userName
            - Current Selected City: ${currentCity.displayName}
            - User Favorites: $favoritesText
            
            Always keep your answers concise, practical, and tailored to Ghanaian transport. 
            Feel free to use friendly Ghanaian expressions like 'Akwaaba', 'Chale', and specify fares in Ghanaian Cedis (GH₵).
            Highlight details like walking times to nearest stations and transport crowd levels.
        """.trimIndent()

        try {
            val jsonRequest = JSONObject().apply {
                put("contents", JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply { put("text", userQuery) })
                        })
                    })
                })
                put("systemInstruction", JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply { put("text", systemInstruction) })
                    })
                })
                put("generationConfig", JSONObject().apply {
                    put("temperature", 0.7)
                    put("maxOutputTokens", 500)
                })
            }

            val requestBody = jsonRequest.toString().toRequestBody("application/json".toMediaType())
            val requestUrl = "$BASE_URL?key=$apiKey"

            val request = Request.Builder()
                .url(requestUrl)
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errorBody = response.body?.string() ?: ""
                    Log.e(TAG, "API call failed: Code ${response.code}, Body: $errorBody")
                    return@withContext getOfflineResponse(userQuery, currentCity, userName)
                }

                val responseBody = response.body?.string() ?: ""
                val jsonResponse = JSONObject(responseBody)
                val candidates = jsonResponse.getJSONArray("candidates")
                if (candidates.length() > 0) {
                    val content = candidates.getJSONObject(0).getJSONObject("content")
                    val parts = content.getJSONArray("parts")
                    if (parts.length() > 0) {
                        return@withContext parts.getJSONObject(0).getString("text")
                    }
                }
                "No suggestions received from Elite Assistant. Please check your network connection."
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during Gemini API call: ${e.message}", e)
            getOfflineResponse(userQuery, currentCity, userName)
        }
    }

    private fun getOfflineResponse(query: String, city: City, name: String): String {
        val q = query.lowercase()
        return when {
            q.contains("knust") || q.contains("tech") -> {
                "Good morning, $name!\n\nBased on your travel habits in Kumasi, you usually head towards KNUST Tech Junction. " +
                        "The nearest station is Kejetia Terminal (250m away). A Trotro is waiting to depart right now. " +
                        "Estimated fare: GH₵8.00. Travel time is around 15 minutes."
            }
            q.contains("circle") || q.contains("vip") -> {
                "Hello, $name!\n\nFor Circle VIP Terminal in Accra: It's very busy right now with red crowd level. " +
                        "A Trotro or Taxi is available. Estimated fare is GH₵12.00. It's best to walk 5 minutes or pick an Okada to bypass traffic."
            }
            q.contains("madina") -> {
                "Chale! Travelling to Madina from Accra Circle typically costs GH₵12.00 by Trotro or GH₵22.00 by Okada. " +
                        "Madina is currently experiencing heavy crowd levels (🟡 Yellow-Red) due to peak hour traffic. Be safe!"
            }
            else -> {
                "Hello, $name! Welcome to Elite Drive in ${city.displayName}.\n\n" +
                        "I can help you navigate Kumasi and Accra! Ask me about:\n" +
                        "- How to get to your destination from Kejetia or Circle\n" +
                        "- Estimated fares for Trotro, Okada, Taxis, or Buses\n" +
                        "- Dynamic crowd levels and route traffic advisory\n\n" +
                        "(Note: Working in smart offline mode. Enter your Gemini API key in the Secrets Panel to enable real-time generative answers!)"
            }
        }
    }
}
