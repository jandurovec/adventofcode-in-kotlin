package aoc2026

import AdventDay
import Point
import TestCase

class Day09 : AdventDay<Day09.Input, Long, Long>(2026, 9) {
    companion object {
        const val FREE = '.'
        const val BLOCKED = '#'
        val BLOCKED_RIGHT = setOf('J', '|', '7')
        val BLOCKED_UP = setOf('7', '-', 'F')
        val BLOCKED_LEFT = setOf('L', '|', 'F')
        val BLOCKED_DOWN = setOf('J', '-', 'L')
        val CONNECTED_RIGHT = setOf('L', '-', 'F')
        val CONNECTED_UP = setOf('J', '|', 'L')
        val CONNECTED_LEFT = setOf('J', '-', '7')
        val CONNECTED_DOWN = setOf('7', '|', 'F')
        val ALL = setOf('|', '-', 'F', '7', 'L', 'J')
        val POSSIBILITIES = mapOf(
            BLOCKED to Point.RIGHT to BLOCKED_RIGHT,
            BLOCKED to Point.UP to BLOCKED_UP,
            BLOCKED to Point.LEFT to BLOCKED_LEFT,
            BLOCKED to Point.DOWN to BLOCKED_DOWN,
            FREE to Point.RIGHT to ALL,
            FREE to Point.UP to ALL,
            FREE to Point.LEFT to ALL,
            FREE to Point.DOWN to ALL,
            '|' to Point.RIGHT to BLOCKED_RIGHT,
            '|' to Point.UP to CONNECTED_UP,
            '|' to Point.LEFT to BLOCKED_LEFT,
            '|' to Point.DOWN to CONNECTED_DOWN,
            '-' to Point.RIGHT to CONNECTED_RIGHT,
            '-' to Point.UP to BLOCKED_UP,
            '-' to Point.LEFT to CONNECTED_LEFT,
            '-' to Point.DOWN to BLOCKED_DOWN,
            'F' to Point.RIGHT to BLOCKED_RIGHT,
            'F' to Point.UP to CONNECTED_UP,
            'F' to Point.LEFT to CONNECTED_LEFT,
            'F' to Point.DOWN to BLOCKED_DOWN,
            '7' to Point.RIGHT to CONNECTED_RIGHT,
            '7' to Point.UP to CONNECTED_UP,
            '7' to Point.LEFT to BLOCKED_LEFT,
            '7' to Point.DOWN to BLOCKED_DOWN,
            'L' to Point.RIGHT to BLOCKED_RIGHT,
            'L' to Point.UP to BLOCKED_UP,
            'L' to Point.LEFT to CONNECTED_LEFT,
            'L' to Point.DOWN to CONNECTED_DOWN,
            'J' to Point.RIGHT to CONNECTED_RIGHT,
            'J' to Point.UP to BLOCKED_UP,
            'J' to Point.LEFT to BLOCKED_LEFT,
            'J' to Point.DOWN to CONNECTED_DOWN,
        )
    }

    fun index(x: Int, y: Int, w: Int) = x + w * y
    fun CharSequence.tile(x: Int, y: Int, w: Int, h: Int) =
        if (x in 0 until w && y in 0 until h) this[index(x, y, w)] else BLOCKED

    fun CharSequence.isPoi(p: Point, w: Int, h: Int) =
        p.x in 0 until w && p.y in 0 until h &&
                this.tile(p.x, p.y, w, h) == FREE &&
                p.neighbors(includeDiagonal = false).count { this.tile(it.x, it.y, w, h) != FREE } > 1

    fun CharSequence.neighbourPoi(p: Point, w: Int, h: Int) = p.neighbors(includeDiagonal = false)
        .filter { isPoi(it, w, h) }

    data class MainBoard(val tiles: String, val width: Int, val height: Int) {
        override fun toString() = buildString {
            (0 until height).forEach { y ->
                append(tiles.subSequence(y * width, (y + 1) * width))
                append("\n")
            }
        }
    }

    fun MainBoard.index(x: Int, y: Int) = index(x, y, width)
    fun MainBoard.tile(x: Int, y: Int) = tiles.tile(x, y, width, height)
    private fun MainBoard.time(x: Int, y: Int) = when (tile(x, y)) {
        '|' -> 2
        '-' -> 3
        'F' -> 5
        '7' -> 7
        'L' -> 11
        'J' -> 13
        else -> 0
    }

    fun MainBoard.time() = (0 until height).sumOf { y ->
        (0 until width).sumOf { x -> time(x, y) * (1L + 1000 * x + y) }
    }

    fun MainBoard.findPoi(): Set<Point> = (0 until height).flatMap { y ->
        (0 until width).map { x -> Point(x, y) }
    }.filter { tiles.isPoi(it, width, height) }.toSet()

