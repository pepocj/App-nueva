package com.vozacontactos.data.local.room

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "history")
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val spokenText: String,
    val parsedSummary: String,
    val createdAtEpochMs: Long,
    val status: String,
    val errorMessage: String?
)
