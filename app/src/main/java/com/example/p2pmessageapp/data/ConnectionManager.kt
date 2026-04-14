package com.example.p2pmessageapp.data

import android.content.Context
import android.os.Handler
import android.os.Looper
import com.example.p2pmessageapp.logic.StrategyBandit
import com.example.p2pmessageapp.model.UserProfileFlags
import com.google.android.gms.nearby.Nearby
import com.google.android.gms.nearby.connection.*
import kotlin.text.Charsets

class ConnectionManager(
    private val context: Context,
    private val myFlags: UserProfileFlags,
    private val onEncounterDetected: () -> Unit,
    private val onMessageReceived: (String, Boolean, String) -> Unit,
    private val onDebugLog: (String, Long, String) -> Unit
) {
    val bandit = StrategyBandit()

    private val connectionsClient = Nearby.getConnectionsClient(context)
    private val strategy = Strategy.P2P_CLUSTER
    private val serviceId = "com.example.p2pmessageapp.SERVICE_ID"

    private val discoveredEndpointsInSession = mutableSetOf<String>()
    private val opponentInfoMap = mutableMapOf<String, UserProfileFlags>()

    private var discoveryTime: Long = 0
    private var currentArm: Int = 0

    private val endpointDiscoveryCallback = object : EndpointDiscoveryCallback() {
        override fun onEndpointFound(endpointId: String, info: DiscoveredEndpointInfo) {
            discoveryTime = System.currentTimeMillis()

            if (!discoveredEndpointsInSession.contains(endpointId)) {
                discoveredEndpointsInSession.add(endpointId)
                onEncounterDetected()
            }

            val opponentFlags = UserProfileFlags.fromEndpointInfo(info.endpointName.toByteArray(Charsets.UTF_8))
            opponentInfoMap[endpointId] = opponentFlags

            if (isCriteriaMet(opponentFlags)) {
                currentArm = bandit.selectStrategy()
                val modeName = when(currentArm) { 0 -> "即攻"; 1 -> "3s待機"; else -> "5s待機" }
                onDebugLog("端末発見 ($modeName)", 0, "START")

                when (currentArm) {
                    0 -> requestConnection(endpointId)
                    1 -> postDelayedConnection(endpointId, 3000L)
                    2 -> postDelayedConnection(endpointId, 5000L)
                }
            }
        }

        override fun onEndpointLost(endpointId: String) {
            opponentInfoMap.remove(endpointId)
        }
    }

    private fun postDelayedConnection(endpointId: String, delay: Long) {
        Handler(Looper.getMainLooper()).postDelayed({
            if (opponentInfoMap.containsKey(endpointId)) {
                requestConnection(endpointId)
            } else {
                onDebugLog("待機中にロスト", delay, "CANCEL")
            }
        }, delay)
    }

    private fun requestConnection(endpointId: String) {
        onDebugLog("接続要求送信", System.currentTimeMillis() - discoveryTime, "REQUEST")
        connectionsClient.requestConnection("User", endpointId, connectionLifecycleCallback)
    }

    // 警告対策：引数 opponent を使うように修正（中身は今は true でOK）
    private fun isCriteriaMet(opponent: UserProfileFlags): Boolean {
        return opponent != null
    }

    private val connectionLifecycleCallback = object : ConnectionLifecycleCallback() {
        override fun onConnectionInitiated(endpointId: String, info: ConnectionInfo) {
            connectionsClient.acceptConnection(endpointId, payloadCallback)
        }

        override fun onConnectionResult(endpointId: String, result: ConnectionResolution) {
            val duration = System.currentTimeMillis() - discoveryTime
            val isSuccess = result.status.isSuccess

            bandit.update(currentArm, if (isSuccess) 1.0 else 0.0)
            onDebugLog("接続結果", duration, if (isSuccess) "SUCCESS" else "FAIL")

            if (isSuccess) {
                sendMessage(endpointId, "こんにちは！私は ${myFlags.age} 歳のユーザーです。")
            }
        }

        override fun onDisconnected(endpointId: String) {
            onDebugLog("切断", 0, "DISCONNECT")
        }
    }

    private val payloadCallback = object : PayloadCallback() {
        override fun onPayloadReceived(endpointId: String, payload: Payload) {
            val bytes = payload.asBytes() ?: return
            val content = String(bytes, Charsets.UTF_8)
            val opponent = opponentInfoMap[endpointId] ?: return

            val shouldShowDetails = opponent.showMyInfo && myFlags.seeOpponentInfo
            val attrString = "${opponent.age}歳・属性一致"

            onDebugLog("受信完了", System.currentTimeMillis() - discoveryTime, "RECEIVED")
            onMessageReceived(content, shouldShowDetails, attrString)
        }

        override fun onPayloadTransferUpdate(endpointId: String, update: PayloadTransferUpdate) {}
    }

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