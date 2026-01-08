package com.yourname.harihassan

object LevelUtils {
    /**
     * Calculates the current level and the progress towards the next level.
     * 
     * Formula derived from user request:
     * Level 1 requires 5 tests.
     * Level 2 requires 7 tests (5 + 2).
     * Level 10 requires 15 tests (10 + 5).
     * General Rule: Required tests for Level N = N + 5.
     * (Except Level 1 is fixed at 5).
     * 
     * @param totalTests The total number of assessments the user has completed.
     * @return A Triple containing:
     *  - first: currentLevel (Int)
     *  - second: testsInCurrentLevel (Int) - how many tests done in this level
     *  - third: testsRequiredForNextLevel (Int) - total tests needed to pass this level
     */
    fun calculateLevelInfo(totalTests: Int): Triple<Int, Int, Int> {
        var level = 1
        var remainingTests = totalTests
        var requiredForNext = 5 // Level 1 requires 5
        
        while (remainingTests >= requiredForNext) {
            remainingTests -= requiredForNext
            level++
            requiredForNext = level + 5 // Level N requires N + 5
        }
        
        return Triple(level, remainingTests, requiredForNext)
    }

    fun getLevel(totalTests: Int): Int {
        return calculateLevelInfo(totalTests).first
    }
}
