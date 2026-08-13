package com.example.xfriction

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.provider.Settings
import android.text.TextUtils
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.xfriction.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var prefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefs = getSharedPreferences(Prefs.NAME, MODE_PRIVATE)

        binding.editPackages.setText(
            prefs.getString(Prefs.KEY_TARGET_PACKAGES, Prefs.DEFAULT_PACKAGES)
        )

        val savedOperators = prefs.getString(Prefs.KEY_OPERATORS, Prefs.DEFAULT_OPERATORS)
            ?.split(",")
            ?.map { it.trim() }
            ?.toSet()
            ?: setOf(Prefs.DEFAULT_OPERATORS)
        binding.checkAdd.isChecked = savedOperators.contains(Prefs.OP_ADD)
        binding.checkSub.isChecked = savedOperators.contains(Prefs.OP_SUB)
        binding.checkMul.isChecked = savedOperators.contains(Prefs.OP_MUL)

        when (prefs.getInt(Prefs.KEY_DIFFICULTY, Prefs.DIFFICULTY_NORMAL)) {
            Prefs.DIFFICULTY_EASY -> binding.radioEasy.isChecked = true
            Prefs.DIFFICULTY_HARD -> binding.radioHard.isChecked = true
            else -> binding.radioNormal.isChecked = true
        }

        binding.btnSave.setOnClickListener {
            val packages = binding.editPackages.text.toString().trim()
            if (TextUtils.isEmpty(packages)) {
                Toast.makeText(this, "対象アプリのパッケージ名を入力してください", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val selectedOperators = mutableListOf<String>()
            if (binding.checkAdd.isChecked) selectedOperators.add(Prefs.OP_ADD)
            if (binding.checkSub.isChecked) selectedOperators.add(Prefs.OP_SUB)
            if (binding.checkMul.isChecked) selectedOperators.add(Prefs.OP_MUL)
            if (selectedOperators.isEmpty()) {
                Toast.makeText(this, "演算を1つ以上選択してください", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val difficulty = when (binding.radioGroupDifficulty.checkedRadioButtonId) {
                binding.radioEasy.id -> Prefs.DIFFICULTY_EASY
                binding.radioHard.id -> Prefs.DIFFICULTY_HARD
                else -> Prefs.DIFFICULTY_NORMAL
            }
            prefs.edit()
                .putString(Prefs.KEY_TARGET_PACKAGES, packages)
                .putInt(Prefs.KEY_DIFFICULTY, difficulty)
                .putString(Prefs.KEY_OPERATORS, selectedOperators.joinToString(","))
                .apply()
            Toast.makeText(this, "設定を保存しました", Toast.LENGTH_SHORT).show()
        }

        binding.btnOpenAccessibilitySettings.setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
    }

    override fun onResume() {
        super.onResume()
        updateStatus()
    }

    private fun updateStatus() {
        val enabled = AccessibilityUtils.isAccessibilityServiceEnabled(
            this, XGuardAccessibilityService::class.java
        )
        binding.textStatus.text = if (enabled) {
            "状態: 有効（監視中）"
        } else {
            "状態: 無効（下のボタンから設定してください）"
        }

        val today = Prefs.todayKey()
        val count = prefs.getInt(Prefs.KEY_COUNT_PREFIX + today, 0)
        binding.textCount.text = "本日、面倒な思いをして開いた回数: $count 回"
    }
}
