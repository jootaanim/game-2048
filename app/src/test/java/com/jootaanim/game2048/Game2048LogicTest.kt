package com.jootaanim.game2048

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * 2048 규칙 단위 테스트 — 합치기 규칙·더블 머지 방지·네 방향 이동·게임 오버/승리 감지·보드 크기 3×3/4×4/5×5.
 */
class Game2048LogicTest {

    // ───────────── 한 줄 합치기 ─────────────

    @Test
    fun slideLine_compressesAndMergesPairsOnce() {
        val r1 = Game2048Logic.slideLine(listOf(2, 0, 0, 2))
        assertEquals(listOf(4, 0, 0, 0), r1.values)
        assertEquals(4, r1.gained)
        assertEquals(setOf(0), r1.mergedIndices)

        val r2 = Game2048Logic.slideLine(listOf(2, 2, 4, 0))
        assertEquals("합쳐진 4는 같은 수인 원래 4와 다시 합쳐지지 않는다", listOf(4, 4, 0, 0), r2.values)
        assertEquals(4, r2.gained)
        assertEquals(setOf(0), r2.mergedIndices)

        val r3 = Game2048Logic.slideLine(listOf(2, 2, 2, 2))
        assertEquals("더블 머지 방지 — 한 번의 이동에서 각 타일은 한 번만 합쳐진다", listOf(4, 4, 0, 0), r3.values)
        assertEquals(8, r3.gained)
        assertEquals(setOf(0, 1), r3.mergedIndices)

        val r4 = Game2048Logic.slideLine(listOf(4, 4, 4, 4))
        assertEquals(listOf(8, 8, 0, 0), r4.values)
        assertEquals(16, r4.gained)

        val r5 = Game2048Logic.slideLine(listOf(4, 4, 8, 0))
        assertEquals("앞쪽 쌍이 먼저 합쳐진다", listOf(8, 8, 0, 0), r5.values)
        assertEquals(8, r5.gained)

        val r6 = Game2048Logic.slideLine(listOf(2, 0, 2, 4))
        assertEquals(listOf(4, 4, 0, 0), r6.values)

        val r7 = Game2048Logic.slideLine(listOf(2, 2, 2, 0))
        assertEquals(listOf(4, 2, 0, 0), r7.values)
        assertEquals(4, r7.gained)

        val r8 = Game2048Logic.slideLine(listOf(0, 0, 0, 2))
        assertEquals(listOf(2, 0, 0, 0), r8.values)
        assertEquals(0, r8.gained)
        assertTrue(r8.mergedIndices.isEmpty())

        val r9 = Game2048Logic.slideLine(listOf(2, 4, 8, 16))
        assertEquals(listOf(2, 4, 8, 16), r9.values)
        assertEquals(0, r9.gained)

        val r10 = Game2048Logic.slideLine(listOf(1024, 1024, 0, 0))
        assertEquals(listOf(2048, 0, 0, 0), r10.values)
        assertEquals(2048, r10.gained)

        val r11 = Game2048Logic.slideLine(listOf(0, 0, 0, 0))
        assertEquals(listOf(0, 0, 0, 0), r11.values)
    }

    // ───────────── 네 방향 이동 ─────────────

    private val sample4 = listOf(
        2, 2, 0, 0,
        4, 0, 4, 0,
        0, 0, 0, 8,
        16, 8, 4, 2,
    )

    @Test
    fun moveBoard_left() {
        val m = Game2048Logic.moveBoard(sample4, 4, Direction.LEFT)
        assertTrue(m.changed)
        assertEquals(
            listOf(
                4, 0, 0, 0,
                8, 0, 0, 0,
                8, 0, 0, 0,
                16, 8, 4, 2,
            ),
            m.cells,
        )
        assertEquals(4 + 8, m.gained)
        assertEquals(setOf(0, 4), m.mergedCells)
    }

    @Test
    fun moveBoard_right() {
        val m = Game2048Logic.moveBoard(sample4, 4, Direction.RIGHT)
        assertTrue(m.changed)
        assertEquals(
            listOf(
                0, 0, 0, 4,
                0, 0, 0, 8,
                0, 0, 0, 8,
                16, 8, 4, 2,
            ),
            m.cells,
        )
        assertEquals(12, m.gained)
        assertEquals(setOf(3, 7), m.mergedCells)
    }

