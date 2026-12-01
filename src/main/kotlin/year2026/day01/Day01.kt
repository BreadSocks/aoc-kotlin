package year2026.day01

import multiplyOf
import readInput

class Day01(filePath: String) {

    private val input = readInput(filePath).map { it.toInt() }
    private val entries = input.groupBy { it }
        .toSortedMap()
        .entries
        .sortedBy { it.value.count() }

    fun part1(): Long {
        return entries
            .takeLast(3)
            .multiplyOf { it.key }
    }

    fun part2(): Long {
        return entries
            .take(3)
            .multiplyOf { it.key }
    }
}
