package com.example.coursevieweditor.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import com.example.coursevieweditor.model.Course
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class CourseViewModel : ViewModel() {
    private val courseListState = mutableStateListOf<Course>()
    val courseList: List<Course>  = courseListState

    private val editingTextState = MutableStateFlow<Int?>(null)
    val editingIndex: StateFlow<Int?> = editingTextState

    fun addOrUpdateCourse(department: String, name: String, location: String) {
        if (department.isEmpty() || name.isEmpty() || location.isEmpty()) return

        val newCourse = Course(department, name, location)

        val index = editingTextState.value
        if (index != null) {
            courseListState[index] = newCourse
            editingTextState.value = null
        } else {
            courseListState.add(newCourse)
        }
    }

    fun startEditing(index: Int) {
        editingTextState.value = index
    }

    fun deleteCourse(index: Int) {
        courseListState.removeAt(index)
        if (editingTextState.value == index) {
            editingTextState.value = null
        }
    }
}