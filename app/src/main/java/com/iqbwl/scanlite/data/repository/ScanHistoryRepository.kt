package com.iqbwl.scanlite.data.repository

import com.iqbwl.scanlite.data.local.ScanHistoryDao
import com.iqbwl.scanlite.data.local.ScanHistoryEntity
import com.iqbwl.scanlite.util.UrlValidator
import kotlinx.coroutines.flow.Flow

class ScanHistoryRepository(
    private val dao: ScanHistoryDao
) {
    fun observeHistory(): Flow<List<ScanHistoryEntity>> = dao.observeAll()

    suspend fun getHistorySnapshot(): List<ScanHistoryEntity> = dao.getAllSnapshot()

    suspend fun saveScan(rawValue: String, formatName: String): ScanHistoryEntity {
        val trimmed = rawValue.trim()
        val entity = ScanHistoryEntity(
            rawValue = trimmed,
            formatName = formatName,
            isUrl = UrlValidator.isValidUrl(trimmed),
            timestamp = System.currentTimeMillis()
        )
        val insertedId = dao.insert(entity)
        return entity.copy(id = insertedId)
    }

    suspend fun insertExisting(item: ScanHistoryEntity): Long = dao.insert(item)

    suspend fun deleteItem(item: ScanHistoryEntity) = dao.delete(item)

    suspend fun deleteAll() = dao.deleteAll()
}
