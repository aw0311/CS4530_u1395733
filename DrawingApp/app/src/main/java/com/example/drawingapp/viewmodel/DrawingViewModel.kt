package com.example.drawingapp.viewmodel

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.lifecycle.ViewModel
import com.example.drawingapp.model.BrushType
import com.example.drawingapp.model.Pen
import com.example.drawingapp.model.Stroke
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.collections.dropLast

class DrawingViewModel : ViewModel() {
    private var _pen = MutableStateFlow(Pen(Color(0xFF000000), 10f, BrushType.LINE))
    val pen: StateFlow<Pen> = _pen.asStateFlow()

    private var _strokes = MutableStateFlow<List<Stroke>>(emptyList())
    val strokes: StateFlow<List<Stroke>> = _strokes.asStateFlow()

    private var currentPoints: List<Offset> = emptyList()

    fun setSize(newSize: Float) {
        _pen.value = _pen.value.copy(size = newSize)
    }

    fun setColor(newColor: Color) {
        _pen.value = _pen.value.copy(color = newColor)
    }

    fun setBrushType(newBrushType: BrushType) {
        _pen.value = _pen.value.copy(brushType = newBrushType)
    }

    fun startDrag(offset: Offset) {
        currentPoints = listOf(offset)

        val stroke = Stroke(
            points = currentPoints,
            color = _pen.value.color,
            size = _pen.value.size,
            brushType = _pen.value.brushType
        )

        _strokes.value += stroke
    }

    fun onDrag(change: PointerInputChange) {
        change.consume()
        currentPoints = currentPoints + change.position

        val lastStroke = _strokes.value.last().copy(points = currentPoints)
        _strokes.value = _strokes.value.dropLast(1) + lastStroke
    }

    fun endDrag() {
        currentPoints = emptyList()
    }
}