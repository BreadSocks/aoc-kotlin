package year2026.day05

import product
import readInputAsString
import kotlin.text.ifEmpty

class Day05(filePath: String) {

    private val input = readInputAsString(filePath).parseTypes()

    fun part1(): Long {
        val cartesianProduct = input.product(3)
        val results = mutableMapOf<String, List<Types>>()
        cartesianProduct.forEach { product ->
            var number = "0"
            product.forEach { instruction ->
                number = click(number, instruction)
            }
            if (results[number] == null) {
                results[number] = product
            }
        }
        return results.keys.sumOf { it.toInt() }.toLong()
    }

    fun part2(): Long {
        val seen = mutableSetOf(0L)
        val queue = ArrayDeque(listOf(0L))
        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            input.forEach { instruction ->
                val next = click(current.toString(), instruction).toLong()
                if (next <= 9999 && seen.add(next)) {
                    queue.add(next)
                }
            }
        }
        return seen.sum()
    }

    private fun click(number: String, instruction: Types) : String {
        var number = number
        when (instruction) {
            Types.Backspace -> if (number != "0") number = number.dropLast(1).ifEmpty { "0" }
            is Types.Div -> number = number.toInt().div(instruction.divisor).toString()
            is Types.Mul -> number = number.toInt().times(instruction.factor).toString()
            is Types.Num -> if (number != "0") number += instruction.value else number = instruction.value.toString()
            Types.Oct -> number = number.toInt().toString(8)
            is Types.Replace -> number = number.replace(instruction.from, instruction.to)
        }
        return number
    }

    private fun String.parseTypes(): List<Types> = Types.parseAll(this)

    sealed class Types {
        data class Num(val value: Int) : Types()                // [9]
        data class Mul(val factor: Int) : Types()               // [*9]
        data class Div(val divisor: Int) : Types()              // [/2]
        data class Replace(val from: String, val to: String) : Types() // [1->9]
        data object Oct : Types()                               // [oct]
        data object Backspace : Types()                         // [bksp]

        companion object {
            private val token = Regex("""\[([^]]+)]""")

            fun parse(s: String): Types = when {
                s == "oct" -> Oct
                s == "bksp" -> Backspace
                s.startsWith("*") -> Mul(s.drop(1).toInt())
                s.startsWith("/") -> Div(s.drop(1).toInt())
                "->" in s -> s.split("->").let { (a, b) -> Replace(a, b) }
                else -> Num(s.toInt())
            }

            fun parseAll(line: String): List<Types> =
                token.findAll(line).map { parse(it.groupValues[1]) }.toList()
        }
    }
}
