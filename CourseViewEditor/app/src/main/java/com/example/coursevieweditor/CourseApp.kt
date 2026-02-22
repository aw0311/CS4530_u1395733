package com.example.coursevieweditor

import android.app.Application
import androidx.room.Room
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import com.example.coursevieweditor.room.AppDatabase
import com.example.coursevieweditor.room.Repository

class CourseApp: Application() {

    val db by lazy {
        Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "myDB"
        ).build()
    }

    val repository by lazy { Repository(db.courseDao()) }
}