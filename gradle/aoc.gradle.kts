// Advent of Code helpers.
//
//   ./gradlew newDay                      -> today's puzzle (US Eastern time, December only)
//   ./gradlew newDay -Pyear=2026 -Pday=1  -> a specific puzzle
//
// Creates src/main/kotlin/yearYYYY/dayNN/{DayNN.kt, example1.txt, example2.txt, ..., input.txt}
// and src/test/kotlin/yearYYYY/dayNN/DayNNTest.kt. Existing non-empty files are never overwritten,
// so rerunning it later fills in anything that couldn't be downloaded the first time.
//
// input.txt is downloaded with the session cookie from the gitignored `.aoc-session` file
// in the project root (the value of the `session` cookie on adventofcode.com).
// exampleN.txt is a best guess: one file per <pre><code> block on the puzzle page, in page order.
// Part 2's examples only appear once Part 1 is solved, so rerun newDay then: existing files are kept
// and the new blocks are added as the next numbers.

import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration
import java.time.ZoneId
import java.time.ZonedDateTime

val aocZone: ZoneId = ZoneId.of("America/New_York")
val aocUserAgent = "github.com/BreadSocks/aoc-kotlin (newDay Gradle task)"

tasks.register("newDay") {
    group = "aoc"
    description = "Scaffolds an Advent of Code day and downloads its input. Use -Pyear=YYYY -Pday=N."

    val rootDir = layout.projectDirectory.asFile
    val yearProp = providers.gradleProperty("year")
    val dayProp = providers.gradleProperty("day")

    doLast {
        val now = ZonedDateTime.now(aocZone)
        val year = yearProp.orNull?.toInt() ?: now.year
        val day = dayProp.orNull?.toInt()
            ?: if (now.monthValue == 12) now.dayOfMonth
            else throw GradleException("It isn't December in US Eastern time, so pass the day: ./gradlew newDay -Pyear=$year -Pday=1")
        require(year >= 2015) { "year must be 2015 or later, got $year" }
        require(day in 1..25) { "day must be 1 to 25, got $day" }

        val dd = day.toString().padStart(2, '0')
        val pkg = "year$year.day$dd"
        val className = "Day$dd"
        val mainDir = rootDir.resolve("src/main/kotlin/year$year/day$dd").apply { mkdirs() }
        val testDir = rootDir.resolve("src/test/kotlin/year$year/day$dd").apply { mkdirs() }

        // An empty file counts as missing, so a rerun can fill in a failed download.
        fun writeIfMissing(file: File, content: () -> String?) {
            val shown = file.relativeTo(rootDir)
            if (file.exists() && file.length() > 0) {
                println("  exists   $shown")
                return
            }
            val text = content() ?: return
            file.writeText(text)
            println("  created  $shown")
        }

        writeIfMissing(mainDir.resolve("$className.kt")) {
            """
            |package $pkg
            |
            |import readInput
            |
            |class $className(filePath: String) {
            |
            |    private val input = readInput(filePath)
            |
            |    fun part1(): Long {
            |        return 0
            |    }
            |
            |    fun part2(): Long {
            |        return 0
            |    }
            |}
            |""".trimMargin()
        }

        // One test per example file, in the style of the hand-written days: every example gets a
        // part1ExampleN test (assert 0 for now), plus one part2 example test on example1 to rename.
        // Delete or move tests to part2 once you know which examples belong to which part.
        fun writeTest() {
            val count = generateSequence(1) { it + 1 }
                .takeWhile { mainDir.resolve("example$it.txt").exists() }
                .count()
                .coerceAtLeast(1)
            val vals = (1..count).joinToString("\n") {
                "    val dayWithExample$it by lazy { $className(\"year$year/day$dd/example$it\") }"
            }
            val tests = (1..count).joinToString("\n") {
                """
                |    @Test
                |    fun part1Example$it() {
                |        Assertions.assertEquals(0, dayWithExample$it.part1())
                |    }
                |""".trimMargin()
            }
            writeIfMissing(testDir.resolve("${className}Test.kt")) {
                """
                |package $pkg
                |
                |import org.junit.jupiter.api.Assertions
                |import org.junit.jupiter.api.Disabled
                |import org.junit.jupiter.api.Test
                |
                |class ${className}Test {
                |
                |VALS
                |
                |    val dayWithInput by lazy { $className("year$year/day$dd/input") }
                |
                |TESTS
                |    @Test
                |    fun part2Example1() {
                |        Assertions.assertEquals(0, dayWithExample1.part2())
                |    }
                |
                |    @Test
                |    @Disabled("Fill in the answer, then remove @Disabled")
                |    fun part1() {
                |        Assertions.assertEquals(0, dayWithInput.part1())
                |    }
                |
                |    @Test
                |    @Disabled("Fill in the answer, then remove @Disabled")
                |    fun part2() {
                |        Assertions.assertEquals(0, dayWithInput.part2())
                |    }
                |}
                |""".trimMargin().replace("VALS", vals).replace("TESTS", tests)
            }
        }

        val unlocksAt = ZonedDateTime.of(year, 12, day, 0, 0, 0, 0, aocZone)
        if (now.isBefore(unlocksAt)) {
            println("  Puzzle unlocks at $unlocksAt, so nothing was downloaded. Run newDay again after that.")
            mainDir.resolve("example1.txt").let { if (!it.exists()) it.writeText("") }
            writeTest()
            return@doLast
        }

        val sessionFile = rootDir.resolve(".aoc-session")
        val session = sessionFile.takeIf { it.exists() }?.readText()?.trim()?.removePrefix("session=")
        val client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build()

        fun fetch(path: String): String? {
            val request = HttpRequest.newBuilder(URI("https://adventofcode.com/$year/day/$day$path"))
                .header("User-Agent", aocUserAgent)
                .apply { if (!session.isNullOrEmpty()) header("Cookie", "session=$session") }
                .timeout(Duration.ofSeconds(20))
                .GET()
                .build()
            return try {
                val response = client.send(request, HttpResponse.BodyHandlers.ofString())
                if (response.statusCode() == 200) response.body()
                else {
                    println("  adventofcode.com answered ${response.statusCode()} for $path: ${response.body().take(200).trim()}")
                    null
                }
            } catch (e: Exception) {
                println("  Couldn't reach adventofcode.com: ${e.message}")
                null
            }
        }

        val html = fetch("")
        val examples = html?.let { page ->
            Regex("<pre><code>(.*?)</code></pre>", RegexOption.DOT_MATCHES_ALL).findAll(page)
                .map { match ->
                    match.groupValues[1]
                        .replace(Regex("<[^>]+>"), "")
                        .replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "\"")
                        .replace("&#39;", "'").replace("&amp;", "&")
                        .trimEnd('\n')
                }
                .toList()
        }.orEmpty()
        if (examples.isEmpty()) {
            println("  Couldn't find an example on the puzzle page, so example1.txt is empty.")
            writeIfMissing(mainDir.resolve("example1.txt")) { "" }
        } else {
            println("  Found ${examples.size} example block(s) on the puzzle page.")
            examples.forEachIndexed { i, block ->
                writeIfMissing(mainDir.resolve("example${i + 1}.txt")) { block }
            }
        }

        writeIfMissing(mainDir.resolve("input.txt")) {
            if (session.isNullOrEmpty()) {
                println("  No session cookie in ${sessionFile.name}, so input.txt was not downloaded.")
                null
            } else fetch("/input")
        }

        writeTest()
    }
}
