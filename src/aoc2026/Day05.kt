package aoc2026

import AdventDay
import TestCase
import UnparsedDay

class Day05 : AdventDay<List<(Int) -> Int>, Int, Int>(2026, 5) {

    override fun parseInput(stringInput: List<String>): List<(Int) -> Int> = stringInput
        .first()
        .split(" ")
        .map { s ->
        when {
            s == "[bksp]" -> { it -> it.div(10) }
            s == "[oct]" -> { it -> it.toString(8).toInt() }
            Regex("""^\[[0-9]->[0-9]]$""").matches(s) -> {
                val from = s[1]
                val to = s[4]
                { it.toString().replace(from, to).toInt() }
            }
            Regex("""^\[\*[0-9]]$""").matches(s) -> {
                val v = s[2].digitToInt();
                { it -> it * v }
            }
            Regex("""^\[/[0-9]]$""").matches(s) -> {
                val v = s[2].digitToInt();
                { it -> it / v }
            }
            Regex("""^\[[0-9]]$""").matches(s) -> {
                val v = s[1].digitToInt();
                { it -> it * 10 + v }
            }
            else -> error("Unknown button: $s")
        }
    }

    private fun solve(input: List<(Int) -> Int>, continueCondition : (Int,Int) -> Boolean) : Int {
        val reachable = mutableSetOf(0)
        val toExplore = ArrayDeque<Pair<Int, Int>>()
        toExplore.add(0 to 0)
        while (toExplore.isNotEmpty()) {
            val (curState, curPresses) = toExplore.removeFirst()
            input.forEach {
                val next = it(curState)
                if (continueCondition(next, curPresses) && reachable.add(next)) {
                    toExplore.add(next to curPresses + 1)
                }
            }
        }
        return reachable.sum()
    }

    override fun part1(input: List<(Int) -> Int>, testArg: Any?) = solve(input) {
        _, curPresses -> curPresses < 3
    }

    override fun part2(input: List<(Int) -> Int>, testArg: Any?) = solve(input) {
        curValue, _ -> curValue < 10000
    }

    override fun testCases1() = listOf(TestCase(getTestInput(), 4268))

    override fun testCases2() = listOf(TestCase(getTestInput(), 35332647))

}

fun main() {
    Day05().main()
}
