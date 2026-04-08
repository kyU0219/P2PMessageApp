package com.example.p2pmessageapp

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.p2pmessageapp.ui.theme.P2PMessageAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. 必要な権限のリスト（Androidのバージョンによって変わる）
        val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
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
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        }

        // 2. 権限をリクエストするためのランチャー
        val requestPermissionLauncher = registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { results ->
            // 全ての権限が許可されたか確認
            if (results.values.all { it }) {
                // 許可されたら通信機能の準備へ進む（後で実装）
            } else {
                // 拒否された場合の処理（本来は説明ダイアログを出す）
            }
        }

        // 3. 実行
        requestPermissionLauncher.launch(permissions)

        setContent {
            // UIコード
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    P2PMessageAppTheme {
        Greeting("Android")
    }
}