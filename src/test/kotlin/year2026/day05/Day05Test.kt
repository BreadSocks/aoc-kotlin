package year2026.day05

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Test

class Day05Test {

    val dayWithExample1 by lazy { Day05("year2026/day05/example1") }

    val dayWithInput by lazy { Day05("year2026/day05/input") }

    @Test
    fun part1Example1() {
        Assertions.assertEquals(4268, dayWithExample1.part1())
    }


    @Test
    fun part2Example1() {
        Assertions.assertEquals(35332647, dayWithExample1.part2())
    }

    @Test
    fun part1() {
        Assertions.assertEquals(24710, dayWithInput.part1())
    }

    @Test
    fun part2() {
        Assertions.assertEquals(41211994, dayWithInput.part2())
    }
}
