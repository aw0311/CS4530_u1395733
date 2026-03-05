package com.example.drawingapp.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.drawingapp.viewmodel.DrawingViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun MainScreen(
    navController: NavController,
    viewModel: DrawingViewModel
) {

    val drawings by viewModel.savedDrawings.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "Saved Drawings",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                viewModel.clearCanvas()
                navController.navigate("drawing")
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("New Drawing")
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn {

            items(drawings) { drawing ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {

                        Text(
                            text = drawing.name,
                            style = MaterialTheme.typography.titleMedium
                        )

                        val formattedDate =
                            SimpleDateFormat(
                                "MM/dd/yyyy HH:mm",
                                Locale.getDefault()
                            ).format(Date(drawing.timestamp))

                        Text(
                            text = formattedDate,
                            style = MaterialTheme.typography.bodySmall
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row {

                            Button(
                                onClick = {
                                    viewModel.loadDrawing(drawing)
                                    navController.navigate("drawing")
                                }
                            ) {
                                Text("Open")
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Button(
                                onClick = {
                                    viewModel.deleteDrawing(drawing)
                                }
                            ) {
                                Text("Delete")
                            }
                        }
                    }
                }
            }
        }
    }
}