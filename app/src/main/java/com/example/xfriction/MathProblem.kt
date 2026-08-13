package com.example.xfriction

import kotlin.random.Random

object MathProblem {

    data class Problem(val question: String, val answer: Int)

    /**
     * @param difficulty 数値の大きさ（桁数）の難易度
     * @param operators 出題対象とする演算子の集合（空の場合は掛け算にフォールバック）
     */
    fun generate(difficulty: Int, operators: Set<String>): Problem {
        val opsToUse = if (operators.isEmpty()) setOf(Prefs.OP_MUL) else operators
        return when (opsToUse.random()) {
            Prefs.OP_ADD -> generateAddition(difficulty)
            Prefs.OP_SUB -> generateSubtraction(difficulty)
            else -> generateMultiplication(difficulty)
        }
    }

    /**
     * 難易度ごとの数値ペアを生成する。演算子によらず同じ数値パターンを使う。
     * 簡単: 1桁 × 1桁 / 普通: 2桁 × 1桁 / 難しい: 2桁 × 2桁
     */
    private fun randomPairForDifficulty(difficulty: Int): Pair<Int, Int> {
        return when (difficulty) {
            Prefs.DIFFICULTY_EASY -> Pair(Random.nextInt(1, 10), Random.nextInt(1, 10))
            Prefs.DIFFICULTY_HARD -> Pair(Random.nextInt(10, 100), Random.nextInt(10, 100))
            else -> Pair(Random.nextInt(10, 100), Random.nextInt(2, 10))
        }
    }

    private fun generateAddition(difficulty: Int): Problem {
        val (a, b) = randomPairForDifficulty(difficulty)
        return Problem("$a + $b = ?", a + b)
    }

    private fun generateSubtraction(difficulty: Int): Problem {
        var (a, b) = randomPairForDifficulty(difficulty)
        // 答えがマイナスにならないよう、大きい方から小さい方を引く
        if (a < b) {
            val tmp = a
            a = b
            b = tmp
        }
        return Problem("$a - $b = ?", a - b)
    }

    private fun generateMultiplication(difficulty: Int): Problem {
        val (a, b) = randomPairForDifficulty(difficulty)
        return Problem("$a × $b = ?", a * b)
    }
}
