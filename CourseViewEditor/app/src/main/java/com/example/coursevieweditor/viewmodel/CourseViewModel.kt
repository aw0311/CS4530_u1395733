package com.example.coursevieweditor.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import com.example.coursevieweditor.model.Course

class CourseViewModel : ViewModel() {
    private val courseListMutable = MutableStateFlow(listOf<Course>())
    val coursesReadOnly : StateFlow<List<Course>> = courseListMutable

    fun addCourse(course: Course) {
        courseListMutable.value += course
    }

    fun deleteCourse(course: Course) {
        courseListMutable.value -= course
    }

    fun updateCourse(index: Int, updatedCourse: Course) {
        val list = courseListMutable.value.toMutableList();
        list[index] = updatedCourse
        courseListMutable.value = list;
    }
}