package com.example.coursevieweditor

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.coursevieweditor.model.Course
import com.example.coursevieweditor.ui.theme.CourseViewEditorTheme
import com.example.coursevieweditor.viewmodel.CourseViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CourseViewEditorTheme {
                val vm:CourseViewModel = viewModel()
                CourseUI(vm)
            }
        }
    }
}

@Composable
fun CourseUI(courseVM: CourseViewModel) {
    var department by remember { mutableStateOf("") }
    var courseName by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var editingIndex by remember { mutableStateOf<Int?>(null) }
    val courseList by courseVM.coursesReadOnly.collectAsState()

    Column(modifier = Modifier
        .fillMaxWidth()
        .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OutlinedTextField(
            value = department,
            onValueChange = { department = it},
            label = { Text("Department") }
        )

        OutlinedTextField(
            value = courseName,
            onValueChange = { courseName = it},
            label = { Text("Course Name") }
        )

        OutlinedTextField(
            value = location,
            onValueChange = { location = it},
            label = { Text("Location") }
        )

        Button(
            onClick = {
                if (editingIndex != null) {
                    val updatedCourse = Course(department, courseName, location)
                    courseVM.updateCourse(editingIndex!!, updatedCourse)
                    editingIndex = null
                } else {
                    val newCourse = Course(department, courseName, location)
                    courseVM.addCourse(newCourse)
                }
                department = ""
                courseName = ""
                location = ""
            }
        ) {
            Text(if (editingIndex != null) "Update Course" else "Add Course")
        }

        Text("COURSES", fontSize = 30.sp)

        LazyColumn {
            itemsIndexed(courseList) {index, course: Course ->
                var isExpanded by remember { mutableStateOf(false) };
                val details = "Department: ${course.department}\nName: ${course.courseName}\nLocation: ${course.location}"
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton (
                        onClick = {
                            editingIndex = index
                            department = course.department
                            courseName = course.courseName
                            location = course.location
                        }
                    ) {
                        Text("Edit")
                    }

                    TextButton (
                        onClick = {
                            isExpanded = !isExpanded
                        }
                    ) {
                        Text(
                            text = if (isExpanded) details else course.courseName,
                            fontSize = if (isExpanded) 14.sp else 24.sp
                        )
                    }

                    TextButton (
                        onClick = {
                            courseVM.deleteCourse(course)
                        }
                    ) {
                        Text("Delete")
                    }
                }
            }
        }
    }
}
