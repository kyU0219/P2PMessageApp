package com.example.p2pmessageapp.data

import android.content.Context
import com.example.p2pmessageapp.model.UserProfileFlags
import com.google.android.gms.nearby.Nearby
import com.google.android.gms.nearby.connection.*
import kotlin.text.Charsets

class ConnectionManager(
    private val context: Context,
    private val myFlags: UserProfileFlags // userNicknameの代わりに自分の属性を保持
) {

    private val connectionsClient = Nearby.getConnectionsClient(context)

    // 【警告修正】プライベートな変数は小文字のcamelCaseで書くのがKotlin流
    private val strategy = Strategy.P2P_CLUSTER
    private val serviceId = "com.example.p2pmessageapp.SERVICE_ID"

    private val discoveredEndpointsInSession = mutableSetOf<String>()

    /**
     * 周囲の端末を探す（Discovery）時のイベントハンドラ
     */
    private val endpointDiscoveryCallback = object : EndpointDiscoveryCallback() {
        override fun onEndpointFound(endpointId: String, info: DiscoveredEndpointInfo) {
            // 1. カウント処理
            if (!discoveredEndpointsInSession.contains(endpointId)) {
                discoveredEndpointsInSession.add(endpointId)
                println("新規すれ違い！ ID: $endpointId")
            }

            // 2. 属性復元
            val receivedBytes = info.endpointName.toByteArray(Charsets.UTF_8)
            val opponentFlags = UserProfileFlags.fromEndpointInfo(receivedBytes)

            // 3. マッチング判定（自分と同じ属性かどうか）
            if (isCriteriaMet(opponentFlags)) {
                connectionsClient.requestConnection(
                    "User",
                    endpointId,
                    connectionLifecycleCallback
                )
            }
        }

        override fun onEndpointLost(endpointId: String) {}
    }

    private fun isCriteriaMet(opponent: UserProfileFlags): Boolean {
        if (opponent.isEmergency) return true
        return opponent.age == myFlags.age &&
                opponent.gender == myFlags.gender &&
                opponent.occupation == myFlags.occupation &&
                opponent.interests == myFlags.interests
    }

    private val connectionLifecycleCallback = object : ConnectionLifecycleCallback() {
        override fun onConnectionInitiated(endpointId: String, info: ConnectionInfo) {
            connectionsClient.acceptConnection(endpointId, payloadCallback)
        }

        override fun onConnectionResult(endpointId: String, result: ConnectionResolution) {
            if (result.status.isSuccess) {
                println("接続成功: $endpointId")
            }
        }

        override fun onDisconnected(endpointId: String) {}
    }

    private val payloadCallback = object : PayloadCallback() {
        override fun onPayloadReceived(endpointId: String, payload: Payload) {
            // 受信処理は後ほどRoomと連携
        }

        override fun onPayloadTransferUpdate(endpointId: String, update: PayloadTransferUpdate) {}
    }

    fun startAdvertising() {
        val options = AdvertisingOptions.Builder().setStrategy(strategy).build()
        val myInfoString = String(myFlags.toEndpointInfo(), Charsets.UTF_8)

        connectionsClient.startAdvertising(
            myInfoString,
            serviceId,
            connectionLifecycleCallback,
            options
        )
    }

    fun startDiscovery() {
        val options = DiscoveryOptions.Builder().setStrategy(strategy).build()
        connectionsClient.startDiscovery(
            serviceId,
            endpointDiscoveryCallback,
            options
        )
    }

    fun sendMessage(endpointId: String, messageText: String) {
        val payload = Payload.fromBytes(messageText.toByteArray(Charsets.UTF_8))
        connectionsClient.sendPayload(endpointId, payload)
    }
}