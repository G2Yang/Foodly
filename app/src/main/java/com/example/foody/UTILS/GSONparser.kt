package com.example.foody.UTILS
import com.example.foody.Model.RecetaModel
import com.google.gson.Gson


fun parsearRespuestaJson(json: String): RecetaModel? {
    return try {
        Gson().fromJson(json, RecetaModel::class.java)
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}
