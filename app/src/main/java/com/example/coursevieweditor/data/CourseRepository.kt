package com.example.coursevieweditor.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class CourseRepository(val scope: CoroutineScope, private val dao: CourseDao) {
    val allCourses: Flow<List<CourseEntity>> = dao.getAllCourses()

    fun addCourse(course: CourseEntity) {
        scope.launch { dao.insertCourse(course) }
    }

    fun updateCourse(course: CourseEntity) {
        scope.launch { dao.updateCourse(course) }
    }

    fun deleteCourse(course: CourseEntity) {
        scope.launch { dao.deleteCourse(course) }
    }
}