package year2026.day03

import Point
import readInput
import toGrid

class Day03(filePath: String) {

    private val input = readInput(filePath).toGrid()

    fun part1(): Long {
//        println("for for loop")
//        for (y in 0 until input.height) {
//            for (x in 0 until input.width) {
//                println("${input[Point(y, x)]}")
//            }
//        }
//        println("sequence loop")
//        input.points.forEach { println(input[it]) }

        return findSquares().size.toLong()
    }

    fun part2(): Long {
        return 0
    }

    private fun findSquares(): List<List<Point>> {
        return input.findAll('#').flatMap { topLeft ->
            (1 until input.width).map { size ->
                listOf(
                    topLeft,
                    topLeft + Point(size, 0),
                    topLeft + Point(0, size),
                    topLeft + Point(size, size)
                )
            }.filter { corners ->
                corners.all { input[it] == '#' }
            }
        }.toList()
    }
}
