package year2026.day08

import readInput

class Day08(filePath: String) {

    private val input = readInput(filePath)
    private val seed = input.first().removePrefix("Seed: ")
    private val passwordStart = input[1].removePrefix("Password start: ").toInt()
    private val passwordLength = input[2].removePrefix("Password length: ").toInt()

    fun part1(): String {
        var password = seed
        var step = 1
        while (password.length < passwordStart + passwordLength) {
            password += password.substring(step -1, step -1 + step).reversed()
            step++
        }
        return password.substring(startIndex = passwordStart - 1, endIndex = passwordStart - 1 + passwordLength)
    }

    fun part2(): String {
        return ""
    }
}
