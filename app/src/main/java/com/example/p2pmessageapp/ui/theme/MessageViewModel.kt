package com.example.p2pmessageapp.ui

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

// デバッグログ用のデータ型
data class DebugLog(val step: String, val duration: Long, val status: String)

// 受信メッセージ用のデータ型
data class ReceivedMessage(val content: String, val showDetails: Boolean, val senderAttributes: String)

class MessageViewModel : ViewModel() {
    private val _encounterCount = MutableStateFlow(0)
    val encounterCount = _encounterCount.asStateFlow()

    private val _receivedMessages = MutableStateFlow<List<ReceivedMessage>>(emptyList())
    val receivedMessages = _receivedMessages.asStateFlow()

    // ★ デバッグログ用のリスト
    private val _debugLogs = MutableStateFlow<List<DebugLog>>(emptyList())
    val debugLogs = _debugLogs.asStateFlow()

    fun incrementEncounterCount() { _encounterCount.value += 1 }

    fun addMessage(content: String, showDetails: Boolean, attrs: String) {
        val newMessage = ReceivedMessage(content, showDetails, attrs)
        _receivedMessages.value = listOf(newMessage) + _receivedMessages.value
    }

    // ★ ログを追加する関数
    fun addDebugLog(step: String, duration: Long, status: String) {
        val newLog = DebugLog(step, duration, status)
        _debugLogs.value = (listOf(newLog) + _debugLogs.value).take(50) // 直近50件まで
    }
}