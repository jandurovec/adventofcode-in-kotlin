package aoc2026

import AdventDay
import TestCase

class Day08 : AdventDay<Day08.Input, String, String>(2026, 8) {
    data class Input(val seed: String, val start: Long, val length: Int)

    override fun parseInput(stringInput: List<String>): Input {
        val (seed, start, length) = stringInput.map { it.substringAfter(": ") }
        return Input(seed, start.toLong(), length.toInt())
    }

    private fun solve(seed: String, start: Long, length: Int): String {
        fun segmentNumber(idx: Long): Long {
            var left = idx - seed.lastIndex
            var segmentIndex = 1L
            while (left > 0) {
                left -= segmentIndex++
            }
            return segmentIndex - 2
        }

        fun segmentStart(segmentNumber: Long) = (segmentNumber * (segmentNumber + 1)) / 2 + seed.length

        tailrec fun charAt(idx: Long): Char {
            if (idx < seed.length.toLong()) {
                return seed[idx.toInt()]
            }
            val segmentNumber = segmentNumber(idx)
            val segmentStart = segmentStart(segmentNumber)
            val offset = idx - segmentStart
            return charAt(2 * segmentNumber - offset)
        }

        return (start - 1 until start + length - 1).map { charAt(it) }.joinToString("")
    }

    override fun part1(input: Input, testArg: Any?) = solve(input.seed, input.start, input.length)

    override fun part2(input: Input, testArg: Any?) =
        solve(input.seed, input.start + 100000000000000, input.length)

    override fun testCases1() = listOf(TestCase(getTestInput(), "dceacbed"))
    override fun testCases2() = listOf(TestCase(getTestInput(), "edebcaac"))

}

fun main() {
    Day08().main()
}
