package com.example.coursevieweditor.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.coursevieweditor.CourseApplication
import com.example.coursevieweditor.data.CourseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import com.example.coursevieweditor.data.CourseEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory

class CourseViewModel(private val repo: CourseRepository) : ViewModel() {
    val courseList: StateFlow<List<CourseEntity>> = repo.allCourses.stateIn(
        scope = repo.scope,
        started = SharingStarted.WhileSubscribed(),
        initialValue = listOf()
    )

    private val _editingIndex= MutableStateFlow<Int?>(null)
    val editingIndex: StateFlow<Int?> = _editingIndex

    private val _editingCourseId = MutableStateFlow<Int?>(null)

    fun addOrUpdateCourse(department: String, name: String, location: String) {
        if (department.isEmpty() || name.isEmpty() || location.isEmpty()) return

        val course = CourseEntity(
            id = _editingCourseId.value ?: 0,
            department = department,
            name = name,
            location = location
        )

        if (_editingCourseId.value != null) {
            repo.updateCourse(course)
        } else {
            repo.addCourse(course.copy(id = 0))
        }

        _editingIndex.value = null
        _editingCourseId.value = null
    }

    fun startEditing(index: Int, course: CourseEntity) {
        _editingIndex.value = index
        _editingCourseId.value = course.id
    }

    fun deleteCourse(course: CourseEntity) {
        repo.deleteCourse(course)

        if (_editingCourseId.value == course.id) {
            _editingIndex.value = null
            _editingCourseId.value = null
        }
    }
}

object CourseViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            CourseViewModel(
                (this[AndroidViewModelFactory.APPLICATION_KEY]
                        as CourseApplication).courseRepository
            )
        }
    }
}