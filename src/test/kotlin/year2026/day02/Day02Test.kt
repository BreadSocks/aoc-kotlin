package year2026.day02

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Test

class Day02Test {

    val dayWithExample1 by lazy { Day02("year2026/day02/example1") }
    val dayWithExample2 by lazy { Day02("year2026/day02/example2") }
    val dayWithExample3 by lazy { Day02("year2026/day02/example3") }
    val dayWithExample4 by lazy { Day02("year2026/day02/example4") }
    val dayWithExample5 by lazy { Day02("year2026/day02/example5") }
    val dayWithExample6 by lazy { Day02("year2026/day02/example6") }
    val dayWithExample7 by lazy { Day02("year2026/day02/example7") }
    val dayWithExample8 by lazy { Day02("year2026/day02/example8") }

    val dayWithInput by lazy { Day02("year2026/day02/input") }

    @Test
    fun part1Example1() {
        Assertions.assertEquals(16, dayWithExample1.part1())
    }

    @Test
    fun part1Example2() {
        Assertions.assertEquals(11, dayWithExample2.part1())
    }

    @Test
    fun part1Example3() {
        Assertions.assertEquals(30, dayWithExample3.part1())
    }

    @Test
    fun part1Example4() {
        Assertions.assertEquals(35, dayWithExample4.part1())
    }

    @Test
    fun part2Example1() {
        Assertions.assertEquals(32, dayWithExample5.part2())
    }

    @Test
    fun part2Example2() {
        Assertions.assertEquals(33, dayWithExample6.part2())
    }

    @Test
    fun part2Example3() {
        Assertions.assertEquals(55, dayWithExample7.part2())
    }

    @Test
    fun part2Example4() {
        Assertions.assertEquals(103, dayWithExample8.part2())
    }

    @Test
    fun part1() {
        Assertions.assertEquals(3564, dayWithInput.part1())
    }

    @Test
    fun part2() {
        Assertions.assertEquals(5713, dayWithInput.part2())
    }
}
