package year2026.day08

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Test

class Day08Test {

    val dayWithExample1 by lazy { Day08("year2026/day08/example1") }

    val dayWithInput by lazy { Day08("year2026/day08/input") }

    @Test
    fun part1Example1() {
        Assertions.assertEquals("dceacbed", dayWithExample1.part1())
    }

    @Test
    @Disabled("Fill in the answer, then remove @Disabled")
    fun part2Example1() {
        Assertions.assertEquals(0, dayWithExample1.part2())
    }

    @Test
    fun part1() {
        Assertions.assertEquals("pdtcsgcmgdtcmwpd", dayWithInput.part1())
    }

    @Test
    @Disabled("Fill in the answer, then remove @Disabled")
    fun part2() {
        Assertions.assertEquals(0, dayWithInput.part2())
    }
}
