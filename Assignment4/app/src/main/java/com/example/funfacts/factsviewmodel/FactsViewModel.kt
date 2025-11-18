package com.example.funfacts.factsviewmodel
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.funfacts.FactApplication
import com.example.funfacts.data.FactEntity
import com.example.funfacts.data.FactRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json


class FactsViewModel(private val repo: FactRepository) : ViewModel() {

    val factsList: StateFlow<List<FactEntity>> = repo.allFacts.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(),
        initialValue = listOf()
    )

    fun fetchNewFact() {
        viewModelScope.launch {
            repo.fetchNewFact()
        }

    }
}

object FactsViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            FactsViewModel(
                (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                        as FactApplication).factRepo
            )
        }
    }
}