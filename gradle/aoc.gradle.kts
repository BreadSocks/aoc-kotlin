// Advent of Code helpers.
//
//   ./gradlew newDay                      -> today's puzzle (US Eastern time, December only)
//   ./gradlew newDay -Pyear=2026 -Pday=1  -> a specific puzzle
//   ./gradlew newDay -Pexamples=1,3       -> use these code blocks (by page position) as examples
//
// Creates src/main/kotlin/yearYYYY/dayNN/{DayNN.kt, example1.txt, example2.txt, ..., input.txt}
// and src/test/kotlin/yearYYYY/dayNN/DayNNTest.kt. Existing non-empty files are never overwritten,
// so rerunning it later fills in anything that couldn't be downloaded the first time.
//
// input.txt is downloaded with the session cookie from the gitignored `.aoc-session` file
// in the project root (the value of the `session` cookie on adventofcode.com).
// exampleN.txt is a best guess: one file per example block on the puzzle page, in page order.
// A <pre><code> block counts as an example when the paragraph just before it says "for example"
// or ends in "example:". Other blocks (worked answers, step-by-step explanations) are skipped and
// listed in the output. If the rule gets it wrong, pick blocks by their position on the page:
//   ./gradlew newDay -Pexamples=1,3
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
    val examplesProp = providers.gradleProperty("examples")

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

        // One dayWithExampleN and one test per example file, in the style of the hand-written days.
        // Tests assert 0 until you fill in the answers. An example under the page's "Part Two" heading
        // gets a part2 test, every other one a part1 test.
        // If the test file already exists, only example files it doesn't mention yet are added, so a
        // rerun after solving Part 1 adds the Part 2 examples and leaves your edits alone.
        fun testFun(part: Int, k: Int, n: Int) = """
            |    @Test
            |    fun part${part}Example$k() {
            |        Assertions.assertEquals(0, dayWithExample$n.part$part())
            |    }
            |""".trimMargin()

        fun writeTest(parts: Map<Int, Int> = emptyMap()) {
            val count = generateSequence(1) { it + 1 }
                .takeWhile { mainDir.resolve("example$it.txt").exists() }
                .count()
            val numbers = (1..count.coerceAtLeast(1)).toList()
            fun partOf(n: Int) = parts[n] ?: 1
            fun valLine(n: Int) = "    val dayWithExample$n by lazy { $className(\"year$year/day$dd/example$n\") }"

            val testFile = testDir.resolve("${className}Test.kt")
            val shown = testFile.relativeTo(rootDir)
            if (testFile.exists() && testFile.length() > 0) {
                var text = testFile.readText()
                val missing = numbers.filter { !Regex("\\bdayWithExample$it\\b").containsMatchIn(text) }
                if (missing.isEmpty()) {
                    println("  exists   $shown")
                    return
                }
                // A new day gets a part2Example1 placeholder on example1. Once real Part 2 examples
                // arrive it goes, unless you've already given it an answer other than 0.
                if (missing.any { partOf(it) == 2 } && partOf(1) == 1) {
                    val placeholder = Regex(
                        "^ *@Test\\n *fun part2Example1\\(\\) \\{\\n *Assertions\\.assertEquals\\(0L?, dayWithExample1\\.part2\\(\\)\\)\\n *\\}\\n\\n?",
                        RegexOption.MULTILINE,
                    )
                    if (placeholder.containsMatchIn(text)) {
                        text = placeholder.replaceFirst(text, "")
                        println("  removed  the part2Example1 placeholder from $shown")
                    }
                }
                val nextK = (1..2).associateWith { p ->
                    (Regex("fun part${p}Example(\\d+)\\(").findAll(text)
                        .maxOfOrNull { it.groupValues[1].toInt() } ?: 0) + 1
                }.toMutableMap()
                val vals = missing.joinToString("") { valLine(it) + "\n" }
                val tests = missing.joinToString("\n") { n ->
                    val p = partOf(n)
                    val k = nextK.getValue(p)
                    nextK[p] = k + 1
                    testFun(p, k, n)
                }

                // New vals go after the last dayWithExampleN, or at the top of the class.
                val lastVal = Regex("^ *val dayWithExample\\d+ by lazy.*\\n", RegexOption.MULTILINE)
                    .findAll(text).lastOrNull()
                text = if (lastVal != null) {
                    text.substring(0, lastVal.range.last + 1) + vals + text.substring(lastVal.range.last + 1)
                } else {
                    text.replaceFirst("class ${className}Test {\n", "class ${className}Test {\n\n$vals")
                }

                // New tests go just before the real-input part1() test, or at the end of the class.
                val realTest = Regex("(^ *@Test\\n(?: *@Disabled.*\\n)?)? *fun part1\\(\\)", RegexOption.MULTILINE)
                    .find(text)
                if (realTest != null) {
                    val at = realTest.range.first
                    text = text.substring(0, at) + tests + "\n" + text.substring(at)
                } else {
                    val at = text.lastIndexOf('}')
                    text = text.substring(0, at).trimEnd() + "\n\n" + tests + text.substring(at)
                }
                testFile.writeText(text)
                println("  updated  $shown with tests for ${missing.joinToString { "example$it" }}")
                return
            }

            val counters = mutableMapOf(1 to 0, 2 to 0)
            var tests = numbers.joinToString("\n") { n ->
                val p = partOf(n)
                counters[p] = counters.getValue(p) + 1
                testFun(p, counters.getValue(p), n)
            }
            // No Part 2 examples yet: a placeholder on example1 to replace later.
            if (counters.getValue(2) == 0) tests += "\n" + testFun(2, 1, 1)

            testFile.writeText(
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
                |""".trimMargin()
                    .replace("VALS", numbers.joinToString("\n") { valLine(it) })
                    .replace("TESTS", tests)
            )
            println("  created  $shown")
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
        // Part 2's text (and its examples) only shows once Part 1 is solved.
        val part2Start = html?.indexOf("--- Part Two ---") ?: -1
        fun plainText(htmlText: String) = htmlText
            .replace(Regex("<[^>]+>"), "")
            .replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "\"")
            .replace("&#39;", "'").replace("&amp;", "&")
        val examplesRule = Regex("for example|example:\\s*$", RegexOption.IGNORE_CASE)
        val chosen = examplesProp.orNull?.split(',')?.map { it.trim().toInt() }?.toSet()
        val examples = html?.let { page ->
            Regex("<pre><code>(.*?)</code></pre>", RegexOption.DOT_MATCHES_ALL).findAll(page)
                .mapIndexedNotNull { i, match ->
                    val position = i + 1
                    val before = page.substring(0, match.range.first)
                    val leadIn = before.lastIndexOf("<p>").takeIf { it >= 0 }
                        ?.let { plainText(before.substring(it)).replace(Regex("\\s+"), " ").trim() }
                        .orEmpty()
                    val isExample = chosen?.contains(position) ?: examplesRule.containsMatchIn(leadIn)
                    if (!isExample) {
                        println("  skipped  code block $position, after \"${leadIn.takeLast(80)}\"")
                        return@mapIndexedNotNull null
                    }
                    val text = plainText(match.groupValues[1]).trimEnd('\n')
                    val part = if (part2Start >= 0 && match.range.first > part2Start) 2 else 1
                    text to part
                }
                .toList()
        }.orEmpty()
        if (examples.isEmpty()) {
            println("  Couldn't find an example on the puzzle page, so example1.txt is empty.")
            writeIfMissing(mainDir.resolve("example1.txt")) { "" }
        } else {
            val inPart2 = examples.count { it.second == 2 }
            println("  Found ${examples.size} example block(s) on the puzzle page ($inPart2 under Part Two).")
            examples.forEachIndexed { i, (block, _) ->
                writeIfMissing(mainDir.resolve("example${i + 1}.txt")) { block }
            }
        }

        writeIfMissing(mainDir.resolve("input.txt")) {
            if (session.isNullOrEmpty()) {
                println("  No session cookie in ${sessionFile.name}, so input.txt was not downloaded.")
                null
            } else fetch("/input")
        }

        writeTest(examples.mapIndexed { i, (_, part) -> i + 1 to part }.toMap())
    }
}
