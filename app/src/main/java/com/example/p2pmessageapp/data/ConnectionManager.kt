package com.example.p2pmessageapp.data

import android.content.Context
import androidx.compose.ui.text.style.LineBreak
import com.example.p2pmessageapp.model.UserProfileFlags
import com.google.android.gms.nearby.Nearby
import com.google.android.gms.nearby.connection.*

class ConnectionManager(private val context: Context, private val userNickname: String) {

    // 1. Nearby Connections のクライアント
    private val connectionsClient = Nearby.getConnectionsClient(context)

    // 2. 通信の「戦略」設定
    private val STRATEGY = LineBreak.Strategy.P2P_CLUSTER

    // 3. サービスID（このアプリ同士だけで繋がるための識別子）
    private val SERVICE_ID = "com.example.p2pmessageapp.SERVICE_ID"

    // 同じセッション（アプリ起動中）で重複カウントしないためのメモ
    private val discoveredEndpointsInSession = mutableSetOf<String>()

    /**
     * 【手順2】周囲の端末を探す（Discovery）時のイベントハンドラ
     */
    private val endpointDiscoveryCallback = object : EndpointDiscoveryCallback() {
        override fun onEndpointFound(endpointId: String, info: DiscoveredEndpointInfo) {

            // 1. すれ違い人数のカウント（新規発見時のみ）
            if (!discoveredEndpointsInSession.contains(endpointId)) {
                discoveredEndpointsInSession.add(endpointId)
                // TODO: ここでViewModel等に「人数増えたよ」と伝える処理を後で書く
                println("新規すれ違い！ ID: $endpointId")
            }

            // 2. 相手の属性フラグを復元
            val receivedBytes = info.endpointName.toByteArray(Charsets.UTF_8)
            val opponentFlags = UserProfileFlags.fromEndpointInfo(receivedBytes)

            // 3. 【手順3】マッチング判定（自分と同じ属性かどうか）
            if (isCriteriaMet(opponentFlags)) {
                // 条件一致！接続リクエストを送る
                connectionsClient.requestConnection("User", endpointId, connectionLifecycleCallback)
            }
        }

        override fun onEndpointLost(endpointId: String) {
            // 圏外に去った時の処理（必要に応じて）
        }
    }

    /**
     * 【手順3】マッチングの具体的条件（自分と同じ属性ならマッチ）
     */
    private fun isCriteriaMet(opponent: UserProfileFlags): Boolean {
        // 災害時は最優先（属性に関わらず助け合う）
        if (opponent.isEmergency) return true

        // 基本は「自分と同じ属性」かどうかをチェック
        // 全て一致させるか、重要なものだけ一致させるか選べます
        return opponent.age == myFlags.age &&
                opponent.gender == myFlags.gender &&
                opponent.occupation == myFlags.occupation &&
                opponent.interests == myFlags.interests
    }

    // 接続のライフサイクル（承諾、切断など）を管理するコールバック
    private val connectionLifecycleCallback = object : ConnectionLifecycleCallback() {
        override fun onConnectionInitiated(endpointId: String, info: ConnectionInfo) {
            // 接続リクエストが来た時の処理。自動で承諾する設定にする予定。
            connectionsClient.acceptConnection(endpointId, payloadCallback)
        }

        override fun onConnectionResult(endpointId: String, result: ConnectionResolution) {
            // 接続が成功したかどうかの結果
        }

        override fun onDisconnected(endpointId: String) {
            // 切断された時
        }
    }

    // メッセージが届いた時の処理
    private val payloadCallback = object : PayloadCallback() {
        override fun onPayloadReceived(endpointId: String, payload: Payload) {
            // ここでメッセージをRoom DBに保存する
        }

        override fun onPayloadTransferUpdate(endpointId: String, update: PayloadTransferUpdate) {
            // 転送状況の更新
        }
    }

    // 4. 周囲に自分を知らせる（Advertising）を開始する
    fun startAdvertising(userFlags: UserProfileFlags) {
        val options = AdvertisingOptions.Builder().setStrategy(STRATEGY).build()
        connectionsClient.startAdvertising(
            "User", // 相手に見える名前
            SERVICE_ID,   // アプリ識別子
            connectionLifecycleCallback, // 接続時のイベント
            options
        ).addOnSuccessListener {
            // Advertising成功。周囲の端末から見える状態
        }
    }

    // 5. 周囲の端末を探す（Discovery）を開始する
    fun startDiscovery() {
        val options = DiscoveryOptions.Builder().setStrategy(STRATEGY).build()
        connectionsClient.startDiscovery(
            SERVICE_ID,
            endpointDiscoveryCallback, // 端末を見つけた時のイベント
            options
        )
    }

    // --- ここにCallbackの実装が続く ---

    private val endpointDiscoveryCallback = object : EndpointDiscoveryCallback() {
        override fun onEndpointFound(endpointId: String, info: DiscoveredEndpointInfo) {
            // 1. 相手が送ってきた属性フラグを復元
            // info.endpointName には Advertising 側が設定した文字列（バイト列）が入っている
            val receivedBytes = info.endpointName.toByteArray(Charsets.UTF_8)
            val opponentFlags = UserProfileFlags.fromEndpointInfo(receivedBytes)

            // 2. マッチング判定（例：年齢が近い、または特定の興味があるか）
            if (shouldConnect(opponentFlags)) {
                // 条件一致！ここで初めて「接続リクエスト」を送る
                connectionsClient.requestConnection("User", endpointId, connectionLifecycleCallback)
            } else {
                // 条件不一致。この相手とはこれ以上何もしない（節電）
            }
        }

        override fun onEndpointLost(endpointId: String) {
            // 端末が圏外に去った時の処理
        }
    }

    // 簡易的なマッチングロジックの例
    private fun shouldConnect(opponent: UserProfileFlags): Boolean {
        // 自分のターゲット条件（例：同年代）と照らし合わせる
        // 今回はとりあえず「返信OK」の人なら繋ぐ、という例
        return opponent.replyOk
    }

    // 接続完了後に呼ばれる Callback 内で実行するイメージ
    fun sendMessage(endpointId: String, messageText: String) {
        val payload = Payload.fromBytes(messageText.toByteArray(Charsets.UTF_8))
        connectionsClient.sendPayload(endpointId, payload)
    }
}