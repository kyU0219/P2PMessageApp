package com.example.p2pmessageapp.ui

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ReceivedMessage(
    val content: String,
    val showDetails: Boolean,
    val senderAttributes: String
)
class MessageViewModel : ViewModel() {
    private val _encounterCount = MutableStateFlow(0)
    val encounterCount: StateFlow<Int> = _encounterCount.asStateFlow()

    private val _receivedMessages = MutableStateFlow<List<ReceivedMessage>>(emptyList())
    val receivedMessages: StateFlow<List<ReceivedMessage>> = _receivedMessages.asStateFlow()

    // メソッド名を「incrementEncounterCount」に統一
    fun incrementEncounterCount() {
        _encounterCount.value += 1
    }

    // 引数を3つ受け取るように修正
    fun addMessage(content: String, showDetails: Boolean, attrs: String) {
        val newMessage = ReceivedMessage(content, showDetails, attrs)
        _receivedMessages.value = listOf(newMessage) + _receivedMessages.value
    }
}