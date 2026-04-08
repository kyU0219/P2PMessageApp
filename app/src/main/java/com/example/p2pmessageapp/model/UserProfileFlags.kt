package com.example.p2pmessageapp.model

import com.example.p2pmessageapp.model.UserProfileFlags.Companion.unpack

/**
 * ユーザー属性を32bit(Int)にパッキングして管理するクラス
 */
data class UserProfileFlags(
    val gender: Int,      // 0: 男性, 1: 女性 (1bit)
    val age: Int,         // 0-127 (7bit)
    val bloodType: Int,   // 0-7 (3bit)
    val occupation: Int,  // 0-7 (3bit)
    val replyOk: Boolean, // true/false (1bit)
    val interests: Int,   // 0-31 (5bit)
    val isEmergency: Boolean = false // 災害モードフラグ (1bit)
) {

    // UserProfileFlags.kt 内に追加
    fun toEndpointInfo(): ByteArray {
        val packed = pack() // 前に作った 32bit Int を取得
        // Int(4バイト) を ByteArray に変換する
        return byteArrayOf(
            (packed shr 24).toByte(),
            (packed shr 16).toByte(),
            (packed shr 8).toByte(),
            packed.toByte()
        )
    }

    companion object {
        // バイト配列からフラグを復元する
        fun fromEndpointInfo(info: ByteArray): UserProfileFlags {
            if (info.size < 4) return UserProfileFlags(0, 0, 0, 0, false, 0)
            val packed = (info[0].toInt() shl 24) or
                    ((info[1].toInt() and 0xFF) shl 16) or
                    ((info[2].toInt() and 0xFF) shl 8) or
                    (info[3].toInt() and 0xFF)
            return unpack(packed)
        }
    }
    fun pack(): Int {
        var f = 0
        f = f or (gender and 0x01)
        f = f or ((age and 0x7F) shl 1)
        f = f or ((bloodType and 0x07) shl 8)
        f = f or ((occupation and 0x07) shl 11)
        f = f or ((if (replyOk) 1 else 0) shl 14)
        f = f or ((interests and 0x1F) shl 15)
        f = f or ((if (isEmergency) 1 else 0) shl 20)
        return f
    }

    companion object {
        fun unpack(f: Int): UserProfileFlags {
            return UserProfileFlags(
                gender = f and 0x01,
                age = (f shr 1) and 0x7F,
                bloodType = (f shr 8) and 0x07,
                occupation = (f shr 11) and 0x07,
                replyOk = ((f shr 14) and 0x01) == 1,
                interests = (f shr 15) and 0x1F,
                isEmergency = ((f shr 20) and 0x01) == 1
            )
        }
    }
}

