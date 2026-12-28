package com.jootaanim.game2048

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * 진행 상태 자동 저장·실행 취소 기록·보드 크기별 누적 기록·설정 저장 검증.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class Game2048StoreTest {

    private val ctx: Context get() = ApplicationProvider.getApplicationContext()
    private lateinit var store: Game2048Store

    @Before
    fun setUp() {
        ctx.getSharedPreferences(Game2048Store.PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
        store = Game2048Store(ctx)
    }

    @After
    fun tearDown() {
        ctx.getSharedPreferences(Game2048Store.PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
    }

    @Test
    fun defaults() {
        assertEquals(4, store.boardSize)
        assertEquals(Game2048Store.THEME_SYSTEM, store.themeMode)
        assertEquals("", store.languageTag)
        assertTrue(store.vibration)
        assertTrue(store.sound)
        assertTrue(store.loadGames().isEmpty())
        val stats = store.loadStats()
        assertEquals(listOf(3, 4, 5), stats.keys.toList())
        assertTrue(stats.values.all { it == SizeStats() })
    }

    @Test
    fun settings_roundTrip() {
        store.boardSize = 5
        store.themeMode = Game2048Store.THEME_DARK
        store.languageTag = "ja"
        store.vibration = false
        store.sound = false

        val reopened = Game2048Store(ctx)
        assertEquals(5, reopened.boardSize)
        assertEquals(Game2048Store.THEME_DARK, reopened.themeMode)
        assertEquals("ja", reopened.languageTag)
        assertFalse(reopened.vibration)
        assertFalse(reopened.sound)

        reopened.languageTag = ""
        assertEquals("", Game2048Store(ctx).languageTag)
        reopened.boardSize = 99
        assertEquals("허용되지 않은 보드 크기는 기본값 4로", 4, Game2048Store(ctx).boardSize)
        reopened.themeMode = "weird"
        assertEquals(Game2048Store.THEME_SYSTEM, Game2048Store(ctx).themeMode)
    }

    @Test
    fun gamesAndUndo_roundTrip() {
        val g3 = GameState(3, listOf(2, 0, 0, 0, 4, 0, 0, 0, 0), score = 12, moves = 2)
        val g4 = GameState(
            4,
            listOf(
                2, 4, 8, 16,
                32, 64, 128, 256,
                512, 1024, 2, 4,
                8, 16, 32, 64,
            ),
            score = 12480,
            won2048 = true,
            keepPlaying = true,
            moves = 88,
        )
        val previous = GameState(4, listOf(2, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0), score = 4, moves = 1)
        store.saveGames(
            mapOf(3 to g3, 4 to g4),
            mapOf(3 to emptyList(), 4 to listOf(previous)),
        )

        val reopened = Game2048Store(ctx)
        val games = reopened.loadGames()
        assertEquals(setOf(3, 4), games.keys)
        assertEquals(g3, games[3])
        assertEquals(g4, games[4])
        val undo = reopened.loadUndo()
        assertEquals(listOf(previous), undo[4])
        assertTrue(undo[3].isNullOrEmpty())

        reopened.clearSaves()
        assertTrue(Game2048Store(ctx).loadGames().isEmpty())
        assertTrue(Game2048Store(ctx).loadUndo().isEmpty())
    }

    @Test
    fun undoStack_isCappedAtTen() {
        val states = (1..14).map { i -> GameState(4, List(16) { 0 }.toMutableList().also { it[0] = i }, score = i) }
        store.saveGames(mapOf(4 to states.last()), mapOf(4 to states))
        val loaded = Game2048Store(ctx).loadUndo()[4]!!
        assertEquals(10, loaded.size)
        assertEquals("가장 오래된 것부터 버리고 최근 10개만 남긴다", states.takeLast(10), loaded)
    }

    @Test
    fun stats_roundTripAndSanitize() {
        store.saveStats(
            mapOf(
                3 to SizeStats(bestScore = 100, bestTile = 32, playCount = 3, clearCount = 0),
                4 to SizeStats(bestScore = 20480, bestTile = 2048, playCount = 12, clearCount = 1),
                5 to SizeStats(bestScore = 900, bestTile = 64, playCount = 1, clearCount = 0),
            )
        )
        val loaded = Game2048Store(ctx).loadStats()
        assertEquals(SizeStats(20480, 2048, 12, 1), loaded[4])
        assertEquals(SizeStats(100, 32, 3, 0), loaded[3])
        assertEquals(SizeStats(900, 64, 1, 0), loaded[5])

        // 잘못된 JSON 이 저장돼 있어도 기본값으로 안전하게 돌아온다
        ctx.getSharedPreferences(Game2048Store.PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(Game2048Store.KEY_STATS, "{not json").commit()
        assertTrue(Game2048Store(ctx).loadStats().values.all { it == SizeStats() })

        Game2048Store(ctx).clearStats()
        assertTrue(Game2048Store(ctx).loadStats().values.all { it == SizeStats() })
    }

    @Test
    fun invalidGameJson_isIgnoredSafely() {
        val prefs = ctx.getSharedPreferences(Game2048Store.PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(Game2048Store.KEY_STATES, "{broken").commit()
        assertTrue(Game2048Store(ctx).loadGames().isEmpty())

        // 셀 개수가 보드 크기와 맞지 않으면 그 항목만 버린다
        prefs.edit().putString(
            Game2048Store.KEY_STATES,
            """{"4":{"current":{"cells":[2,4,8],"score":10,"won2048":false,"keepPlaying":false,"moves":1}},"3":{"current":{"cells":[2,0,0,0,0,0,0,0,0],"score":2,"won2048":false,"keepPlaying":false,"moves":1}}}"""
        ).commit()
        val loaded = Game2048Store(ctx).loadGames()
        assertNull(loaded[4])
        assertEquals(2, loaded[3]?.score)
    }

    @Test
    fun stateJson_roundTrip() {
        val st = GameState(4, List(16) { it }, score = 55, won2048 = true, keepPlaying = false, moves = 9)
        val back = Game2048Store.parseState(Game2048Store.stateToJson(st), 4)
        assertEquals(st, back)
    }
}
