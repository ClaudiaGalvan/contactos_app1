package com.example.contactos_app1.data.sync

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sync_queue")
data class SyncQueueEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val contactLocalId: Int,

    val action: String,

    val status: String,

    val attempts: Int = 0,

    val lastError: String? = null,

    val createdAt: Long = System.currentTimeMillis(),

    val updatedAt: Long = System.currentTimeMillis()
)