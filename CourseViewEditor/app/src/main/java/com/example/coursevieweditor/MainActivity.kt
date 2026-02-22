package com.example.coursevieweditor

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Card
import com.example.coursevieweditor.viewmodel.CourseViewModel
import com.example.coursevieweditor.room.CourseEntity
import com.example.coursevieweditor.viewmodel.CourseViewModelProvider

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm:CourseViewModel by viewModels{ CourseViewModelProvider.Factory }
            CourseUI(vm)
        }
    }
}

@Composable
fun CourseUI(courseVM: CourseViewModel) {
    var department by remember { mutableStateOf("") }
    var courseName by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var editingCourse by remember { mutableStateOf<CourseEntity?>(null) }
    val courseList by courseVM.courseList.collectAsState()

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
                if (editingCourse != null) {
                    val updated = editingCourse!!.copy(
                        department = department,
                        courseName = courseName,
                        location = location
                    )
                    courseVM.updateCourse(updated)
                    editingCourse = null
                } else {
                    val newCourse = CourseEntity(
                        department = department,
                        courseName = courseName,
                        location = location
                    )
                    courseVM.addCourse(newCourse)
                }
                department = ""
                courseName = ""
                location = ""
            }
        ) {
            Text(if (editingCourse != null) "Update Course" else "Add Course")
        }

        Text("COURSES", fontSize = 30.sp)

        LazyColumn {
            items(courseList) { course ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(12.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Column {
                            Text(course.courseName, fontSize = 18.sp)
                            Text("Dept: ${course.department}")
                            Text("Location: ${course.location}")
                        }

                        Row {

                            TextButton(
                                onClick = {
                                    editingCourse = course
                                    department = course.department
                                    courseName = course.courseName
                                    location = course.location
                                }
                            ) {
                                Text("Edit")
                            }

                            TextButton(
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
    }
}
