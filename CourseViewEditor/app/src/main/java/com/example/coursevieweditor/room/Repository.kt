package com.example.coursevieweditor.room

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class Repository(private val dao: CourseDao) {
    val allCourses: Flow<List<CourseEntity>> = dao.getAllCourses()

    suspend fun addCourse(course: CourseEntity) {
        dao.insertCourse(course)
    }

    suspend fun updateCourse(course: CourseEntity) {
        dao.updateCourse(course)
    }

    suspend fun deleteCourse(course: CourseEntity) {
        dao.deleteCourse(course)
    }
}