package com.example.drawingapp.room

import kotlinx.coroutines.flow.Flow

class DrawingRepo(private val dao: DrawingDao) {
    fun getAllDrawings(): Flow<List<DrawingEntity>> {
        return dao.getAllDrawings()
    }

    suspend fun insertDrawing(drawing: DrawingEntity) {
        dao.insertDrawing(drawing)
    }

    suspend fun deleteDrawing(drawing: DrawingEntity) {
        dao.deleteDrawing(drawing)
    }
}