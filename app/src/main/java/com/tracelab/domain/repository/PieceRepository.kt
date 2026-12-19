package com.tracelab.domain.repository

import com.tracelab.core.model.PieceType
import kotlinx.coroutines.flow.Flow

data class PieceRecord(
    val id: Long,
    val type: PieceType,
    val label: String,
    val createdAt: Long,
)

interface PieceRepository {
    fun recentPieces(): Flow<List<PieceRecord>>
    suspend fun save(type: PieceType, label: String)
}
