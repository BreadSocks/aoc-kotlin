import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test

class MathExtTest {

    @Test
    fun multiplyInts() {
        Assertions.assertEquals(24L, listOf(2, 3, 4).multiply())
    }

    @Test
    fun multiplyIntsDoesNotOverflow() {
        Assertions.assertEquals(10_000_000_000L, listOf(100_000, 100_000).multiply())
    }

    @Test
    fun multiplyLongs() {
        Assertions.assertEquals(30L, listOf(2L, 3L, 5L).multiply())
    }

    @Test
    fun multiplyEmptyIsOne() {
        Assertions.assertEquals(1L, emptyList<Int>().multiply())
    }

    @Test
    fun multiplyOfInt() {
        Assertions.assertEquals(6L, listOf("ab", "cde").multiplyOf { it.length })
    }

    @Test
    fun multiplyOfLong() {
        Assertions.assertEquals(6L, listOf("ab", "cde").multiplyOf { it.length.toLong() })
    }

    @Test
    fun multiplyOfIntDoesNotOverflow() {
        Assertions.assertEquals(10_000_000_000L, listOf(100_000, 100_000).multiplyOf { it })
    }

    @Test
    fun multiplyOfEmptyIsOne() {
        Assertions.assertEquals(1L, emptyList<String>().multiplyOf { it.length })
    }
}
