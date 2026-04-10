package com.example.p2pmessageapp.model

/**
 * ユーザーの属性フラグを管理するクラス
 */
data class UserProfileFlags(
    val gender: Int,      // 性別: 1bit
    val age: Int,         // 年齢: 7bit
    val bloodType: Int,   // 血液型: 3bit
    val occupation: Int,  // 職業: 3bit
    val replyOk: Boolean, // 返信可否: 1bit
    val interests: Int,   // 興味: 5bit
    val isEmergency: Boolean = false, // 災害フラグ: 1bit
    val showMyInfo: Boolean = true,
    val seeOpponentInfo: Boolean = true,
    val reserved: Int = 0 // 予備
) {

    // 自分の属性を 32bit Int にパッキングする
    fun pack(): Int {
        var p = 0
        p = p or (gender and 0x01)
        p = (p shl 7) or (age and 0x7F)
        p = (p shl 3) or (bloodType and 0x07)
        p = (p shl 3) or (occupation and 0x07)
        p = (p shl 1) or (if (replyOk) 1 else 0)
        p = (p shl 5) or (interests and 0x1F)
        p = (p shl 1) or (if (isEmergency) 1 else 0)
        return p
    }

    // Nearby Connections 用にバイト配列に変換する
    fun toEndpointInfo(): ByteArray {
        val packed = pack()
        return byteArrayOf(
            (packed shr 24).toByte(),
            (packed shr 16).toByte(),
            (packed shr 8).toByte(),
            packed.toByte()
        )
    }

    // ★ 道具箱（companion object）はここから1つだけ！
    companion object {

        // 32bit Int からクラスを復元する
        fun unpack(p: Int): UserProfileFlags {
            val isEmergency = (p and 0x01) != 0
            val interests = (p shr 1) and 0x1F
            val replyOk = (p shr 6) and 0x01 != 0
            val occupation = (p shr 7) and 0x07
            val bloodType = (p shr 10) and 0x07
            val age = (p shr 13) and 0x7F
            val gender = (p shr 20) and 0x01
            return UserProfileFlags(gender, age, bloodType, occupation, replyOk, interests, isEmergency)
        }

        // バイト配列からクラスを復元する
        fun fromEndpointInfo(info: ByteArray): UserProfileFlags {
            if (info.size < 4) return UserProfileFlags(0, 0, 0, 0, false, 0)
            val packed = (info[0].toInt() shl 24) or
                    ((info[1].toInt() and 0xFF) shl 16) or
                    ((info[2].toInt() and 0xFF) shl 8) or
                    (info[3].toInt() and 0xFF)
            return unpack(packed)
        }
    }
}