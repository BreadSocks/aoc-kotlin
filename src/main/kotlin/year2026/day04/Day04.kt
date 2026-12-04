package year2026.day04

import readInput

class Day04(filePath: String) {

    private val input = readInput(filePath)

    fun part1(): Long {
        val barcodeLengths = input.map { barcode ->
            minimumRepeatingLength(barcode)
        }
        return barcodeLengths.sum()
    }

    fun part2(): Long {
        val barcode = input.joinToString(separator = "")
        val minLength = minimumRepeatingLength(barcode)
        return minLength
    }

    fun minimumRepeatingLength(barcode: String): Long {
        (1..barcode.length).forEach { groupingLength ->
            val chosen = arrayOfNulls<Char>(groupingLength)
            var found = true
            for (index in barcode.indices) {
                val char = barcode[index]
                if (char == '?') continue
                val position = index % groupingLength
                if (chosen.getOrNull(position) == null) {
                    chosen[position] = char
                } else if (chosen[position] != char) {
                    found = false
                    break
                }
            }
            if (found) return groupingLength.toLong()
        }
        return barcode.length.toLong()
    }
}
