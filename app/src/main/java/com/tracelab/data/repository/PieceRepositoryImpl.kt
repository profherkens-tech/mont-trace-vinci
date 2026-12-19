package com.tracelab.data.repository

import com.tracelab.core.model.PieceType
import com.tracelab.data.local.PieceDao
import com.tracelab.data.local.PieceEntity
import com.tracelab.domain.repository.PieceRecord
import com.tracelab.domain.repository.PieceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PieceRepositoryImpl(
    private val dao: PieceDao,
) : PieceRepository {

    override fun recentPieces(): Flow<List<PieceRecord>> =
        dao.recent().map { list ->
            list.map {
                PieceRecord(
                    id = it.id,
                    type = runCatching { PieceType.valueOf(it.type) }.getOrDefault(PieceType.CYLINDER),
                    label = it.label,
                    createdAt = it.createdAt,
                )
            }
        }

    override suspend fun save(type: PieceType, label: String) {
        dao.insert(
            PieceEntity(
                type = type.name,
                label = label,
                createdAt = System.currentTimeMillis(),
            ),
        )
    }
}
