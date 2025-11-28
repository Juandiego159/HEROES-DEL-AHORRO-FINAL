package com.example.heroesdelahorro.memoria.db

import android.content.Context
import androidx.room.Room

object DbBuilder {
    @Volatile private var INSTANCE: AppDatabase? = null

    fun build(ctx: Context): AppDatabase {
        return INSTANCE ?: synchronized(this) {
            Room.databaseBuilder(ctx, AppDatabase::class.java, "app.db")
                .fallbackToDestructiveMigration() // 👈 SOLO en desarrollo
                .build()
                .also { INSTANCE = it }
        }
    }
}
