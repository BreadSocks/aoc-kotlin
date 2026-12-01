/**
 * Extensions for math calculations.
 */

//region Multiply
/**
 * The multiplicative twin of sum(). Always returns Long so big products
 * don't silently overflow Int. An empty collection gives 1.
 * Example: listOf(2, 3, 4).multiply() -> 24L
 */
@JvmName("multiplyInts")
fun Iterable<Int>.multiply(): Long = fold(1L) { acc, n -> acc * n }

@JvmName("multiplyLongs")
fun Iterable<Long>.multiply(): Long = fold(1L) { acc, n -> acc * n }

/**
 * The multiplicative twin of sumOf(). The selector can return Int or Long;
 * the result is always Long so it can't overflow Int.
 * Example: listOf("ab", "cde").multiplyOf { it.length } -> 6L
 */
@OptIn(kotlin.experimental.ExperimentalTypeInference::class)
@OverloadResolutionByLambdaReturnType
@JvmName("multiplyOfInt")
inline fun <T> Iterable<T>.multiplyOf(selector: (T) -> Int): Long = fold(1L) { acc, item -> acc * selector(item) }

@OptIn(kotlin.experimental.ExperimentalTypeInference::class)
@OverloadResolutionByLambdaReturnType
@JvmName("multiplyOfLong")
inline fun <T> Iterable<T>.multiplyOf(selector: (T) -> Long): Long = fold(1L) { acc, item -> acc * selector(item) }
//endregion