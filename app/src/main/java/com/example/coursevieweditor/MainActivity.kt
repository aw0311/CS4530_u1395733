package com.example.coursevieweditor

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.coursevieweditor.ui.theme.CourseViewEditorTheme
import com.example.coursevieweditor.userInterface.CourseViewEditor
import androidx.activity.viewModels
import com.example.coursevieweditor.viewmodel.CourseViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: CourseViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CourseViewEditorTheme() {
                CourseViewEditor(viewModel)
            }
        }
    }
}


