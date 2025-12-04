package com.example.foody.UTILS.AI

import com.example.foody.BuildConfig
import com.google.ai.client.generativeai.GenerativeModel

object AiModelProvider {
    fun getModel(): GenerativeModel = GenerativeModel(
        modelName = "gemini-1.5-flash",
        apiKey = BuildConfig.GEMINI_API_KEY
    )
}