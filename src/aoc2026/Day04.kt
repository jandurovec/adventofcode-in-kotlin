package aoc2026

import TestCase
import UnparsedDay

class Day04 : UnparsedDay<Int, Int>(2026, 4) {

    private fun findShortestPattern(barcode: String): Int {
        val charPositions = barcode.mapIndexed { i, c -> i to c }.filter { it.second != '?' }.groupBy { it.second }
        return if (charPositions.isEmpty()) {
            1
        } else {
            (1..barcode.length).first { patternLength ->
                // check if indices are unique
                val indices = charPositions
                    .map { (ch, pairs) -> ch to pairs.map { it.first % patternLength }.toSet() }
                    .toMap()
                val merged = indices.values.fold(mutableSetOf<Int>()) { acc, ints ->
                    acc.addAll(ints)
                    acc
                }
                merged.size == indices.values.sumOf { it.size }
            }
        }
    }

    override fun part1(input: List<String>, testArg: Any?) = input.sumOf(::findShortestPattern)
    override fun part2(input: List<String>, testArg: Any?) =
        findShortestPattern(input.joinToString(separator = ""))


    override fun testCases1() = listOf(TestCase(getInput("test1"), 16))

    override fun testCases2() = listOf(TestCase(getInput("test2"), 16))

}

fun main() {
    Day04().main()
}
