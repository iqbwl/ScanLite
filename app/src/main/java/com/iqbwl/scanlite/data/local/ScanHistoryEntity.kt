package com.iqbwl.scanlite.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scan_history")
data class ScanHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,

    @ColumnInfo(name = "raw_value")
    val rawValue: String,

    @ColumnInfo(name = "format_name")
    val formatName: String,

    @ColumnInfo(name = "is_url")
    val isUrl: Boolean,

    @ColumnInfo(name = "timestamp")
    val timestamp: Long = System.currentTimeMillis()
)
