package year2026.day02

import readInputAsString

class Day02(filePath: String) {

    private val input = readInputAsString(filePath)
    val masterPattern = "roygbv"

    fun part1(): Long {
        return counter(input)
    }

    fun part2(): Long {
        val sortedPattern = "rvbgyo"
        val sortedInput = input.toList().sortedBy { sortedPattern.indexOf(it) }.joinToString("")
        return counter(sortedInput)
    }

    private fun counter(input: String): Long {
        var patternIndex = 0
        var counter = 0L
        input.forEach { char ->
            val nextCharIndex = masterPattern.indexOf(char)
            counter += when {
                nextCharIndex > patternIndex -> nextCharIndex - patternIndex
                nextCharIndex < patternIndex -> masterPattern.length - (patternIndex - nextCharIndex)
                else -> masterPattern.length
            }

            patternIndex = nextCharIndex
        }
        return counter
    }
}
