package com.iqbwl.scanlite

import android.app.Application
import com.iqbwl.scanlite.data.local.ScanLiteDatabase
import com.iqbwl.scanlite.data.repository.ScanHistoryRepository

class ScanLiteApplication : Application() {

    val database: ScanLiteDatabase by lazy {
        ScanLiteDatabase.getInstance(this)
    }

    val repository: ScanHistoryRepository by lazy {
        ScanHistoryRepository(database.scanHistoryDao())
    }
}
