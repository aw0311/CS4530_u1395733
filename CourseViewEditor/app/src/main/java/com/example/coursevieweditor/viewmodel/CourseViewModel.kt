package com.example.coursevieweditor.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import com.example.coursevieweditor.room.CourseEntity
import com.example.coursevieweditor.room.Repository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory
import com.example.coursevieweditor.CourseApp

class CourseViewModel (private val repo: Repository) : ViewModel() {

    val courseList: StateFlow<List<CourseEntity>> = repo.allCourses.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(),
        initialValue = listOf()
    )

    fun addCourse(course: CourseEntity) {
        viewModelScope.launch {
            repo.addCourse(course)
        }
    }

    fun deleteCourse(course: CourseEntity) {
        viewModelScope.launch {
            repo.deleteCourse(course)
        }
    }

    fun updateCourse(course: CourseEntity) {
        viewModelScope.launch {
            repo.updateCourse(course)
        }
    }
}

object CourseViewModelProvider {

    val Factory = viewModelFactory {
        initializer {
            val application =
                this[AndroidViewModelFactory.APPLICATION_KEY] as CourseApp

            CourseViewModel(application.repository)
        }
    }
}