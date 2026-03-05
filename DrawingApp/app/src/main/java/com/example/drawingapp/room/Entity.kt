package com.example.drawingapp.room

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName="drawings")
data class DrawingEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val strokeData: String,
    val timestamp: Long
)
