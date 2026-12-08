package aoc2026

import Point
import TestCase
import UnparsedDay
import gcd
import java.util.*

class Day07 : UnparsedDay<String, String>(2026, 7) {

    companion object {
        val IS_AT = Regex("""^(.+) is at (-?[0-9]+),(-?[0-9]+)""")
        val FROM = Regex("""^(.+) is ([+-]?[0-9]+),([+-]?[0-9]+) from (.+)$""")
        val BETWEEN = Regex("""^(.+) is between (.+) and (.+)$""")
    }

    override fun part1(input: List<String>, testArg: Any?): String {
        data class Instruction(
            val location: String,
            val requires: Set<String>,
            val position: (Map<String, Point>) -> Point
        )

        fun parse1(input: List<String>): List<Instruction> = input.map { s ->
            when {
                IS_AT.matches(s) -> {
                    val (name, x, y) = IS_AT.matchEntire(s)!!.groupValues.drop(1)
                    Instruction(name, emptySet()) { _ -> Point(x.toInt(), y.toInt()) }
                }

                FROM.matches(s) -> {
                    val (name, dx, dy, source) = FROM.matchEntire(s)!!.groupValues.drop(1)
                    Instruction(name, setOf(source)) { pos ->
                        val src = pos[source]!!
                        Point(src.x + dx.toInt(), src.y + dy.toInt())
                    }
                }

                BETWEEN.matches(s) -> {
                    val (name, src1Name, src2Name) = BETWEEN.matchEntire(s)!!.groupValues.drop(1)
                    Instruction(name, setOf(src1Name, src2Name)) { pos ->
                        val src1 = pos[src1Name]!!
                        val src2 = pos[src2Name]!!
                        Point(
                            minOf(src1.x, src2.x) + (maxOf(src1.x, src2.x) - minOf(src1.x, src2.x)) / 2,
                            minOf(src1.y, src2.y) + (maxOf(src1.y, src2.y) - minOf(src1.y, src2.y)) / 2
                        )
                    }
                }

                else -> error("Unknown instruction $s")
            }
        }

        val known = mutableMapOf<String, Point>()
        val toExplore = ArrayDeque<Instruction>()
        toExplore.addAll(parse1(input))
        while (!known.containsKey("SHOVEL") && toExplore.isNotEmpty()) {
            val cur = toExplore.removeFirst()
            if (cur.requires.all { known.containsKey(it) }) {
                known[cur.location] = cur.position(known)
            } else {
                toExplore.add(cur)
            }
        }
        return known["SHOVEL"]!!.let { "${it.x},${it.y}" }
    }

    override fun part2(input: List<String>, testArg: Any?): String {
        data class Equation(val leftSide: Map<String, Long>, val x: Long, val y: Long) {
            fun hasVariable(v: String) = leftSide.containsKey(v)
            fun eliminate(variable: String, using: Equation): Equation {
                val curKeyVal = leftSide[variable]!!
                val otherKeyVal = using.leftSide[variable]!!
                val newLeft = leftSide.mapValues { (_, value) -> value * otherKeyVal }.toMutableMap()
                using.leftSide.forEach { (otherVar, otherVal) ->
                    newLeft.compute(otherVar) { _, v ->
                        val result = (v ?: 0) - otherVal * curKeyVal
                        if (result == 0L) null else result
                    }
                }
                val gcd = buildList {
                    addAll(leftSide.values)
                    add(x)
                    add(y)
                }.map { it }.reduce { acc, next -> gcd(acc, next) }
                return Equation(
                    newLeft.mapValues { (_, v) -> v / gcd },
                    (x * otherKeyVal - using.x * curKeyVal) / gcd,
                    (y * otherKeyVal - using.y * curKeyVal) / gcd
                )
            }
        }
        // convert to set of equations
        val initialEquations = mutableSetOf<Equation>()
        input.forEach { s ->
            if (IS_AT.matches(s)) {
                val (name, x, y) = IS_AT.matchEntire(s)!!.groupValues.drop(1)
                initialEquations.add(Equation(mutableMapOf(name to 1), x.toLong(), y.toLong()))
            } else if (FROM.matches(s)) {
                val (name, dx, dy, source) = FROM.matchEntire(s)!!.groupValues.drop(1)
                initialEquations.add(Equation(mutableMapOf(name to 1, source to -1), dx.toLong(), dy.toLong()))
            } else if (BETWEEN.matches(s)) {
                val (name, src1Name, src2Name) = BETWEEN.matchEntire(s)!!.groupValues.drop(1)
                initialEquations.add(Equation(mutableMapOf(name to 2, src1Name to -1, src2Name to -1), 0, 0))
            } else {
                error("Unknown instruction $s")
            }
        }
        val equations = initialEquations.toTypedArray()
        val variables = equations.flatMap { it.leftSide.keys }.toSortedSet().toTypedArray()

        // Gaussian elimination
        fun swapRows(i: Int, j: Int) {
            val row = equations[i]
            equations[i] = equations[j]
            equations[j] = row
        }

        var colIdx = 0
        loop@ for (rowIdx in equations.indices) {
            var col = variables[colIdx]!!
            while ((rowIdx..equations.lastIndex).none { equations[it].hasVariable(col) }) {
                colIdx++
                if (colIdx > variables.lastIndex) {
                    break@loop
                }
                col = variables[colIdx]!!
            }
            if (!equations[rowIdx].hasVariable(col)) {
                val toSwap = (rowIdx + 1..equations.lastIndex).first { equations[it].hasVariable(col) }
                swapRows(rowIdx, toSwap)
            }
            (rowIdx + 1..equations.lastIndex).forEach { j ->
                if (equations[j].hasVariable(col)) {
                    equations[j] = equations[j].eliminate(col, equations[rowIdx])
                }
            }
            colIdx++
        }

        // Find X
        val spot = "X"
        val revIdx = equations.indices.reversed()
        var finalEq = revIdx.first { equations[it].hasVariable(spot) }.let { equations[it] }
        while(finalEq.leftSide.size > 1) {
            val toElim = finalEq.leftSide.keys.first { it != spot }
            val helperRow = revIdx.first { equations[it].hasVariable(toElim) }.let { equations[it] }
            finalEq = finalEq.eliminate(toElim, helperRow)
        }

        return "${finalEq.x / finalEq.leftSide[spot]!!},${finalEq.y / finalEq.leftSide[spot]!!}"
    }

    override fun testCases1() = listOf(TestCase(getTestInput(), "10185,13797"))

}

fun main() {
    Day07().main()
}
