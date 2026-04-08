package com.example.p2pmessageapp

import com.example.p2pmessageapp.model.UserProfileFlags
import org.junit.Test

import org.junit.Assert.*

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class UserProfileFlagsTest {
    @Test
    fun `packing and unpacking should return same values`() {
        val original = UserProfileFlags(
            gender = 1,
            age = 127,
            bloodType = 3,
            occupation = 5,
            replyOk = true,
            interests = 21,
            isEmergency = true
        )

        val packed = original.pack()
        val unpacked = UserProfileFlags.unpack(packed)

        assert(original == unpacked)
    }
}