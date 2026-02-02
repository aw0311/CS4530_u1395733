package com.example.drawingapp.model

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color

data class Pen (
    val color: Color,
    val size: Float,
    val brushType: BrushType
)

data class Stroke(
    val points: List<Offset>,
    val color: Color,
    val size: Float,
    val brushType: BrushType
)

enum class BrushType {
    LINE, CIRCLE, RECTANGLE
}