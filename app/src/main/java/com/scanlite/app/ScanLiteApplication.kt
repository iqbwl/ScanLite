package com.scanlite.app

import android.app.Application
import com.scanlite.app.data.local.ScanLiteDatabase
import com.scanlite.app.data.repository.ScanHistoryRepository

class ScanLiteApplication : Application() {

    val database: ScanLiteDatabase by lazy {
        ScanLiteDatabase.getInstance(this)
    }

    val repository: ScanHistoryRepository by lazy {
        ScanHistoryRepository(database.scanHistoryDao())
    }
}
