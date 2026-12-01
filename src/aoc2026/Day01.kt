package aoc2026

import IntListDay
import TestCase

class Day01 : IntListDay<Int, Int>(2026, 1) {

    private fun solve(input: List<Int>, sort: (Iterable<Map.Entry<Int, Int>>) -> List<Map.Entry<Int, Int>>) : Int {
        return sort(input.groupingBy { it }.eachCount().entries)
            .take(3).map {it.key }.reduce(Int::times)
    }

    override fun part1(input: List<Int>, testArg: Any?) =
        solve(input) { c -> c.sortedByDescending { it.value } }

    override fun part2(input: List<Int>, testArg: Any?) =
        solve(input) { c -> c.sortedBy { it.value } }

    override fun testCases1() = listOf(TestCase(getTestInput(), 186276))

    override fun testCases2() = listOf(TestCase(getTestInput(), 193050))

}

fun main() {
    Day01().main()
}
