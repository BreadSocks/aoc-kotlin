/**
 * Extensions for lists and other iterables.
 */

//region Cartesian product
/**
 * CARTESIAN PRODUCT of this list with itself.
 * Equivalent to: itertools.product(list, repeat=size)
 * Every ordered group of [size] items (repeats allowed)
 * Example: listOf(1, 2).product() -> [[1,1], [1,2], [2,1], [2,2]]
 * Example: listOf(1, 2).product(3) -> [[1,1,1], [1,1,2], [1,2,1], ... [2,2,2]]
 */
fun <T> Iterable<T>.product(size: Int = 2): Sequence<List<T>> {
    require(size >= 0) { "size must be >= 0, was $size" }
    val items = toList()
    return cartesian(List(size) { items })
}

/**
 * CARTESIAN PRODUCT of this list with other lists.
 * Equivalent to: itertools.product(a, b, ...)
 * Example: listOf(1, 2).product(listOf(3, 4)) -> [[1,3], [1,4], [2,3], [2,4]]
 */
fun <T> Iterable<T>.product(other: Iterable<T>, vararg more: Iterable<T>): Sequence<List<T>> =
    cartesian(listOf(toList(), other.toList()) + more.map { it.toList() })

private fun <T> cartesian(lists: List<List<T>>): Sequence<List<T>> {
    // Start with a single empty group, then for every group so far append every item of the next list
    var acc = sequenceOf(emptyList<T>())
    for (list in lists) {
        val prevAcc = acc
        acc = prevAcc.flatMap { prev -> list.asSequence().map { item -> prev + item } }
    }
    return acc
}
//endregion