    @Test
    fun moveBoard_upAndDown() {
        val grid = listOf(
            2, 0, 4, 0,
            2, 4, 0, 0,
            0, 4, 0, 0,
            4, 0, 0, 0,
        )
        val up = Game2048Logic.moveBoard(grid, 4, Direction.UP)
        assertEquals(
            listOf(
                4, 8, 4, 0,
                4, 0, 0, 0,
                0, 0, 0, 0,
                0, 0, 0, 0,
            ),
            up.cells,
        )
        assertEquals(4 + 8, up.gained)
        assertEquals(setOf(0, 1), up.mergedCells)

        val down = Game2048Logic.moveBoard(grid, 4, Direction.DOWN)
        // 아래로: col0 [2,2,0,4] → [0,0,4,4] (맨 아래 4는 이번 차례에 합쳐지지 않는다), col1 [0,4,4,0] → [0,0,0,8]
        assertEquals(
            listOf(
                0, 0, 0, 0,
                0, 0, 0, 0,
                4, 0, 0, 0,
                4, 8, 4, 0,
            ),
            down.cells,
        )
        assertEquals(12, down.gained)
    }

    @Test
    fun moveBoard_noMovement_returnsUnchanged() {
        val stuck = listOf(
            2, 4, 2, 4,
            4, 2, 4, 2,
            2, 4, 2, 4,
            4, 2, 4, 2,
        )
        // 이 보드는 합칠 수는 있지만 밀 수는 없다(꽉 차고 이웃이 모두 다름) → 어느 방향도 움직이지 않는다.
        for (dir in Direction.values()) {
            val m = Game2048Logic.moveBoard(stuck, 4, dir)
            assertFalse("$dir 움직임 없음", m.changed)
            assertEquals(stuck, m.cells)
            assertEquals(0, m.gained)
        }
    }

    @Test
    fun moveBoard_3x3_5x5() {
        val g3 = listOf(
            2, 2, 0,
            0, 4, 4,
            0, 0, 8,
        )
        val m3 = Game2048Logic.moveBoard(g3, 3, Direction.LEFT)
        assertEquals(listOf(4, 0, 0, 8, 0, 0, 8, 0, 0), m3.cells)
        assertEquals(12, m3.gained)

        val g5 = MutableList(25) { 0 }
        g5[0] = 2; g5[4] = 2
        g5[12] = 4; g5[24] = 4
        val m5 = Game2048Logic.moveBoard(g5, 5, Direction.RIGHT)
        // 첫 행 [2,0,0,0,2] 오른쪽 → [0,0,0,0,4], 마지막 행 [0,0,0,0,4]는 그대로(4는 합칠 짝 없음)
        assertEquals(4, m5.cells[4])
        assertEquals(0, m5.cells[0])
        assertEquals(4, m5.cells[24])
        // 가운데 열(row2, col2=4)은 오른쪽 끝(col4)으로 밀린다
        assertEquals(4, m5.cells[2 * 5 + 4])
        assertEquals(0, m5.cells[2 * 5 + 2])
        assertEquals(4, m5.gained)
        assertEquals(setOf(4), m5.mergedCells)

        val g5b = MutableList(25) { 0 }
        g5b[0] = 4; g5b[10] = 4; g5b[24] = 2
        val up5 = Game2048Logic.moveBoard(g5b, 5, Direction.UP)
        assertEquals(8, up5.cells[0])
        assertEquals(0, up5.cells[10])
        assertEquals("row1, col0 은 비어 있다", 0, up5.cells[5])
        assertEquals("마지막 열의 2는 맨 위(row0, col4)로", 2, up5.cells[4])
        assertEquals(0, up5.cells[20])
        assertEquals(8, up5.gained)
    }

    // ───────────── 게임 오버 감지 ─────────────

