package com.example.xfriction

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent

class XGuardAccessibilityService : AccessibilityService() {

    companion object {
        const val EXTRA_SOURCE_PACKAGE = "source_package"
    }

    // 直前にフォアグラウンドにいたアプリのパッケージ名
    private var lastForegroundPackage: String? = null

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return

        val packageName = event.packageName?.toString() ?: return

        // 自分自身（チャレンジ画面）の遷移は無視する
        if (packageName == this.packageName) {
            lastForegroundPackage = packageName
            return
        }

        val targets = getTargetPackages()
        val isTarget = targets.contains(packageName)
        // 直前が別アプリからの遷移だった場合のみ発火させる
        // （同じアプリ内の画面遷移で何度も出ないようにするため）
        val cameFromOtherApp = lastForegroundPackage != packageName

        if (isTarget && cameFromOtherApp) {
            // 直前に正解してチャレンジ画面を閉じたことによる復帰であれば、
            // 再出題せずスルーする
            if (!ChallengeGate.consumeIfRecentlySolved(packageName)) {
                launchChallenge(packageName)
            }
        }

        lastForegroundPackage = packageName
    }

    private fun getTargetPackages(): Set<String> {
        val prefs = getSharedPreferences(Prefs.NAME, MODE_PRIVATE)
        val raw = prefs.getString(Prefs.KEY_TARGET_PACKAGES, Prefs.DEFAULT_PACKAGES)
            ?: Prefs.DEFAULT_PACKAGES
        return raw.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toSet()
    }

    private fun launchChallenge(sourcePackage: String) {
        val intent = Intent(this, ChallengeActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_SOURCE_PACKAGE, sourcePackage)
        }
        startActivity(intent)
    }

    override fun onInterrupt() {
        // 何もしない
    }
}
