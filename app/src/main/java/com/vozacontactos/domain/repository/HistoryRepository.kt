package com.vozacontactos.domain.repository

import com.vozacontactos.domain.model.HistoryEntry
import kotlinx.coroutines.flow.Flow

interface HistoryRepository {
    fun observe(): Flow<List<HistoryEntry>>
    suspend fun insert(entry: HistoryEntry)
    suspend fun clear()
}
