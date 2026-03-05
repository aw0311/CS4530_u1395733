package com.example.drawingapp.viewmodel

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.drawingapp.model.BrushType
import com.example.drawingapp.model.Pen
import com.example.drawingapp.model.Stroke
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.collections.dropLast
import com.example.drawingapp.DrawingApp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory
import androidx.lifecycle.viewModelScope
import com.example.drawingapp.room.DrawingEntity
import com.example.drawingapp.room.DrawingRepo
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import androidx.compose.ui.graphics.toArgb
import java.io.File
import java.io.FileOutputStream
import android.content.Context
import androidx.core.content.FileProvider
import android.content.Intent

class DrawingViewModel(private val repo: DrawingRepo): ViewModel() {

    private val gson = Gson()
    private var _pen = MutableStateFlow(Pen(Color(0xFF000000), 10f, BrushType.LINE))
    val pen: StateFlow<Pen> = _pen.asStateFlow()

    private var _strokes = MutableStateFlow<List<Stroke>>(emptyList())
    val strokes: StateFlow<List<Stroke>> = _strokes.asStateFlow()

    val savedDrawings: StateFlow<List<DrawingEntity>> =
        repo.getAllDrawings()
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                emptyList()
            )

    private var currentPoints: List<Offset> = emptyList()

    private var backgroundBitmap: Bitmap? = null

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

    fun clearCanvas() {
        _strokes.value = emptyList()
    }

    fun setBackground(bitmap: Bitmap?) {
        backgroundBitmap = bitmap
    }

    fun saveDrawing(name: String) {
        viewModelScope.launch {

            val json = gson.toJson(_strokes.value)

            val drawing = DrawingEntity(
                name = name,
                strokeData = json,
                timestamp = System.currentTimeMillis()
            )

            repo.insertDrawing(drawing)
        }
    }

    fun loadDrawing(drawing: DrawingEntity) {
        val type = object : TypeToken<List<Stroke>>() {}.type
        val strokeList: List<Stroke> =
            gson.fromJson(drawing.strokeData, type)

        _strokes.value = strokeList
    }

    fun deleteDrawing(drawing: DrawingEntity) {
        viewModelScope.launch {
            repo.deleteDrawing(drawing)
        }
    }

    private fun exportBitmap(width: Int, height: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        backgroundBitmap?.let {
            val rect = RectF(0f, 0f, width.toFloat(), height.toFloat())
            canvas.drawBitmap(it, null, rect, null)
        } ?: canvas.drawColor(android.graphics.Color.WHITE)

        for (stroke in _strokes.value) {
            val paint = Paint().apply {
                color = stroke.color.toArgb()
                strokeWidth = stroke.size
                style = Paint.Style.STROKE
                isAntiAlias = true
            }

            when (stroke.brushType) {
                BrushType.LINE -> {
                    for (i in 0 until stroke.points.size - 1) {
                        val p1 = stroke.points[i]
                        val p2 = stroke.points[i + 1]
                        canvas.drawLine(p1.x, p1.y, p2.x, p2.y, paint)
                    }
                }
                BrushType.CIRCLE -> {
                    stroke.points.forEach {
                        canvas.drawCircle(it.x, it.y, stroke.size, paint)
                    }
                }
                BrushType.RECTANGLE -> {
                    stroke.points.forEach {
                        val rect = RectF(
                            it.x - stroke.size / 2,
                            it.y - stroke.size / 2,
                            it.x + stroke.size / 2,
                            it.y + stroke.size / 2
                        )
                        canvas.drawRect(rect, paint)
                    }
                }
            }
        }

        return bitmap
    }

    fun shareDrawing(context: Context, width: Int, height: Int) {
        val bitmap = exportBitmap(width, height)

        val file = File(context.cacheDir, "shared_drawing.png")
        val stream = FileOutputStream(file)
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
        stream.close()

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider",
            file
        )

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        context.startActivity(Intent.createChooser(intent, "Share Drawing"))
    }
}

object DrawingViewModelProvider {

    val Factory = viewModelFactory {
        initializer {
            val application =
                this[AndroidViewModelFactory.APPLICATION_KEY] as DrawingApp

            DrawingViewModel(application.repository)
        }
    }
}