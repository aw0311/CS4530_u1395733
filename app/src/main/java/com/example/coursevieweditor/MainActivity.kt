package com.example.coursevieweditor

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.coursevieweditor.ui.theme.CourseViewEditorTheme
import com.example.coursevieweditor.userInterface.CourseViewEditor
import androidx.activity.viewModels
import com.example.coursevieweditor.viewmodel.CourseViewModel
import com.example.coursevieweditor.viewmodel.CourseViewModelProvider

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {

            val viewModel: CourseViewModel by viewModels{ CourseViewModelProvider.Factory }
            CourseViewEditorTheme() {
                CourseViewEditor(viewModel)
            }
        }
    }
}


