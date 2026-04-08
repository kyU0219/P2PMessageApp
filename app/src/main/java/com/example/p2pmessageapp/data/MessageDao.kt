package com.example.p2pmessageapp.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MessageDao {
    @Query("SELECT * FROM messages ORDER BY timestamp DESC")
    fun getAllMessages(): Flow<List<MessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)

    // ストレージ圧迫対策：一定数（例：100件）を超えた古いメッセージを削除する
    @Query("DELETE FROM messages WHERE messageId NOT IN (SELECT messageId FROM messages ORDER BY timestamp DESC LIMIT 100)")
    suspend fun deleteOldMessages()

    @Query("DELETE FROM messages WHERE messageId = :id")
    suspend fun deleteMessageById(id: String)

    @Query("UPDATE statistics SET encounter_count = encounter_count + 1 WHERE id = 0")
    suspend fun incrementEncounterCount()
}