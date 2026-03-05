package com.example.drawingapp

import android.app.Application
import androidx.room.Room
import com.example.drawingapp.room.Database
import com.example.drawingapp.room.DrawingRepo

class DrawingApp: Application() {
    val db by lazy {
        Room.databaseBuilder(
            applicationContext,
            Database::class.java,
            "myDB"
        ).build()
    }

    val repository by lazy { DrawingRepo(db.drawingDao()) }
}