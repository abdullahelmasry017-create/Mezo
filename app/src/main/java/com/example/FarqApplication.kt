package com.example

import android.app.Application
import com.example.data.local.AppDatabase
import com.example.data.local.UserProgressStore
import com.example.data.repository.FarqRepository

class FarqApplication : Application() {
    private val database by lazy { AppDatabase.getInstance(this) }
    private val progressStore by lazy { UserProgressStore(this) }
    val repository by lazy { FarqRepository(database.comparisonDao(), progressStore) }
}
