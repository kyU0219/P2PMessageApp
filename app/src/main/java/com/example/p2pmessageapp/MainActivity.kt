package com.example.p2pmessageapp

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background // ★追加
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn // ★追加
import androidx.compose.foundation.lazy.items // ★追加
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color // ★Colorをスッキリ書くため
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.p2pmessageapp.data.ConnectionManager
import com.example.p2pmessageapp.model.UserProfileFlags
import com.example.p2pmessageapp.ui.MessageViewModel

// ★ ReceivedMessage は MessageViewModel.kt 側にあるものを使うので、ここからは削除してもOKです

class MainActivity : ComponentActivity() {

    private lateinit var connectionManager: ConnectionManager? = null
    //private val viewModel: MessageViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        /*val myFlags = UserProfileFlags(
            gender = 0, age = 20, bloodType = 0, occupation = 0, replyOk = true, interests = 1,
            showMyInfo = true, seeOpponentInfo = true
        )

        /*connectionManager = ConnectionManager(
            this,
            myFlags,
            { viewModel.incrementEncounterCount() },
            { content, showDetails, attr ->
                viewModel.addMessage(content, showDetails, attr)
            },
            { step, duration, status -> // ★ 第5引数：デバッグログ用
                viewModel.addDebugLog(step, duration, status)
            }
        )*/

        val permissions = getRequiredPermissions()
        val requestPermissionLauncher = registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { results ->
            if (results.values.all { it }) {
                //startP2PCommunication()
            }
        }
        requestPermissionLauncher.launch(permissions)*/

        setContent {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Cyan),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "表示テスト：成功",
                    fontSize = 30.sp,
                    color = Color.Black
                )
            }
            /*val count by viewModel.encounterCount.collectAsState()
            val messages by viewModel.receivedMessages.collectAsState()
            val debugLogs by viewModel.debugLogs.collectAsState() // ★ これを忘れていました！

            Column(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "すれ違い人数: $count 人", fontSize = 24.sp)
                Spacer(modifier = Modifier.height(20.dp))
                Text(text = "--- 届いたメッセージ ---", fontSize = 16.sp)

                // メッセージリスト（ここは一旦そのままでOK）
                Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                    messages.forEach { msg ->
                        // ...（メッセージ表示ロジック）...
                        Text(text = msg.content)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // --- 開発者モード ---
                Text("【開発者モード：UCB学習状況】", color = Color.Red, fontSize = 12.sp)
                repeat(3) { i ->
                    val modeName = when(i) { 0 -> "即攻"; 1 -> "3s待機"; else -> "5s待機" }
                    // bandit が public である必要があります
                    Text(text = "$modeName -> 起動テスト", fontSize = 10.sp)
                }

                Text("【通信ログ】", color = Color.Blue, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                LazyColumn(
                    modifier = Modifier
                        .height(120.dp)
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.05f))
                ) {
                    items(debugLogs) { log -> // ★ import があれば動きます
                        Text("▶ ${log.step} (${log.duration}ms) [${log.status}]", fontSize = 10.sp)
                    }
                }
            }*/
        }
    }

    private fun startP2PCommunication() {
        connectionManager.startAdvertising()
        connectionManager.startDiscovery()
    }

    private fun getRequiredPermissions(): Array<String> {
        val permissions = mutableListOf<String>()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            // Android 12 (API 31) 以上で必要な権限
            permissions.add(Manifest.permission.BLUETOOTH_SCAN)
            permissions.add(Manifest.permission.BLUETOOTH_ADVERTISE)
            permissions.add(Manifest.permission.BLUETOOTH_CONNECT)
            permissions.add(Manifest.permission.ACCESS_FINE_LOCATION)

            // Android 13 (API 33) 以上でのみ必要な権限
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                permissions.add(Manifest.permission.NEARBY_WIFI_DEVICES)
            }
        } else {
            // 古いバージョン用
            permissions.add(Manifest.permission.ACCESS_FINE_LOCATION)
        }
        return permissions.toTypedArray()
    }
}