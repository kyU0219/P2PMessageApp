package com.example.p2pmessageapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.p2pmessageapp.data.MessageDao
import com.example.p2pmessageapp.data.MessageEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class MessageViewModel(private val messageDao: MessageDao) : ViewModel() {

    // 全メッセージをリアルタイム監視するFlow
    val allMessages: Flow<List<MessageEntity>> = messageDao.getAllMessages()

    // メッセージの挿入（バケツリレー受信時などに使用）
    fun insertMessage(message: MessageEntity) {
        viewModelScope.launch {
            messageDao.insertMessage(message)
            messageDao.deleteOldMessages() // ここで古いメッセージを自動削除
        }
    }
}

// ViewModelを作成するためのFactory
class MessageViewModelFactory(private val messageDao: MessageDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MessageViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MessageViewModel(messageDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}