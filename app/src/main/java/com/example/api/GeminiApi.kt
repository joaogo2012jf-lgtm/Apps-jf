package com.example.api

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

object GeminiApi {
    private const val TAG = "GeminiApi"
    
    // Using gemini-3.5-flash as the default model according to rules
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val mediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun generateContent(prompt: String, systemInstruction: String? = null): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e(TAG, "Gemini API key is holding default/placeholder values.")
            return@withContext "Erro: A chave de API do Gemini não está configurada. Por favor, adicione sua chave de API nos Segredos (Secrets) do AI Studio."
        }

        try {
            // Build the standard request payload using JSONObject
            val requestJson = JSONObject()
            
            // Contents list
            val contentsArray = JSONArray()
            val contentObj = JSONObject()
            contentObj.put("role", "user")
            
            val partsArray = JSONArray()
            val partObj = JSONObject()
            partObj.put("text", prompt)
            partsArray.put(partObj)
            
            contentObj.put("parts", partsArray)
            contentsArray.put(contentObj)
            
            requestJson.put("contents", contentsArray)

            // System Instruction configuration if provided
            if (systemInstruction != null) {
                val sysInstructionObj = JSONObject()
                val sysPartsArray = JSONArray()
                val sysPartObj = JSONObject()
                sysPartObj.put("text", systemInstruction)
                sysPartsArray.put(sysPartObj)
                sysInstructionObj.put("parts", sysPartsArray)
                requestJson.put("systemInstruction", sysInstructionObj)
            }

            // Temperature / parameters
            val generationConfig = JSONObject()
            generationConfig.put("temperature", 0.7)
            requestJson.put("generationConfig", generationConfig)

            val requestBodyString = requestJson.toString()
            Log.d(TAG, "Request payload: $requestBodyString")

            val urlWithKey = "$BASE_URL?key=$apiKey"
            val requestBody = requestBodyString.toRequestBody(mediaType)
            val request = Request.Builder()
                .url(urlWithKey)
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                val responseBody = response.body?.string()
                Log.d(TAG, "Response code: ${response.code}, body: $responseBody")

                if (!response.isSuccessful || responseBody == null) {
                    return@withContext "Erro de API: Servidor retornou código ${response.code}"
                }

                val jsonResponse = JSONObject(responseBody)
                val candidates = jsonResponse.optJSONArray("candidates")
                if (candidates == null || candidates.length() == 0) {
                    return@withContext "Nenhuma resposta gerada pela inteligência artificial. Tente novamente."
                }

                val candidate = candidates.getJSONObject(0)
                val responseContent = candidate.optJSONObject("content")
                val parts = responseContent?.optJSONArray("parts")
                if (parts == null || parts.length() == 0) {
                    return@withContext "Não foi possível extrair a resposta do modelo."
                }

                return@withContext parts.getJSONObject(0).optString("text", "Sem texto de resposta.")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during API request", e)
            return@withContext "Falha na conexão: ${e.localizedMessage ?: "Erro desconhecido. Por favor, verifique sua rede."}"
        }
    }
}
