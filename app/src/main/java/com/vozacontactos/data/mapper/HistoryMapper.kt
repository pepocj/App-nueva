package com.vozacontactos.data.mapper

import com.vozacontactos.data.local.room.HistoryEntity
import com.vozacontactos.domain.model.HistoryEntry
import com.vozacontactos.domain.model.HistoryStatus
import java.time.Instant

fun HistoryEntity.toDomain() = HistoryEntry(
    id = id,
    spokenText = spokenText,
    parsedSummary = parsedSummary,
    createdAt = Instant.ofEpochMilli(createdAtEpochMs),
    status = HistoryStatus.valueOf(status),
    errorMessage = errorMessage
)

fun HistoryEntry.toEntity() = HistoryEntity(
    id = id,
    spokenText = spokenText,
    parsedSummary = parsedSummary,
    createdAtEpochMs = createdAt.toEpochMilli(),
    status = status.name,
    errorMessage = errorMessage
)
