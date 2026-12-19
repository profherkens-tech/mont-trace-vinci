package com.tracelab.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PieceDao {

    @Query("SELECT * FROM pieces ORDER BY createdAt DESC LIMIT 20")
    fun recent(): Flow<List<PieceEntity>>

    @Insert
    suspend fun insert(piece: PieceEntity)
}
