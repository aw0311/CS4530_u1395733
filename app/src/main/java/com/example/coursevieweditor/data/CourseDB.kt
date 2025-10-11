package com.example.coursevieweditor.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [CourseEntity::class], version = 1, exportSchema = false)
abstract class CourseDB : RoomDatabase() {
    abstract fun courseDao(): CourseDao
}