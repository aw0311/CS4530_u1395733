package com.example.coursevieweditor.userInterface

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.coursevieweditor.data.CourseEntity
import com.example.coursevieweditor.viewmodel.CourseViewModel

@Composable
fun CourseViewEditor(viewModel: CourseViewModel) {
    var department by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }

    val courseListState = viewModel.courseList.collectAsState()
    val courseList = courseListState.value
    val editingIndex by viewModel.editingIndex.collectAsState()

    var expandedIndex by remember { mutableStateOf<Int?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(50.dp)
    ) {
        TextField(
            value = department,
            onValueChange = { department = it },
            label = { Text("Enter the course department...") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(5.dp)
        )

        TextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Enter the course name...") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(5.dp)
        )

        TextField(
            value = location,
            onValueChange = { location = it },
            label = { Text("Enter the course location...") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(5.dp)
        )

        Button(
            onClick = {
                viewModel.addOrUpdateCourse(department, name, location)
                department = ""
                name = ""
                location = ""
                expandedIndex = null
            },
            modifier = Modifier.fillMaxWidth().padding(5.dp)
        ) {
            Text(if (editingIndex == null) "Add Course" else "Update Course")
        }

        Text(
            "COURSES",
            modifier = Modifier
                .padding(top = 25.dp, bottom = 10.dp)
                .fillMaxWidth()
                .wrapContentWidth(Alignment.CenterHorizontally),
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 30.sp
            )
        )

        if (courseList.isEmpty()) {
            Text(
                "*No data",
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentWidth(Alignment.CenterHorizontally)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(top = 8.dp)
            ) {
                itemsIndexed(courseList) { index, course: CourseEntity ->
                    val isExpanded = expandedIndex == index
                    val details = "Department: ${course.department}\nName: ${course.name}\nLocation: ${course.location}"

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Edit Button
                        IconButton(
                            onClick = {
                                viewModel.startEditing(index, course)
                                department = course.department
                                name = course.name
                                location = course.location
                            }
                        ) {
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = "Edit",
                                tint = Color.Black
                            )
                        }

                        // Course name or details
                        TextButton(
                            onClick = {
                                expandedIndex = if (isExpanded) null
                                else index
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = if (isExpanded) details else course.name,
                                fontSize = if (isExpanded) 14.sp else 24.sp
                            )
                        }

                        // Delete Button
                        IconButton(
                            onClick = {
                                viewModel.deleteCourse(course)
                                if (expandedIndex == index) expandedIndex = null
                            }
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Delete",
                                tint = Color.Red
                            )
                        }
                    }
                }
            }
        }
    }
}