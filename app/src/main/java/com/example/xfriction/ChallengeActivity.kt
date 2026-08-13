package com.example.xfriction

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.xfriction.databinding.ActivityChallengeBinding

class ChallengeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChallengeBinding
    private var currentAnswer: Int = 0

    // このチャレンジがどのアプリの起動によって表示されたか
    private val sourcePackage: String by lazy {
        intent.getStringExtra(XGuardAccessibilityService.EXTRA_SOURCE_PACKAGE) ?: ""
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChallengeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        recordTrigger()
        newProblem()

        binding.btnAnswer.setOnClickListener {
            val value = binding.editAnswer.text.toString().toIntOrNull()
            if (value != null && value == currentAnswer) {
                // 正解 → 元のアプリへの復帰は再出題の対象外にしてから閉じる
                if (sourcePackage.isNotEmpty()) {
                    ChallengeGate.markSolved(sourcePackage)
                }
                finish()
            } else {
                binding.textError.text = "不正解です。もう一度計算してください。"
                binding.editAnswer.text?.clear()
                newProblem()
            }
        }

        binding.btnGiveUp.setOnClickListener {
            goHome()
        }
    }

    private fun newProblem() {
        val prefs = getSharedPreferences(Prefs.NAME, MODE_PRIVATE)
        val difficulty = prefs.getInt(Prefs.KEY_DIFFICULTY, Prefs.DIFFICULTY_NORMAL)
        val operators = prefs.getString(Prefs.KEY_OPERATORS, Prefs.DEFAULT_OPERATORS)
            ?.split(",")
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?.toSet()
            ?: setOf(Prefs.DEFAULT_OPERATORS)
        val problem = MathProblem.generate(difficulty, operators)
        currentAnswer = problem.answer
        binding.textProblem.text = problem.question
    }

    private fun recordTrigger() {
        val prefs = getSharedPreferences(Prefs.NAME, MODE_PRIVATE)
        val key = Prefs.KEY_COUNT_PREFIX + Prefs.todayKey()
        val count = prefs.getInt(key, 0)
        prefs.edit().putInt(key, count + 1).apply()
    }

    private fun goHome() {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        startActivity(intent)
        finish()
    }

    // 戻るボタンでXの画面に戻れてしまわないよう、ホームに戻す
    override fun onBackPressed() {
        goHome()
    }
}
