package com.example.proyecto_final.data.local

import android.content.Context
import androidx.room.Room

object DatabaseProvider {
    @Volatile private var _db: AppDatabase? = null
    val db: AppDatabase get() = requireNotNull(_db)

    fun init(context: Context) {
        if (_db == null) {
            synchronized(this) {
                if (_db == null) {
                    _db = Room.databaseBuilder(
                        context.applicationContext,
                        AppDatabase::class.java,
                        "app.db"
                    ).fallbackToDestructiveMigration().build()
                }
            }
        }
    }
}
