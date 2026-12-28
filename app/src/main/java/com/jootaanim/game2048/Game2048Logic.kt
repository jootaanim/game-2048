package com.jootaanim.game2048

import kotlin.random.Random

/** 타일을 움직이는 네 방향. */
enum class Direction { UP, DOWN, LEFT, RIGHT }

/** 한 줄을 이동 방향의 앞쪽으로 밀었을 때의 결과. */
data class LineSlide(
    val values: List<Int>,
    val gained: Int,
    /** 결과 줄에서 합쳐져 새로 만들어진 타일의 위치(0-based). */
    val mergedIndices: Set<Int>,
)

/** 보드 한 장의 상태 — 불변 값으로 다뤄 실행 취소·자동 저장이 쉽다. */
data class GameState(
    val size: Int,
    val cells: List<Int>,
    val score: Int = 0,
    /** 이 게임에서 2048 타일을 한 번이라도 만든 적이 있는지. */
    val won2048: Boolean = false,
    /** 2048 달성 후 “계속하기”를 눌러 끝없이 이어 가는 중인지. */
    val keepPlaying: Boolean = false,
    val moves: Int = 0,
) {
    val maxTile: Int get() = cells.maxOrNull() ?: 0

    /** 2048 을 처음 달성한 직후 축하 카드를 보여 줄지. */
    val showWinCard: Boolean get() = won2048 && !keepPlaying

    /** 더 이상 움직일 수 없는 상태인지(빈 칸도 없고 합칠 수 있는 이웃도 없음). */
    val isGameOver: Boolean get() = !Game2048Logic.canMove(cells, size)

    /** 지금 움직일 수 있는 수가 하나라도 있는지. */
    val hasMoves: Boolean get() = Game2048Logic.canMove(cells, size)
}

/** 보드 한 번 이동 결과(새 타일을 넣기 전). */
data class BoardMove(
    val cells: List<Int>,
    val gained: Int,
    val changed: Boolean,
    val mergedCells: Set<Int>,
)

/** 이동 후 새 타일까지 넣은 최종 결과. */
data class MoveResult(
    val state: GameState,
    val moved: Boolean,
    val mergedCells: Set<Int> = emptySet(),
    val spawnedCell: Int = -1,
    val gained: Int = 0,
    val reached2048Now: Boolean = false,
)

/**
 * 2048 규칙 — 순수 함수만 모아 두어 단위 테스트로 규칙을 검증한다.
 *
 * - 같은 숫자 두 개가 만나면 한 번만 합쳐진다(더블 머지 방지: [2,2,4] → [4,4], [2,2,2,2] → [4,4]).
 * - 타일은 이동 방향의 끝까지 밀린다.
 */
object Game2048Logic {

    const val WIN_TILE = 2048

    fun emptyCells(size: Int): List<Int> = List(size * size) { 0 }

    /**
     * 한 줄(앞쪽이 index 0)을 왼쪽으로 민다.
     * 0 은 건너뛰고, 같은 값 두 개는 한 번만 합친다.
     */
    fun slideLine(line: List<Int>): LineSlide {
        val compact = line.filter { it != 0 }
        val out = ArrayList<Int>(line.size)
        val merged = HashSet<Int>()
        var gained = 0
        var i = 0
        while (i < compact.size) {
            if (i + 1 < compact.size && compact[i] == compact[i + 1]) {
                val v = compact[i] * 2
                merged.add(out.size)
                out.add(v)
                gained += v
                i += 2
            } else {
                out.add(compact[i])
                i += 1
            }
        }
        while (out.size < line.size) out.add(0)
        return LineSlide(out, gained, merged)
    }

    /**
     * 방향별로 각 줄이 읽히는 셀 인덱스 순서(이동 방향의 끝 쪽이 0).
     * 예: LEFT 는 각 행을 왼쪽→오른쪽, RIGHT 는 오른쪽→왼쪽 순서로 읽는다.
     */
    fun lineOrder(size: Int, dir: Direction): List<List<Int>> {
        val lines = ArrayList<List<Int>>(size)
        when (dir) {
            Direction.LEFT -> for (r in 0 until size) lines.add((0 until size).map { c -> r * size + c })
            Direction.RIGHT -> for (r in 0 until size) lines.add((0 until size).map { c -> r * size + (size - 1 - c) })
            Direction.UP -> for (c in 0 until size) lines.add((0 until size).map { r -> r * size + c })
            Direction.DOWN -> for (c in 0 until size) lines.add((0 until size).map { r -> (size - 1 - r) * size + c })
        }
        return lines
    }