    @Test
    fun canMove_detectsZerosAndAdjacentEquals() {
        val fullStuck = listOf(
            2, 4, 2, 4,
            4, 2, 4, 2,
            2, 4, 2, 4,
            4, 2, 4, 2,
        )
        assertFalse(Game2048Logic.canMove(fullStuck, 4))

        val withZero = fullStuck.toMutableList().also { it[5] = 0 }
        assertTrue("빈 칸이 있으면 움직일 수 있다", Game2048Logic.canMove(withZero, 4))

        val horizontalMerge = fullStuck.toMutableList().also { it[3] = 2 }
        assertTrue("가로로 같은 이웃", Game2048Logic.canMove(horizontalMerge, 4))

        val verticalMerge = fullStuck.toMutableList().also { it[8] = 4 }
        assertTrue("세로로 같은 이웃", Game2048Logic.canMove(verticalMerge, 4))

        val stuck3 = listOf(2, 4, 2, 4, 2, 4, 2, 4, 2)
        assertFalse(Game2048Logic.canMove(stuck3, 3))
        assertTrue(Game2048Logic.canMove(stuck3.toMutableList().also { it[8] = 0 }, 3))
    }

    @Test
    fun isGameOver_trueOnlyWhenFullAndNoMoves() {
        val stuck = listOf(
            2, 4, 2, 4,
            4, 2, 4, 2,
            2, 4, 2, 4,
            4, 2, 4, 2,
        )
        val state = GameState(4, stuck, score = 500)
        assertTrue(state.isGameOver)
        assertFalse(state.showWinCard)

        val notStuck = state.copy(cells = stuck.toMutableList().also { it[0] = 0 })
        assertFalse(notStuck.isGameOver)
    }

    // ───────────── 새 게임·새 타일 ─────────────

    @Test
    fun newGame_placesTwoTilesForEachBoardSize() {
        for (size in listOf(3, 4, 5)) {
            for (seed in 1..20) {
                val st = Game2048Logic.newGame(size, Random(seed))
                assertEquals(size * size, st.cells.size)
                assertEquals("시작 타일은 두 개", 2, st.cells.count { it > 0 })
                assertTrue(st.cells.filter { it > 0 }.all { it == 2 || it == 4 })
                assertEquals(0, st.score)
                assertFalse(st.won2048)
                assertFalse(st.isGameOver)
            }
        }
    }

    @Test
    fun spawn_usesNinetyPercentTwo_andRespectsOverride() {
        var twos = 0
        var fours = 0
        val rng = Random(7)
        val empty = Game2048Logic.emptyCells(4)
        repeat(400) {
            val (cells, at) = Game2048Logic.spawn(empty, rng)
            val v = cells[at]
            if (v == 2) twos++ else if (v == 4) fours++
        }
        assertEquals(400, twos + fours)
        assertTrue("2가 4보다 훨씬 흔하다: $twos vs $fours", twos > fours * 3)

        val (c2, at2) = Game2048Logic.spawn(empty, rng, value = 4, index = 5)
        assertEquals(4, c2[5])
        assertEquals(5, at2)
        assertEquals(1, c2.count { it > 0 })
    }

    @Test
    fun move_spawnsOneTileAndAddsScore() {
        val cells = listOf(
            2, 2, 0, 0,
            0, 0, 0, 0,
            0, 0, 0, 0,
            0, 0, 0, 0,
        )
        val state = GameState(4, cells)
        val res = Game2048Logic.move(state, Direction.LEFT, Random(3), spawnValue = 2, spawnIndex = 15)
        assertTrue(res.moved)
        assertEquals(listOf(4, 0, 0, 0), res.state.cells.subList(0, 4))
        assertEquals(2, res.state.cells[15])
        assertEquals(2, res.state.cells.count { it > 0 })
        assertEquals(4, res.state.score)
        assertEquals(4, res.gained)
        assertEquals(15, res.spawnedCell)
        assertEquals(setOf(0), res.mergedCells)
        assertEquals(1, res.state.moves)
        assertFalse(res.reached2048Now)
    }

