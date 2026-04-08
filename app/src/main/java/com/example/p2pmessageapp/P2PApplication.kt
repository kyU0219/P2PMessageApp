package com.example.p2pmessageapp

import android.app.Application
import androidx.room.Room
import com.example.p2pmessageapp.data.AppDatabase

class P2PApplication : Application() {
    // データベースのインスタンスを保持（遅延初期化）
    val database: AppDatabase by lazy {
        Room.databaseBuilder(
            this,
            AppDatabase::class.java,
            "p2p_message_db"
        )
            // 本来はマイグレーション（スキーマ変更時の処理）を書くべきですが、
            // 開発中は破壊的変更を許容する設定にしておくと楽です
            .fallbackToDestructiveMigration()
            .build()
    }
}