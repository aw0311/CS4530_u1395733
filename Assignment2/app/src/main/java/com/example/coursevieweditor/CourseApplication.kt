package com.example.coursevieweditor

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import com.example.coursevieweditor.data.CourseDB
import androidx.room.Room
import com.example.coursevieweditor.data.CourseRepository

class CourseApplication : Application() {

    val scope = CoroutineScope(SupervisorJob())

    val db by lazy {
        Room.databaseBuilder(
            applicationContext,
            CourseDB::class.java,
            "course_database"
        ).build()
    }

    val courseRepository by lazy { CourseRepository(scope, db.courseDao()) }
}