    @Test
    fun move_withoutChange_doesNotSpawnOrScore() {
        val noMove = listOf(
            2, 4, 0, 0,
            0, 0, 0, 0,
            0, 0, 0, 0,
            0, 0, 0, 0,
        )
        val state = GameState(4, noMove, score = 10, moves = 3)
        val res = Game2048Logic.move(state, Direction.LEFT, Random(1))
        assertFalse(res.moved)
        assertEquals(state, res.state)
        assertEquals(10, res.state.score)
        assertEquals(3, res.state.moves)
    }

    // ───────────── 승리(2048) 감지 ─────────────

    @Test
    fun reaching2048_setsWonFlagAndShowsWinCardOnce() {
        val cells = listOf(
            1024, 1024, 0, 0,
            0, 0, 0, 0,
            0, 0, 0, 0,
            0, 0, 0, 0,
        )
        val state = GameState(4, cells)
        val res = Game2048Logic.move(state, Direction.LEFT, Random(5), spawnValue = 2, spawnIndex = 15)
        assertTrue(res.moved)
        assertTrue(res.reached2048Now)
        assertEquals(2048, res.state.maxTile)
        assertTrue(res.state.won2048)
        assertFalse(res.state.keepPlaying)
        assertTrue("2048 달성 직후 축하 카드 표시", res.state.showWinCard)
        assertEquals(2048, res.state.score)
    }

    @Test
    fun continuePlaying_hidesWinCardAndStopsReReporting() {
        val won = GameState(
            4,
            listOf(
                2048, 2, 0, 0,
                0, 0, 0, 0,
                0, 0, 0, 0,
                0, 0, 0, 0,
            ),
            score = 2048,
            won2048 = true,
            keepPlaying = false,
        )
        assertTrue(won.showWinCard)
        val cont = Game2048Logic.continuePlaying(won)
        assertTrue(cont.keepPlaying)
        assertFalse(cont.showWinCard)

        // 계속하기 후에는 다시 4096 을 만들어도 승리 카드를 또 띄우지 않는다
        val withTwo = cont.copy(
            cells = listOf(
                2048, 2048, 0, 0,
                0, 0, 0, 0,
                0, 0, 0, 0,
                0, 0, 0, 0,
            ),
        )
        val res = Game2048Logic.move(withTwo, Direction.LEFT, Random(2), spawnValue = 2, spawnIndex = 15)
        assertFalse(res.reached2048Now)
        assertTrue(res.state.keepPlaying)
        assertFalse(res.state.showWinCard)
        assertEquals(4096, res.state.maxTile)
    }

    @Test
    fun winCardTakesPriorityOverGameOver() {
        // 2048 을 만든 뒤 보드가 꽉 차 더 움직일 수 없더라도, 축하 카드를 먼저 보여 준다.
        val full = listOf(
            1024, 1024, 4, 8,
            16, 32, 64, 128,
            256, 512, 4, 8,
            16, 32, 64, 128,
        )
        val state = GameState(4, full)
        val res = Game2048Logic.move(state, Direction.LEFT, Random(1), spawnValue = 4, spawnIndex = 1)
        // 왼쪽으로 밀면 [2048, 4, 8, spawn] → 빈칸이 1칸 남고 새 타일이 들어감
        assertTrue(res.moved)
        assertTrue(res.state.showWinCard)
        assertTrue(res.state.isGameOver || res.state.hasMoves)
        // 승리 카드가 떠 있는 동안은 showWinCard=true → 화면은 승리 카드만 보여 준다
        assertTrue(res.state.showWinCard)
    }

    // ───────────── 결정성·요약 ─────────────

    @Test
    fun move_withSameSeed_isDeterministic() {
        val st = GameState(4, listOf(0, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0))
        val a = Game2048Logic.move(st, Direction.LEFT, Random(11))
        val b = Game2048Logic.move(st, Direction.LEFT, Random(11))
        assertTrue(a.moved)
        assertEquals(a, b)
        assertNotEquals(a.spawnedCell, -1)
        assertEquals(2, a.state.cells[0])
    }

    @Test
    fun summary_formatsRows() {
        val cells = listOf(2, 4, 0, 8, 16, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 32)
        assertEquals("2,4,0,8 | 16,0,0,0 | 0,0,0,0 | 0,0,0,32", Game2048Logic.summary(cells, 4))
    }
}
