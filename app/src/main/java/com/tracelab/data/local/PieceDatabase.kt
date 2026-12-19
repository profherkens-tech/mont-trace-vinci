package com.tracelab.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [PieceEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class PieceDatabase : RoomDatabase() {
    abstract fun pieceDao(): PieceDao
}
