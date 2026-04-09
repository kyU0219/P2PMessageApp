package com.example.p2pmessageapp

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.Text
import com.example.p2pmessageapp.data.ConnectionManager
import com.example.p2pmessageapp.model.UserProfileFlags

class MainActivity : ComponentActivity() {

    // 1. 通信管理クラスを保持する変数（後で初期化するので lateinit）
    private lateinit var connectionManager: ConnectionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 2. 自分のプロフィール（Flags）を仮作成
        // ここでは「男性(0), 20歳, A型(0), 学生(0), 返信可(true), 興味(1)」としています
        val myFlags = UserProfileFlags(
            gender = 0,
            age = 20,
            bloodType = 0,
            occupation = 0,
            replyOk = true,
            interests = 1
        )

        // 3. ConnectionManager の準備
        connectionManager = ConnectionManager(this, myFlags)

        // 4. 権限リクエストの準備
        val permissions = getRequiredPermissions()
        val requestPermissionLauncher = registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { results ->
            // 全ての権限が許可されたら通信を開始！
            if (results.values.all { it }) {
                startP2PCommunication()
            }
        }

        // 5. 権限をリクエストして画面を表示
        requestPermissionLauncher.launch(permissions)

        setContent {
            // UIは後で作り込むので、今はとりあえずテキストだけ
            Text(text = "P2P通信 待機中...\n(周りの端末を探しています)")
        }
    }

    // 通信を開始する関数
    private fun startP2PCommunication() {
        connectionManager.startAdvertising()
        connectionManager.startDiscovery()
    }

    // Androidのバージョンに応じて必要な権限をリストアップする関数
    private fun getRequiredPermissions(): Array<String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            // Android 12以上
            arrayOf(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_ADVERTISE,
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.NEARBY_WIFI_DEVICES
            )
        } else {
            // Android 11以下
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }
}