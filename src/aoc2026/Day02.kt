package aoc2026

import SingleStringDay
import TestCase

class Day02 : SingleStringDay<Int, Int>(2026, 2) {

    override fun part1(input: String, testArg: Any?): Int {
        var waypoints = sequence {
            while (true) {
                yieldAll("roygbv".asSequence())
            }
        }
        return input.sumOf { c ->
            val traveled = waypoints.drop(1).takeWhile { c != it }
            val dist = traveled.count() + 1
            waypoints = waypoints.drop(dist)
            dist
        }
    }

    override fun part2(input: String, testArg: Any?): Int {
        val counts = input.groupingBy { it }.eachCount().toMutableMap()
        var cur = 'r'
        var result = 0
        while (counts.isNotEmpty()) {
            var candidates = "vbgyorvbgyo".dropWhile { it != cur }
            var best = 6
            while (!counts.keys.contains(candidates[0])) {
                candidates = candidates.drop(1)
                best--
            }
            cur = candidates[0]
            result += best
            counts.compute(cur) { _, v -> if (v!! > 1) v - 1 else null }
        }
        return result
    }

    override fun testCases1() = listOf(
        TestCase("obbvb", 16),
        TestCase("roygbv", 11),
        TestCase("vbgyor", 30),
        TestCase("vvvvvv", 35)
    )

    override fun testCases2() = listOf(
        TestCase("rybryb", 32),
        TestCase("vrvbvg", 33),
        TestCase("groovyyoyo", 55),
        TestCase("roygbvroygbvroygbv", 103)
    )
}

fun main() {
    Day02().main()
}
