package com.example.p2pmessageapp.data

import android.content.Context
import com.example.p2pmessageapp.model.UserProfileFlags
import com.google.android.gms.nearby.Nearby
import com.google.android.gms.nearby.connection.*
import kotlin.text.Charsets

class ConnectionManager(
    private val context: Context,
    private val myFlags: UserProfileFlags,
    private val onEncounterDetected: () -> Unit,
    // 引数は (内容, 表示フラグ, 属性文字列) の3つ
    private val onMessageReceived: (String, Boolean, String) -> Unit
) {
    private val connectionsClient = Nearby.getConnectionsClient(context)
    private val strategy = Strategy.P2P_CLUSTER
    private val serviceId = "com.example.p2pmessageapp.SERVICE_ID"

    private val discoveredEndpointsInSession = mutableSetOf<String>()
    // 相手の情報を一時的にメモしておく場所
    private val opponentInfoMap = mutableMapOf<String, UserProfileFlags>()

    private val endpointDiscoveryCallback = object : EndpointDiscoveryCallback() {
        override fun onEndpointFound(endpointId: String, info: DiscoveredEndpointInfo) {
            if (!discoveredEndpointsInSession.contains(endpointId)) {
                discoveredEndpointsInSession.add(endpointId)
                onEncounterDetected()
            }

            // 1. 発見した瞬間に属性を復元してメモする
            val opponentFlags = UserProfileFlags.fromEndpointInfo(info.endpointName.toByteArray(Charsets.UTF_8))
            opponentInfoMap[endpointId] = opponentFlags

            if (isCriteriaMet(opponentFlags)) {
                connectionsClient.requestConnection("User", endpointId, connectionLifecycleCallback)
            }
        }

        override fun onEndpointLost(endpointId: String) {
            opponentInfoMap.remove(endpointId) // 見失ったらメモを消す
        }
    }

    private fun isCriteriaMet(opponent: UserProfileFlags): Boolean = true

    private val connectionLifecycleCallback = object : ConnectionLifecycleCallback() {
        override fun onConnectionInitiated(endpointId: String, info: ConnectionInfo) {
            connectionsClient.acceptConnection(endpointId, payloadCallback)
        }

        override fun onConnectionResult(endpointId: String, result: ConnectionResolution) {
            if (result.status.isSuccess) {
                println("接続成功: $endpointId")
                // ★ ここでの表示処理（onMessageReceived）は不要です。
                // メッセージは下の payloadCallback で「実際に届いた時」に処理します。

                // 接続できたら挨拶を送る
                sendMessage(endpointId, "こんにちは！私は ${myFlags.age} 歳のユーザーです。")
            }
        }

        override fun onDisconnected(endpointId: String) {
            println("切断されました: $endpointId")
        }
    }

    private val payloadCallback = object : PayloadCallback() {
        override fun onPayloadReceived(endpointId: String, payload: Payload) {
            val bytes = payload.asBytes() ?: return
            val content = String(bytes, Charsets.UTF_8)

            // 2. ★ メモしておいた相手の属性を取り出す
            val opponent = opponentInfoMap[endpointId] ?: return

            // 3. ★ 相互合意ロジック
            val shouldShowDetails = opponent.showMyInfo && myFlags.seeOpponentInfo
            val attrString = "${opponent.age}歳・属性一致"

            // 4. ★ 3つの引数を渡して ViewModel へ報告
            onMessageReceived(content, shouldShowDetails, attrString)
        }

        override fun onPayloadTransferUpdate(endpointId: String, update: PayloadTransferUpdate) {}
    }

    // --- 以降 startAdvertising, startDiscovery, sendMessage は変更なし ---
    fun startAdvertising() {
        val options = AdvertisingOptions.Builder().setStrategy(strategy).build()
        val myInfoString = String(myFlags.toEndpointInfo(), Charsets.UTF_8)
        connectionsClient.startAdvertising(myInfoString, serviceId, connectionLifecycleCallback, options)
    }

    fun startDiscovery() {
        val options = DiscoveryOptions.Builder().setStrategy(strategy).build()
        connectionsClient.startDiscovery(serviceId, endpointDiscoveryCallback, options)
    }

    fun sendMessage(endpointId: String, messageText: String) {
        val payload = Payload.fromBytes(messageText.toByteArray(Charsets.UTF_8))
        connectionsClient.sendPayload(endpointId, payload)
    }
}