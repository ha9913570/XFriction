package com.example.xfriction

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Prefs {
    const val NAME = "xfriction_prefs"

    const val KEY_TARGET_PACKAGES = "target_packages"
    const val KEY_DIFFICULTY = "difficulty"
    const val KEY_OPERATORS = "operators"
    const val KEY_COUNT_PREFIX = "count_"

    const val DEFAULT_PACKAGES = "com.twitter.android"

    const val DIFFICULTY_EASY = 0
    const val DIFFICULTY_NORMAL = 1
    const val DIFFICULTY_HARD = 2

    const val OP_ADD = "add"
    const val OP_SUB = "sub"
    const val OP_MUL = "mul"
    const val DEFAULT_OPERATORS = OP_MUL

    fun todayKey(): String {
        val sdf = SimpleDateFormat("yyyyMMdd", Locale.JAPAN)
        return sdf.format(Date())
    }
}