    fun MainBoard.findReachable(from: Point): Pair<Set<Point>, Boolean> {
        val toExplore = ArrayDeque<Point>()
        toExplore.add(from)
        val explored = mutableSetOf(from)
        var isLoop = true
        while (toExplore.isNotEmpty()) {
            val cur = toExplore.removeFirst()
            val next = when (tile(cur.x, cur.y)) {
                '|' -> setOf(cur.up(), cur.down())
                '-' -> setOf(cur.left(), cur.right())
                'F' -> setOf(cur.right(), cur.down())
                '7' -> setOf(cur.left(), cur.down())
                'L' -> setOf(cur.right(), cur.up())
                'J' -> setOf(cur.up(), cur.left())
                FREE -> {
                    isLoop = false
                    emptySet()
                }

                else -> error("$cur cannot be ${tile(cur.x, cur.y)}")
            }
            val newlyFound = next.filter { explored.add(it) }
            toExplore.addAll(newlyFound)
        }
        return explored to isLoop
    }


    data class DeductionResult(val mb: MainBoard, val added: Set<Point>, val poi: Set<Point>)

    fun candidates(boardData: CharSequence, w: Int, pos: Point) = pos.neighbors(includeDiagonal = false)
        .map {
            val idx = it.x + it.y * w
            val c = if (it.x in 0 until w && idx in boardData.indices) boardData[idx] else BLOCKED
            POSSIBILITIES[c to (it - pos)]!!
        }.reduce(Iterable<Char>::intersect)

    fun deduce(mb: MainBoard, poi: Set<Point>): DeductionResult {
        val added = mutableSetOf<Point>()
        val remainingPoi = poi.toMutableSet()
        val tileData = StringBuilder(mb.tiles)

        val toExplore = LinkedHashSet<Point>()
        toExplore.addAll(poi)
        while (toExplore.isNotEmpty()) {
            val cur = toExplore.removeFirst()
            val candidates = candidates(tileData, mb.width, cur)
            if (candidates.size == 1) {
                tileData.setCharAt(mb.index(cur.x, cur.y), candidates.first())
                added.add(cur)
                remainingPoi.remove(cur)
                val affected = tileData.neighbourPoi(cur, mb.width, mb.height)
                toExplore.addAll(affected)
                remainingPoi.addAll(affected)
            }
        }

        return DeductionResult(
            MainBoard(tileData.toString(), mb.width, mb.height),
            added,
            remainingPoi
        )
    }

    fun deduce2(mb: MainBoard, poi: Set<Point>, fullLoopSize: Int): DeductionResult {
        val (newMb, initialAdded, remainingPoi) = deduce(mb, poi)
        val added = initialAdded.toMutableSet()
        val tileData = StringBuilder(newMb.tiles)
        val toExplore = LinkedHashSet(remainingPoi)
        // after deduction, all poi have exactly 2 candidates
        while (toExplore.isNotEmpty()) {
            val cur = toExplore.removeFirst()
            val validCandidates = candidates(tileData, mb.width, cur).map { c ->
                val newTD = StringBuilder(tileData)
                newTD.setCharAt(index(cur.x, cur.y, mb.width), c)
                val newPoi = newTD.neighbourPoi(cur, mb.width, mb.height).toSet()
                val deductionRes = deduce(MainBoard(newTD.toString(), mb.width, mb.height), newPoi)
                val (stepMb, stepAdded) = deductionRes
                val loopExploration = LinkedHashSet(stepAdded)
                var loopFound = false
                var loopSize = 0
                while (loopExploration.isNotEmpty()) {
                    val loopStart = loopExploration.removeFirst()
                    val (reachable, isLoop) = stepMb.findReachable(loopStart)
                    if (isLoop) {
                        loopFound = true
                        loopSize = reachable.size
                        break
                    }
                }
                if (loopFound && loopSize == fullLoopSize) {
                    return DeductionResult(stepMb, added + stepAdded, emptySet())
                }
                c to if (loopFound) null else deductionRes
            }.filter { it.second != null }
            if (validCandidates.size == 1) {
                val (stepMb, stepAdded) = validCandidates.first().second!!
                tileData.clear()
                tileData.append(stepMb.tiles)
                added += stepAdded
                toExplore.removeAll(stepAdded)
                toExplore.addAll(stepAdded.flatMap { stepMb.tiles.neighbourPoi(it, mb.width, mb.height) })
            }
        }
        error("Better algorithm needed because there are still some ambiguous POI left")
    }

    data class Input(val tiles: String, val width: Int, val height: Int)

    override fun parseInput(stringInput: List<String>): Input {
        val height = stringInput.size
        val width = stringInput[0].length
        return Input(stringInput.joinToString(""), width, height)
    }

    override fun part1(input: Input, testArg: Any?): Long {
        val mb = MainBoard(input.tiles, input.width, input.height)
        val poi = mb.findPoi()
        val result = deduce(mb, poi)
        return result.mb.time()
    }

    override fun part2(input: Input, testArg: Any?): Long {
        val mb = MainBoard(input.tiles, input.width, input.height)
        val fullLoopSize = (0 until input.height).sumOf { y ->
            (0 until input.width).count { x -> mb.tile(x, y) != BLOCKED }
        }
        val poi = mb.findPoi()
        return deduce2(mb, poi, fullLoopSize).mb.time()
    }

    override fun testCases1() = listOf(
        TestCase(getInput("test1"), 290521L),
        TestCase(getInput("test2"), 1853455L),
    )

    override fun testCases2() = listOf(
        TestCase(getInput("test1"), 662985L),
        TestCase(getInput("test2"), 2663193L),
    )

}

fun main() {
    Day09().main()
}
