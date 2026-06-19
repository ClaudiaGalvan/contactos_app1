package com.example.contactos_app1.data.sync

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface SyncQueueDao {

    @Insert
    suspend fun insert(item: SyncQueueEntity)

    @Query("""
        SELECT * 
        FROM sync_queue
        WHERE status = 'PENDING'
        ORDER BY createdAt ASC
    """)
    suspend fun getPendingItems(): List<SyncQueueEntity>

    @Query("""
        UPDATE sync_queue
        SET status = :status
        WHERE id = :id
    """)
    suspend fun updateStatus(
        id: Int,
        status: String
    )

    @Query("""
        DELETE FROM sync_queue
        WHERE id = :id
    """)
    suspend fun deleteById(id: Int)
}