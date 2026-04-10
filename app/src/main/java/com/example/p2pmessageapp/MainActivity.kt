package com.example.p2pmessageapp

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Column // ★正しいColumnはこれ
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.p2pmessageapp.data.ConnectionManager
import com.example.p2pmessageapp.model.UserProfileFlags
import com.example.p2pmessageapp.ui.MessageViewModel



data class ReceivedMessage(
    val content: String,
    val showDetails: Boolean, // 相手が「見せてOK」かつ自分が「見たい」のときだけ true
    val senderAttributes: String // 相手の属性（"20代・学生・A型" など）
)
class MainActivity : ComponentActivity() {

    private lateinit var connectionManager: ConnectionManager
    private val viewModel: MessageViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val myFlags = UserProfileFlags(
            gender = 0, age = 20, bloodType = 0, occupation = 0, replyOk = true, interests = 1,
            showMyInfo = true, seeOpponentInfo = true
        )

        // 3. ConnectionManager の準備
        connectionManager = ConnectionManager(
            this,
            myFlags,
            { viewModel.incrementEncounterCount() }, // 人数カウント用
            { content, showDetails, attr -> // ★ 引数が3つ届くようになる
                viewModel.addMessage(content, showDetails, attr)
            }// メッセージ受信用
        )

        val permissions = getRequiredPermissions()
        val requestPermissionLauncher = registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { results ->
            if (results.values.all { it }) {
                startP2PCommunication()
            }
        }
        requestPermissionLauncher.launch(permissions)

        setContent {
            val count by viewModel.encounterCount.collectAsState()
            val messages by viewModel.receivedMessages.collectAsState()

            Column(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "すれ違い人数: $count 人", fontSize = 24.sp)
                Spacer(modifier = Modifier.height(20.dp))
                Text(text = "--- 届いたメッセージ ---", fontSize = 16.sp)

                // メッセージリストを表示
                messages.forEach { msg ->
                    Column(
                        modifier = Modifier
                            .padding(8.dp)
                            .fillMaxWidth()
                    ) {
                        // 1. メッセージ本文を表示
                        Text(text = msg.content, fontSize = 18.sp)

                        // 2. ★ 判定ロジック：属性を表示するかどうか
                        if (msg.showDetails) {
                            Text(
                                text = "相手の属性: ${msg.senderAttributes}",
                                fontSize = 12.sp,
                                color = androidx.compose.ui.graphics.Color.Gray
                            )
                        } else {
                            Text(
                                text = "相手の属性: 非公開ユーザー",
                                fontSize = 12.sp,
                                color = androidx.compose.ui.graphics.Color.LightGray
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }
            }
        }
    }

    private fun startP2PCommunication() {
        connectionManager.startAdvertising()
        connectionManager.startDiscovery()
    }

    private fun getRequiredPermissions(): Array<String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_ADVERTISE,
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.NEARBY_WIFI_DEVICES
            )
        } else {
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }
}