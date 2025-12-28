package com.example.myapplication

import android.app.Application
import androidx.room.Room
import com.example.myapplication.database.CharacterDatabase

class App : Application() {
    private lateinit var db: CharacterDatabase

    override fun onCreate() {
        super.onCreate()

        this.db = Room.databaseBuilder(
            this,
            CharacterDatabase::class.java, "characters"
        ).build()
    }

    fun getDb(): CharacterDatabase {
        return db
    }
}