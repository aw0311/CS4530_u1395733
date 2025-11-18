package com.example.funfacts.data

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

class FactAPI() {
    private val client = HttpClient(Android) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
            })
        }
    }
    suspend fun getRandomFact(): APIFact {
        return client.get("https://uselessfacts.jsph.pl//api/v2/facts/random").body()
    }
}

@Serializable
data class APIFact(
    val text: String,
    val url: String? = null
)