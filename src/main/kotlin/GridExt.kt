import kotlin.math.abs

/**
 * Helpers for 2D grids and coordinates.
 * Coordinates are screen-style: x is the column (on a row), y is the line number, and y grows downwards.
 */

//region Point
/**
 * A position on a grid. Use instead of Pair<Int, Int>.x
 * Example: Point(1, 2) + Point(3, 4) -> Point(4, 6)
 */
data class Point(val x: Int, val y: Int) {
    operator fun plus(other: Point) = Point(x + other.x, y + other.y)
    operator fun minus(other: Point) = Point(x - other.x, y - other.y)
    operator fun times(n: Int) = Point(x * n, y * n)

    /**
     * Manhattan distance to another point (the origin by default).
     * Example: Point(3, -4).manhattan() -> 7
     */
    fun manhattan(other: Point = ORIGIN) = abs(x - other.x) + abs(y - other.y)

    /** The 4 points up, right, down and left of this one. */
    fun neighbours4(): List<Point> = Direction.entries.map { this + it.delta }

    /** The 8 points around this one, diagonals included. */
    fun neighbours8(): List<Point> =
        (-1..1).flatMap { dy -> (-1..1).map { dx -> Point(x + dx, y + dy) } }.filter { it != this }

    /**
     * Endless sequence of points moving by step, not including this one.
     * Example: Point.ORIGIN.walk(Point(3, 1)).take(2) -> Point(3, 1), Point(6, 2)
     */
    fun walk(step: Point): Sequence<Point> = generateSequence(this + step) { it + step }

    companion object {
        val ORIGIN = Point(0, 0)
    }
}
//endregion

//region Direction
/**
 * The 4 compass directions, in clockwise order. NORTH is up the screen (y - 1).
 * Example: Direction.from('^').turnRight() -> EAST
 */
enum class Direction(val delta: Point) {
    NORTH(Point(0, -1)),
    EAST(Point(1, 0)),
    SOUTH(Point(0, 1)),
    WEST(Point(-1, 0));

    fun turnRight() = entries[(ordinal + 1) % 4]
    fun turnLeft() = entries[(ordinal + 3) % 4]
    fun opposite() = entries[(ordinal + 2) % 4]

    companion object {
        /**
         * Reads an arrow (^>v<), compass letter (NESW) or UDLR letter.
         * When L and R mean "turn", handle them before calling this.
         */
        fun from(c: Char) = when (c) {
            '^', 'N', 'U' -> NORTH
            '>', 'E', 'R' -> EAST
            'v', 'S', 'D' -> SOUTH
            '<', 'W', 'L' -> WEST
            else -> error("Not a direction: $c")
        }
    }
}
//endregion

//region Grid
/**
 * A rectangular grid of characters, one line per row. Cells can be changed in place.
 * Example: readInput(filePath).toGrid()
 */
class Grid(lines: List<String>) {
    private val cells = lines.map { it.toCharArray() }

    val height = cells.size
    val width = cells.firstOrNull()?.size ?: 0

    /** The character at p, or null when p is off the grid. */
    operator fun get(p: Point): Char? = cells.getOrNull(p.y)?.getOrNull(p.x)

    operator fun set(p: Point, c: Char) {
        cells[p.y][p.x] = c
    }

    operator fun contains(p: Point) = p.y in 0 until height && p.x in 0 until width

    /** The character at p, wrapping around the edges in both directions. */
    fun getWrapped(p: Point): Char = cells[p.y.mod(height)][p.x.mod(width)]

    /** Every point on the grid, line by line. */
    val points: Sequence<Point>
        get() = sequence { for (y in 0 until height) for (x in 0 until width) yield(Point(x, y)) }

    fun findAll(c: Char) = points.filter { this[it] == c }
    fun find(c: Char) = findAll(c).first()
    fun count(c: Char) = points.count { this[it] == c }

    /** The neighbours of p that are on the grid. */
    fun neighbours4(p: Point) = p.neighbours4().filter { it in this }
    fun neighbours8(p: Point) = p.neighbours8().filter { it in this }

    fun copy() = Grid(cells.map { String(it) })

    override fun toString() = cells.joinToString("\n") { String(it) }
}

fun List<String>.toGrid() = Grid(this)
//endregion
