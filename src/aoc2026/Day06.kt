package aoc2026

import AdventDay
import Point
import TestCase

class Day06 : AdventDay<Map<Int, Set<Int>>, Int, String>(2026, 6) {
    private data class Task2quest(val needle: Int, val point1: Point, val point2: Point, val point3: Point)

    override fun parseInput(stringInput: List<String>) = stringInput.associate { s ->
        val (key, vals) = s.split("-")
        key.toInt() to vals.split(",").map { it.toInt() }
    }.let { inputMap ->
        val fullMap = mutableMapOf<Int, MutableSet<Int>>()
        inputMap.forEach { (from, ints) ->
            fullMap.compute(from) { _, v ->
                val target = v ?: mutableSetOf()
                target.addAll(ints)
                target
            }
            ints.forEach { i ->
                fullMap.compute(i) { _, v ->
                    val target = v ?: mutableSetOf()
                    target.add(from)
                    target
                }
            }
        }
        fullMap
    }

    fun squareLayers(connections: Map<Int, Set<Int>>): List<Set<Int>> {
        val result = ArrayDeque<Set<Int>>()
        val remainingConnections = connections.map { (k, v) ->
            k to v.toMutableSet()
        }.associate { it }.toMutableMap()

        val layer = mutableSetOf<Int>()
        val affectedRemaining = mutableSetOf<Int>()
        while (remainingConnections.size > 1) {
            // pass 1, detect edges
            remainingConnections.forEach { (i, ints) ->
                if (ints.size < 4) {
                    layer.add(i)
                    affectedRemaining.addAll(ints)
                }
            }
            affectedRemaining.removeAll(layer)
            // pass 2, remove edges
            layer.forEach { remainingConnections.remove(it) }
            affectedRemaining.forEach { remainingConnections[it]!!.removeAll(layer) }
            result.addFirst(layer.toSet())
            layer.clear()
        }
        result.addFirst(remainingConnections.keys)
        return result.toList()
    }

    override fun part1(input: Map<Int, Set<Int>>, testArg: Any?) = squareLayers(input)
        .first().first()

    override fun part2(input: Map<Int, Set<Int>>, testArg: Any?): String {
        val layers = squareLayers(input)
        // align grid to "some" coordinates
        val center = layers.first().first()
        val relCoordinates = mutableMapOf<Int, Point>()
        val existingPoints = mutableSetOf<Point>()
        relCoordinates[center] = Point(0, 0)
        existingPoints.add(relCoordinates[center]!!)
        val firstRing = ArrayDeque<Int>()
        val candidates = layers[1].toMutableSet()
        // don't start with a corner
        val x0 = candidates.first { input[it]!!.contains(center) }
        firstRing.add(x0)
        candidates.remove(x0)
        while (candidates.isNotEmpty()) {
            val next = candidates.first { input[it]!!.contains(firstRing.last()) }
            candidates.remove(next)
            firstRing.add(next)
        }
        listOf(1 to 0, 1 to 1, 0 to 1, -1 to 1, -1 to 0, -1 to -1, 0 to -1, 1 to -1).forEachIndexed { index, (x, y) ->
            val p = Point(x, y)
            relCoordinates[firstRing[index]] = p
            existingPoints.add(p)
        }
        // calculate rest of the grid
        fun updateCoordinates(layerIndex: Int) {
            val connectionsToPrev = layers[layerIndex].map { next ->
                next to input[next]!!.filter { layers[layerIndex - 1].contains(it) }
            }.groupBy { it.second.size }
            // process those with 1 neighbor
            val coordCandidateMap = connectionsToPrev[1]!!.map { (next, neighbor) ->
                val coordCandidates = relCoordinates[neighbor.first()]!!
                    .neighbors(includeDiagonal = false)
                    .filter { !existingPoints.contains(it) }
                next to coordCandidates
            }.groupBy { it.second.size }
            // add those that were unique
            coordCandidateMap[1]!!.forEach { (next, p) ->
                relCoordinates[next] = p.first()
                existingPoints.add(p.first())
            }
            fun processCorner(corner: Int) {
                val siblings = input[corner]!!.filter { relCoordinates.containsKey(it) }
                val fourthCorner = siblings
                    .map { node -> input[node]!!.filter { relCoordinates.containsKey(it) }.toSet() }
                    .reduce { acc, ints -> acc.intersect(ints) }
                    .first()
                val points = siblings.plus(fourthCorner).map { relCoordinates[it]!! }
                val p = Point(
                    points.map { it.x }.groupingBy { it }.eachCount().entries.first { it.value == 1 }.key,
                    points.map { it.y }.groupingBy { it }.eachCount().entries.first { it.value == 1 }.key
                )
                relCoordinates[corner] = p
                existingPoints.add(p)
            }
            // some had 2 options but now after previous step should be place-able
            coordCandidateMap[2]!!.forEach { (k, _) -> processCorner(k) }
            // process corners
            connectionsToPrev[0]!!.forEach { (k, _) -> processCorner(k) }
        }
        (2..layers.lastIndex).forEach { updateCoordinates(it) }

        val (needle, ref1, ref2, ref3) = testArg as? Task2quest ?: Task2quest(
            2026,
            Point(47, 30),
            Point(29, 59),
            Point(56, 35)
        )

        val refPoints = listOf(1,2,3,needle).associateWith { relCoordinates[it]!! }
        val result = sequenceOf<(Point) -> Point>(
            { p -> Point(p.x, p.y) },
            { p -> Point(-p.x, p.y) },
            { p -> Point(p.x, -p.y) },
            { p -> Point(-p.x, -p.y) },
            { p -> Point(p.y, p.x) },
            { p -> Point(-p.y, p.x) },
            { p -> Point(p.y, -p.x) },
            { p -> Point(-p.y, -p.x) },
        )
            .map { f -> refPoints.mapValues { f(it.value) } }
            .map { positions ->
                val dx = ref1.x - positions[1]!!.x
                val dy = ref1.y - positions[1]!!.y
                positions.mapValues { Point(it.value.x + dx, it.value.y + dy) }
            }
            .first { it[1] == ref1 && it[2] == ref2 && it[3] == ref3 }

        return result[needle]!!.let { "${it.x},${it.y}" }
    }

    override fun testCases1() = listOf(TestCase(getTestInput(), 6))
    override fun testCases2() = listOf(
        TestCase(getTestInput(), "12,22", Task2quest(7, Point(11, 20), Point(10, 22), Point(12, 20)))
    )

}

fun main() {
    Day06().main()
}
