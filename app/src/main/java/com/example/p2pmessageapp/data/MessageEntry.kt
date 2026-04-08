package com.example.p2pmessageapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey val messageId: String, // メッセージのハッシュ値など一意のID
    val senderFlags: Int,             // 先ほど作成したUserProfileFlagsのInt値
    val content: String,              // メッセージ本文
    val timestamp: Long,              // 作成日時
    val hopCount: Int,                // 現在のホップ数（飛距離）
    val maxHopCount: Int,             // 最大転送可能ホップ数
    val isEmergency: Boolean,         // 災害モードフラグ
    val latitude: Double? = null,     // 災害時の所在地（任意）
    val longitude: Double? = null     // 災害時の所在地（任意）
)