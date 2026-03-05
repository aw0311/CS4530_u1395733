package com.example.drawingapp.room

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [DrawingEntity::class], version = 3)
//@TypeConverters(Converters::class)
abstract class Database : RoomDatabase() {
    abstract fun drawingDao(): DrawingDao
}