    /** 새 타일을 넣기 전까지의 보드 이동. */
    fun moveBoard(cells: List<Int>, size: Int, dir: Direction): BoardMove {
        val out = cells.toMutableList()
        val merged = HashSet<Int>()
        var gained = 0
        for (line in lineOrder(size, dir)) {
            val values = line.map { cells[it] }
            val slid = slideLine(values)
            for (j in line.indices) {
                out[line[j]] = slid.values[j]
                if (j in slid.mergedIndices) merged.add(line[j])
            }
            gained += slid.gained
        }
        val changed = out != cells
        return BoardMove(out, gained, changed, merged)
    }

    /** 빈 칸 목록. */
    fun emptyIndices(cells: List<Int>): List<Int> = cells.indices.filter { cells[it] == 0 }

    /** 보드에 빈 칸이 있거나, 가로·세로로 이웃한 같은 숫자가 있으면 움직일 수 있다. */
    fun canMove(cells: List<Int>, size: Int): Boolean {
        if (cells.size != size * size) return false
        if (cells.any { it == 0 }) return true
        for (r in 0 until size) {
            for (c in 0 until size) {
                val v = cells[r * size + c]
                if (c + 1 < size && cells[r * size + c + 1] == v) return true
                if (r + 1 < size && cells[(r + 1) * size + c] == v) return true
            }
        }
        return false
    }

    /** 새 타일 값 — 90% 확률로 2, 10% 확률로 4. */
    fun randomTileValue(rng: Random): Int = if (rng.nextInt(10) == 0) 4 else 2

    /** 빈 칸 하나에 새 타일을 놓는다. */
    fun spawn(cells: List<Int>, rng: Random, value: Int? = null, index: Int? = null): Pair<List<Int>, Int> {
        val empties = emptyIndices(cells)
        if (empties.isEmpty()) return cells to -1
        val at = index?.takeIf { it in empties } ?: empties[rng.nextInt(empties.size)]
        val out = cells.toMutableList()
        out[at] = value ?: randomTileValue(rng)
        return out to at
    }

    /** 새 게임 — 빈 보드에 시작 타일 두 개(2 또는 4)를 놓는다. */
    fun newGame(size: Int, rng: Random): GameState {
        var cells = emptyCells(size)
        repeat(2) {
            val (next, _) = spawn(cells, rng)
            cells = next
        }
        return GameState(size = size, cells = cells)
    }

    /**
     * 한 수 이동하고 새 타일을 하나 놓는다.
     * 움직일 수 없으면 moved=false 로 원래 상태를 그대로 돌려준다.
     */
    fun move(
        state: GameState,
        dir: Direction,
        rng: Random,
        spawnValue: Int? = null,
        spawnIndex: Int? = null,
    ): MoveResult {
        val board = moveBoard(state.cells, state.size, dir)
        if (!board.changed) return MoveResult(state, moved = false)

        val (withSpawn, spawnedCell) = spawn(board.cells, rng, spawnValue, spawnIndex)
        val newScore = state.score + board.gained
        val reachedNow = !state.won2048 && (withSpawn.maxOrNull() ?: 0) >= WIN_TILE
        val next = state.copy(
            cells = withSpawn,
            score = newScore,
            won2048 = state.won2048 || reachedNow,
            keepPlaying = state.keepPlaying,
            moves = state.moves + 1,
        )
        return MoveResult(
            state = next,
            moved = true,
            mergedCells = board.mergedCells,
            spawnedCell = spawnedCell,
            gained = board.gained,
            reached2048Now = reachedNow,
        )
    }

    /** 2048 달성 축하 카드에서 “계속하기” — 끝없이 이어서 플레이한다. */
    fun continuePlaying(state: GameState): GameState = state.copy(keepPlaying = true)

    /** 테스트·화면 표시용 보드 요약: "2,4,0,8 | ..." */
    fun summary(cells: List<Int>, size: Int): String =
        (0 until size).joinToString(" | ") { r ->
            (0 until size).joinToString(",") { c -> cells[r * size + c].toString() }
        }
}
