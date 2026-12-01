package year2026.day01

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Test

class Day01Test {

    val dayWithExamples by lazy { Day01("year2026/day01/example") }
    val dayWithInput by lazy { Day01("year2026/day01/input") }

    @Test
    fun part1Example() {
        Assertions.assertEquals(186276L, dayWithExamples.part1())
    }

    @Test
    fun part2Example() {
        Assertions.assertEquals(193050L, dayWithExamples.part2())
    }

    @Test
    fun part1() {
        Assertions.assertEquals(41573070L, dayWithInput.part1())
    }

    @Test
    fun part2() {
        Assertions.assertEquals(171338496L, dayWithInput.part2())
    }
}
