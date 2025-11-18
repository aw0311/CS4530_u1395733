package com.example.funfacts.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FactDao {

    @Query("SELECT * FROM facts")
    fun getAllFacts(): Flow<List<FactEntity>>

    @Insert
    suspend fun addFact(newFact: FactEntity)
}