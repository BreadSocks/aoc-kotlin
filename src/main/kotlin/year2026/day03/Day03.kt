package year2026.day03

import Point
import readInput
import toGrid

class Day03(filePath: String) {

    private val input = readInput(filePath).toGrid()

    fun part1(): Long {
        return findSquares()
    }

    fun part2(): Long {
        return findSquares(true)
    }

    private fun findSquares(allowTilts: Boolean = false): Long {
        val dyRange = if (allowTilts) 0 until input.height else 0..0
        return input.findAll('#').flatMap { topLeft ->
            (1 until input.width).flatMap { dx ->
                dyRange.map { dy ->
                    val side = Point(dx, dy)
                    val across = Point(-side.y, side.x)
                    listOf(
                        topLeft,
                        topLeft + side,
                        topLeft + side + across,
                        topLeft + across
                    )
                }
            }.filter { corners ->
                corners.all { input[it] == '#' }
            }
        }.toList().size.toLong()
    }
}
