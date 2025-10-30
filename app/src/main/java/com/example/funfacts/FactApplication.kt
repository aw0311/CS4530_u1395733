package com.example.funfacts

import android.app.Application
import com.example.funfacts.data.FactDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlin.getValue
import androidx.room.Room
import com.example.funfacts.data.FactRepository
import com.example.funfacts.data.FactAPI
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation

class FactApplication : Application() {

    val db by lazy {
        Room.databaseBuilder(
            applicationContext,
            FactDatabase::class.java,
            "fact_database"
        ).build()
    }

    private val factAPI by lazy {
        FactAPI()
    }

    val factRepo by lazy { FactRepository(db.factDao(), factAPI) }
}