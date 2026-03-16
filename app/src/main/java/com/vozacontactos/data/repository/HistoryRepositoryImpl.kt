package com.vozacontactos.data.repository

import com.vozacontactos.data.local.room.HistoryDao
import com.vozacontactos.data.mapper.toDomain
import com.vozacontactos.data.mapper.toEntity
import com.vozacontactos.domain.model.HistoryEntry
import com.vozacontactos.domain.repository.HistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class HistoryRepositoryImpl(private val dao: HistoryDao) : HistoryRepository {
    override fun observe(): Flow<List<HistoryEntry>> = dao.observeAll().map { list -> list.map { it.toDomain() } }
    override suspend fun insert(entry: HistoryEntry) = dao.insert(entry.toEntity())
    override suspend fun clear() = dao.clear()
}
