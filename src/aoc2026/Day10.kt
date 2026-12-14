package aoc2026

import AdventDay
import Grid
import Point
import TestCase
import split
import java.util.PriorityQueue

class Day10 : AdventDay<List<Grid<Char>>, Long, Long>(2026, 10) {
    companion object {
        const val ROBOT = '@'
        const val SHELTER = 'S'
        const val CRYSTAL = '#'

        enum class StateType { START, END }
    }

    override fun parseInput(stringInput: List<String>) = stringInput.split().map { region ->
        region.flatMapIndexed { y, line ->
            line.mapIndexed { x, c ->
                Point(x, y) to c
            }
        }.associate { it }.toMutableMap()
    }

    fun saveRobot(area: Grid<Char>, robot: Point): Int {
        if (area[robot] == SHELTER) {
            return 0
        }
        val toExplore = ArrayDeque<Pair<Point, Int>>()
        toExplore.add(robot to 0)
        val visited = mutableSetOf(robot)
        while (toExplore.isNotEmpty()) {
            val (cur, path) = toExplore.removeFirst()
            cur.neighbors(includeDiagonal = false)
                .filter { !visited.contains(it) }
                .map { it to area[it] }
                .filter { it.second != CRYSTAL }
                .forEach { (next, tile) ->
                    val newPath = path + 1
                    if (tile == SHELTER) {
                        return newPath
                    }
                    visited.add(next)
                    toExplore.add(next to newPath)
                }
        }
        error("No shelter reachable from $robot")
    }

    fun saveRobots(area: Grid<Char>): Int {
        val robots = area.filter { it.value == ROBOT }.map { it.key }
        return robots.sumOf { saveRobot(area, it) }
    }

    fun saveRobotsWithBroadcas(area: Grid<Char>): Int {
        val robots = area.filter { it.value == ROBOT }.map { it.key }.toSet()
        val shelters = area.filter { it.value == SHELTER }.map { it.key }.toSet()

        fun buildDistanceMap(targets: Set<Point>) = buildMap {
            val toExplore = ArrayDeque<Pair<Point, Int>>()
            targets.forEach {
                this[it] = 0
                toExplore.add(it to 0)
            }
            val visited = targets.toMutableSet()
            while (toExplore.isNotEmpty()) {
                val (cur, dist) = toExplore.removeFirst()
                cur.neighbors(includeDiagonal = false)
                    .filter { !visited.contains(it) }
                    .filter { area[it] != CRYSTAL }
                    .forEach { next ->
                        val newDist = dist + 1
                        this[next] = newDist
                        visited.add(next)
                        toExplore.add(next to newDist)
                    }
            }
        }

        val distanceToShelter = buildDistanceMap(shelters)
        val distanceToStartingPos = buildDistanceMap(robots)

        data class State(val robots: Set<Point>, val stepsSoFar: Int, val type: StateType) {
            val potential = this.stepsSoFar + when (type) {
                StateType.START -> this.robots.maxOf { distanceToShelter[it]!! }
                StateType.END -> this.robots.maxOf { distanceToStartingPos[it]!! }
            }
        }

        val toExplore =
            PriorityQueue<State> { a, b -> (a.potential - b.potential).let { if (it == 0) a.stepsSoFar - b.stepsSoFar else it } }

        toExplore.add(State(robots, 0, StateType.START))
        toExplore.add(State(shelters, 0, StateType.END))
        val stepsFromStart = mutableMapOf(robots to 0)
        val stepsToEnd = mutableMapOf(shelters to 0)
        var best = Int.MAX_VALUE
        while (toExplore.isNotEmpty()) {
            val state = toExplore.poll()
            if (state.potential < best) {
                val (cur, steps, type) = state
                val newSteps = steps + 1
                when (type) {
                    StateType.START -> {
                        cur.flatMap { r ->
                            r.neighbors(includeDiagonal = false).filter { area[it] != CRYSTAL }.map { it - r }
                        }.toSet().forEach { d ->
                            val newRobots =
                                cur.map { p -> (p + d).let { if (area[it] != CRYSTAL) it else p } }.toSet()
                            if (stepsToEnd.containsKey(newRobots)) {
                                best = newSteps + stepsToEnd[newRobots]!!
                            } else if (!stepsFromStart.containsKey(newRobots) || stepsFromStart[newRobots]!! > newSteps) {
                                stepsFromStart[newRobots] = newSteps
                                toExplore.add(State(newRobots, newSteps, type))
                            }
                        }
                    }

                    StateType.END -> {
                        val options = Point(0, 0).neighbors(includeDiagonal = false).flatMap { d ->
                            cur.map { r ->
                                // where the robot could have been before this move
                                val res = mutableListOf<Point>()
                                if (area[r + d]!! == CRYSTAL) {
                                    res.add(r)
                                }
                                if (area[r - d]!! != CRYSTAL) {
                                    res.add(r)
                                }
                                res
                            }.fold(setOf(emptySet<Point>())) { acc, next ->
                                acc.flatMap { prev ->
                                    next.map { prev + it }
                                }.toSet()
                            }
                        }.toSet()
                        options.forEach { newRobots ->
                            if (stepsFromStart.containsKey(newRobots)) {
                                best = newSteps + stepsFromStart[newRobots]!!
                            } else if (!stepsToEnd.containsKey(newRobots) || stepsToEnd[newRobots]!! > newSteps) {
                                stepsToEnd[newRobots] = newSteps
                                toExplore.add(State(newRobots, newSteps, type))
                            }
                        }
                    }

                }
            }
        }
        return best
    }

    override fun part1(input: List<Grid<Char>>, testArg: Any?) =
        input.map { saveRobots(it).toLong() }.reduce(Long::times)

    override fun part2(input: List<Grid<Char>>, testArg: Any?) =
        input.map { saveRobotsWithBroadcas(it).toLong() }.reduce(Long::times)

    override fun testCases1() = listOf(TestCase(getTestInput(), 48384L))

    override fun testCases2() = listOf(TestCase(getTestInput(), 21L * 16 * 34))

}

fun main() {
    Day10().main()
}
