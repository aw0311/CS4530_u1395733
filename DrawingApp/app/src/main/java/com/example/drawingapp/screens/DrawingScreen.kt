package com.example.drawingapp.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.drawingapp.model.BrushType
import com.example.drawingapp.viewmodel.DrawingViewModel
import com.github.skydoves.colorpicker.compose.ColorEnvelope
import com.github.skydoves.colorpicker.compose.HsvColorPicker
import com.github.skydoves.colorpicker.compose.rememberColorPickerController
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import android.net.Uri
import androidx.compose.ui.graphics.nativeCanvas


@Composable
fun DrawingScreen(navController: NavController, drawVM: DrawingViewModel) {
    val context = LocalContext.current
    var importedBitmap by remember { mutableStateOf<android.graphics.Bitmap?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val inputStream = context.contentResolver.openInputStream(it)
            importedBitmap = BitmapFactory.decodeStream(inputStream)
            drawVM.setBackground(importedBitmap)
            inputStream?.close()
        }
    }

    var showColorPicker by remember { mutableStateOf(false) }
    val pen by drawVM.pen.collectAsState()

    Column {
        DrawingCanvas(drawVM, importedBitmap)

        Text("Brush Size: ${pen.size.toInt()}", modifier = Modifier
            .padding(bottom = 8.dp))
        Slider(
            value = pen.size,
            onValueChange = { newSize -> drawVM.setSize(newSize) },
            valueRange = 1f..100f,
            steps = 0
        )

        Row(modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = { showColorPicker = true },
                modifier = Modifier.padding(end = 8.dp)
            ) {
                Text("Color")
            }
            if (showColorPicker) {
                ColorPickerDialog(
                    viewModel = drawVM,
                    onDismiss = { showColorPicker = false }
                )
            }

            var expanded by remember { mutableStateOf(false) }
            Box(modifier = Modifier.padding(end = 8.dp)) {
                Button(
                    onClick = { expanded = true }
                ) { Text("Brush Type") }
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Line") },
                        onClick = { drawVM.setBrushType(BrushType.LINE); expanded = false }
                    )
                    DropdownMenuItem(
                        text = { Text("Circle") },
                        onClick = { drawVM.setBrushType(BrushType.CIRCLE); expanded = false }
                    )
                    DropdownMenuItem(
                        text = { Text("Rect") },
                        onClick = { drawVM.setBrushType(BrushType.RECTANGLE); expanded = false }
                    )
                }
            }
        }
        var showSaveDialog by remember { mutableStateOf(false) }
        var drawingName by remember { mutableStateOf("") }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(onClick = { showSaveDialog = true }) {
                Text("Save")
            }

            Button(onClick = {
                drawVM.shareDrawing(context, 1080, 1920)
            }) {
                Text("Share")
            }

            Button(onClick = {
                galleryLauncher.launch("image/*")
            }) {
                Text("Import")
            }

            Button(onClick = {
                navController.navigate("main")
            }) {
                Text("Gallery")
            }
        }
        if (showSaveDialog) {
            AlertDialog(
                onDismissRequest = { showSaveDialog = false },
                title = { Text("Save Drawing") },
                text = {
                    OutlinedTextField(
                        value = drawingName,
                        onValueChange = { drawingName = it },
                        label = { Text("Drawing Name") },
                        singleLine = true
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        if (drawingName.isNotBlank()) {
                            drawVM.saveDrawing(drawingName)
                            drawingName = ""
                            showSaveDialog = false
                        }
                    }) {
                        Text("Save")
                    }
                },
                dismissButton = {
                    TextButton(onClick = {
                        drawingName = ""
                        showSaveDialog = false
                    }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
fun ColorPickerDialog(viewModel: DrawingViewModel, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("OK")
            }
        },
        text = {
            val controller = rememberColorPickerController()
            HsvColorPicker(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .padding(10.dp),
                controller = controller,
                onColorChanged = { envelope: ColorEnvelope ->
                    viewModel.setColor(envelope.color)
                }
            )
        }
    )
}

@Composable
fun DrawingCanvas(drawVM: DrawingViewModel, backgroundBitmap: android.graphics.Bitmap?) {

    val strokes by drawVM.strokes.collectAsState()

    Canvas(
        modifier = Modifier
            .aspectRatio(0.7f)
            .padding(top = 30.dp)
            .border(2.dp, Color.Black)
            .clipToBounds()
            .background(Color.White)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset -> drawVM.startDrag(offset) },
                    onDrag = { change, _ -> drawVM.onDrag(change) },
                    onDragEnd = { drawVM.endDrag() }
                )
            }
    ) {
        backgroundBitmap?.let { bitmap ->
            drawContext.canvas.nativeCanvas.drawBitmap(
                bitmap,
                null,
                android.graphics.RectF(0f, 0f, size.width, size.height),
                null
            )
        }
        strokes.forEach { stroke ->
            when (stroke.brushType) {
                BrushType.LINE -> {
                    for (i in 0 until stroke.points.size - 1) {
                        drawLine(stroke.color, stroke.points[i], stroke.points[i + 1], strokeWidth = stroke.size)
                    }
                }
                BrushType.CIRCLE -> {
                    stroke.points.forEach { point ->
                        drawCircle(stroke.color, radius = stroke.size, center = point)
                    }
                }
                BrushType.RECTANGLE -> {
                    stroke.points.forEach { point ->
                        drawRect(
                            stroke.color,
                            topLeft = Offset(point.x - 8f, point.y - 8f),
                            size = Size(stroke.size, stroke.size)
                        )
                    }
                }
            }
        }
    }
}

