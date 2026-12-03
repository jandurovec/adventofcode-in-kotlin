package aoc2026

import AdventDay
import TestCase

class Day03 : AdventDay<Set<Pair<Int, Int>>, Int, Int>(2026, 3) {

    override fun parseInput(stringInput: List<String>) = mutableSetOf<Pair<Int, Int>>().apply {
        stringInput.forEachIndexed { y, row ->
            row.forEachIndexed { x, c ->
                if (c == '#') {
                    this.add(x to y)
                }
            }
        }
    }

    override fun part1(input: Set<Pair<Int, Int>>, testArg: Any?): Int {
        val max = minOf(input.maxOf { it.first }, input.maxOf { it.second })
        return input.sumOf { (x, y) ->
            (1..max - x).count { s ->
                input.contains(x + s to y + s) && input.contains(x to y + s) && input.contains(x + s to y)
            }
        }
    }

    override fun part2(input: Set<Pair<Int, Int>>, testArg: Any?): Int {
        val maxX = input.maxOf { it.first }
        val maxY = input.maxOf { it.second }
        return input.sumOf { (x, y) ->
            (1..maxX - x).sumOf { dx ->
                (0..maxY - y).count { dy ->
                    input.contains(x + dx to y + dy)
                            && input.contains(x + dx - dy to y + dy + dx)
                            && input.contains(x - dy to y + dx)
                }
            }
        }
    }

    override fun testCases1() = listOf(
        TestCase(getInput("test1_1"), 1),
        TestCase(getInput("test1_2"), 1),
        TestCase(getInput("test1_3"), 2),
        TestCase(getInput("test1_4"), 2),
        TestCase(getInput("test1_5"), 5),
        TestCase(getInput("test1_6"), 30),
    )

    override fun testCases2() = listOf(
        TestCase(getInput("test2_1"), 5),
        TestCase(getInput("test2_2"), 196),
    )

}

fun main() {
    Day03().main()
}
