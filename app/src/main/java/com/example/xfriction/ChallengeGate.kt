package com.example.xfriction

/**
 * チャレンジ画面を正解して閉じた直後、Xの画面に戻ってきたことを
 * 「新規の起動」と誤検知して再出題しないようにするためのゲート。
 *
 * ChallengeActivityで正解した際に markSolved() を呼び、
 * XGuardAccessibilityService は対象アプリへの遷移を検知した際に
 * consumeIfRecentlySolved() を呼んで「直前に解いたことによる復帰」かどうかを判定する。
 */
object ChallengeGate {

    // この時間内にXへ戻ってきた場合は「正解による復帰」とみなす
    private const val GRACE_PERIOD_MS = 3000L

    @Volatile
    private var solvedPackage: String? = null

    @Volatile
    private var solvedAt: Long = 0L

    fun markSolved(packageName: String) {
        solvedPackage = packageName
        solvedAt = System.currentTimeMillis()
    }

    /**
     * 指定パッケージが「直前に正解して閉じたことによる復帰」であれば true を返し、
     * 状態を消費（クリア）する。falseの場合は何もしない。
     */
    fun consumeIfRecentlySolved(packageName: String): Boolean {
        val isMatch = solvedPackage == packageName &&
            (System.currentTimeMillis() - solvedAt) < GRACE_PERIOD_MS
        if (isMatch) {
            solvedPackage = null
            solvedAt = 0L
        }
        return isMatch
    }
}
