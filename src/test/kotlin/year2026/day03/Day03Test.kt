package year2026.day03

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Test

class Day03Test {

    val dayWithExample1 by lazy { Day03("year2026/day03/example1") }
    val dayWithExample2 by lazy { Day03("year2026/day03/example2") }
    val dayWithExample3 by lazy { Day03("year2026/day03/example3") }
    val dayWithExample4 by lazy { Day03("year2026/day03/example4") }
    val dayWithExample5 by lazy { Day03("year2026/day03/example5") }
    val dayWithExample6 by lazy { Day03("year2026/day03/example6") }
    val dayWithExample7 by lazy { Day03("year2026/day03/example7") }
    val dayWithExample8 by lazy { Day03("year2026/day03/example8") }
    val dayWithExample9 by lazy { Day03("year2026/day03/example9") }
    val dayWithExample10 by lazy { Day03("year2026/day03/example10") }
    val dayWithExample11 by lazy { Day03("year2026/day03/example11") }
    val dayWithExample12 by lazy { Day03("year2026/day03/example12") }
    val dayWithExample13 by lazy { Day03("year2026/day03/example13") }
    val dayWithExample14 by lazy { Day03("year2026/day03/example14") }
    val dayWithExample15 by lazy { Day03("year2026/day03/example15") }
    val dayWithExample16 by lazy { Day03("year2026/day03/example16") }
    val dayWithExample17 by lazy { Day03("year2026/day03/example17") }
    val dayWithExample18 by lazy { Day03("year2026/day03/example18") }

    val dayWithInput by lazy { Day03("year2026/day03/input") }

    @Test
    fun part1Example1() {
        Assertions.assertEquals(1, dayWithExample1.part1())
    }

    @Test
    fun part1Example2() {
        Assertions.assertEquals(1, dayWithExample2.part1())
    }

    @Test
    fun part1Example3() {
        Assertions.assertEquals(1, dayWithExample3.part1())
    }

    @Test
    fun part1Example4() {
        Assertions.assertEquals(1, dayWithExample4.part1())
    }

    @Test
    fun part1Example5() {
        Assertions.assertEquals(2, dayWithExample5.part1())
    }

    @Test
    fun part1Example6() {
        Assertions.assertEquals(2, dayWithExample6.part1())
    }

    @Test
    fun part1Example7() {
        Assertions.assertEquals(2, dayWithExample7.part1())
    }

    @Test
    fun part1Example8() {
        Assertions.assertEquals(2, dayWithExample8.part1())
    }

    @Test
    fun part1Example9() {
        Assertions.assertEquals(5, dayWithExample9.part1())
    }

    @Test
    fun part1Example10() {
        Assertions.assertEquals(30, dayWithExample10.part1())
    }

    @Test
    fun part2Example1() {
        Assertions.assertEquals(1, dayWithExample11.part2())
    }

    @Test
    fun part2Example2() {
        Assertions.assertEquals(1, dayWithExample12.part2())
    }

    @Test
    fun part2Example3() {
        Assertions.assertEquals(1, dayWithExample13.part2())
    }

    @Test
    fun part2Example4() {
        Assertions.assertEquals(1, dayWithExample14.part2())
    }

    @Test
    fun part2Example5() {
        Assertions.assertEquals(6, dayWithExample15.part2())
    }

    @Test
    fun part2Example6() {
        Assertions.assertEquals(6, dayWithExample16.part2())
    }

    @Test
    fun part2Example7() {
        Assertions.assertEquals(5, dayWithExample17.part2())
    }

    @Test
    fun part2Example8() {
        Assertions.assertEquals(196, dayWithExample18.part2())
    }

    @Test
    fun part1() {
        Assertions.assertEquals(357, dayWithInput.part1())
    }

    @Test
    fun part2() {
        Assertions.assertEquals(1588, dayWithInput.part2())
    }
}
