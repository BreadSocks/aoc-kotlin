package year2026.day04

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Test

class Day04Test {

    val dayWithExample1 by lazy { Day04("year2026/day04/example1") }
    val dayWithExample2 by lazy { Day04("year2026/day04/example2") }
    val dayWithExample3 by lazy { Day04("year2026/day04/example3") }

    val dayWithInput by lazy { Day04("year2026/day04/input") }

    @Test
    fun part1Example1() {
        Assertions.assertEquals(16, dayWithExample1.part1())
    }

    @Test
    fun part2Example1() {
        Assertions.assertEquals(16, dayWithExample2.part2())
    }

    @Test
    fun part2Example2() {
        Assertions.assertEquals(16, dayWithExample3.part2())
    }

    @Test
    fun part1() {
        Assertions.assertEquals(7897, dayWithInput.part1())
    }

    @Test
    fun part2() {
        Assertions.assertEquals(1589, dayWithInput.part2())
    }
}
