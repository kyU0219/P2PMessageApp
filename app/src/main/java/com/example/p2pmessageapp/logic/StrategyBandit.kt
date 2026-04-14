package com.example.p2pmessageapp.logic

import java.util.Locale // ★Localeをインポート
import kotlin.math.ln
import kotlin.math.sqrt

class StrategyBandit {
    // 初期化ラムダ { 0 } は不要（自動で0になる）なので削除
    private val armCounts = LongArray(3)
    private val armScores = DoubleArray(3)
    private var totalTrials = 0L

    fun selectStrategy(): Int {
        if (totalTrials < 3) return totalTrials.toInt()

        var bestArm = 0
        var maxUCB = -1.0

        for (i in 0 until 3) {
            val average = armScores[i]
            val bonus = sqrt(2.0 * ln(totalTrials.toDouble()) / armCounts[i])
            val ucbValue = average + bonus

            if (ucbValue > maxUCB) {
                maxUCB = ucbValue
                bestArm = i
            }
        }
        return bestArm
    }

    fun update(armIndex: Int, reward: Double) {
        armCounts[armIndex]++
        totalTrials++
        armScores[armIndex] += (reward - armScores[armIndex]) / armCounts[armIndex]
    }

    fun getStatus(i: Int): String {
        // ★ Locale.US を指定して、小数点の解釈を固定する（バグ防止）
        return "試行:${armCounts[i]}回 平均:${String.format(Locale.US, "%.2f", armScores[i])}"
    }
}