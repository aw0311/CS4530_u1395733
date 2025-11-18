package com.example.funfacts.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class FactRepository(private val dao: FactDao, private val factAPI: FactAPI) {
    val allFacts: Flow<List<FactEntity>> = dao.getAllFacts()

    suspend fun fetchNewFact(): Result<FactEntity> {
        return try {
            val apiFact = factAPI.getRandomFact()
            val factEntity = FactEntity(text = apiFact.text)
            dao.addFact(factEntity)
            Result.success(factEntity)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}