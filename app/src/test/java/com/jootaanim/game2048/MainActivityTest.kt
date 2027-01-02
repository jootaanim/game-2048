package com.jootaanim.game2048

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Rect
import android.os.Looper
import android.os.SystemClock
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.SwitchCompat
import androidx.test.core.app.ApplicationProvider
import kotlin.random.Random
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowDialog

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "ko")
class MainActivityTest {

    @Before
    fun setUp() {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        ctx.getSharedPreferences(Game2048Store.PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
    }

    @After
    fun tearDown() {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        ctx.getSharedPreferences(Game2048Store.PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
    }

    // ───────────── 도우미 ─────────────

    private fun idle(rounds: Int = 2) {
        repeat(rounds) { shadowOf(Looper.getMainLooper()).idle() }
    }

    private fun launch(): MainActivity {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        idle()
        return controller.get()
    }

    private fun findTag(root: View, tag: String): View? {
        if (root.tag == tag) return root
        if (root is ViewGroup) {
            for (i in 0 until root.childCount) {
                findTag(root.getChildAt(i), tag)?.let { return it }
            }
        }
        return null
    }

    private fun requireTag(act: MainActivity, tag: String): View =
        findTag(act.window.decorView, tag) ?: error("뷰를 찾을 수 없음: $tag")

    private fun hasTag(act: MainActivity, tag: String): Boolean = findTag(act.window.decorView, tag) != null

    private fun clickTag(act: MainActivity, tag: String) {
        val v = requireTag(act, tag)
        assertTrue("clickable: $tag", v.isClickable)
        v.performClick()
        idle()
    }

    private fun textOf(act: MainActivity, tag: String): String =
        (requireTag(act, tag) as TextView).text.toString()

    private fun collectTexts(v: View, out: MutableList<String>) {
        if (v is TextView && !v.text.isNullOrEmpty()) out.add(v.text.toString())
        if (v is ViewGroup) for (i in 0 until v.childCount) collectTexts(v.getChildAt(i), out)
    }

    private fun allTexts(act: MainActivity): List<String> {
        val out = ArrayList<String>()
        collectTexts(act.window.decorView, out)
        return out
    }

    private fun clipboardText(act: MainActivity): String? {
        val cm = act.getSystemService(ClipboardManager::class.java)
        return cm?.primaryClip?.getItemAt(0)?.text?.toString()
    }

    private fun boundsIn(root: View, child: View): Rect {
        var x = 0
        var y = 0
        var p: View? = child
        while (p != null && p !== root) {
            x += p.left
            y += p.top
            p = p.parent as? View
        }
        return Rect(x, y, x + child.width, y + child.height)
    }

    private fun layoutAt(act: MainActivity, w: Int = 1080, h: Int = 1920) {
        idle()
        val decor = act.window.decorView
        val ws = View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY)
        val hs = View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY)
        decor.measure(ws, hs)
        decor.layout(0, 0, w, h)
        idle()
        if (decor.width != w || decor.height != h) {
            decor.measure(ws, hs)
            decor.layout(0, 0, w, h)
        }
    }

    /** 원하는 보드 상태로 현재 4×4 게임을 바꿔 둔다. */
    private fun setGame(act: MainActivity, cells: List<Int>, score: Int = 0, won2048: Boolean = false, keepPlaying: Boolean = false) {
        act.games[act.boardSize] = GameState(act.boardSize, cells, score = score, won2048 = won2048, keepPlaying = keepPlaying)
        act.undoStacks[act.boardSize] = mutableListOf()
        act.render()
        idle()
    }

    private fun swipe(act: MainActivity, fromX: Float, fromY: Float, toX: Float, toY: Float) {
        val board = requireTag(act, "board_view")
        layoutAt(act)
        val down = SystemClock.uptimeMillis()
        val e1 = MotionEvent.obtain(down, down, MotionEvent.ACTION_DOWN, fromX, fromY, 0)
        val e2 = MotionEvent.obtain(down, down + 40, MotionEvent.ACTION_UP, toX, toY, 0)
        board.dispatchTouchEvent(e1)
        board.dispatchTouchEvent(e2)
        e1.recycle()
        e2.recycle()
        idle()
    }

    private fun confirmLatestDialog() {
        val dialog = ShadowDialog.getLatestDialog() as AlertDialog
        assertNotNull(dialog)
        assertTrue(dialog.isShowing)
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick()
        idle()
    }

    // ───────────── 첫 화면 ─────────────

    @Test
    fun launch_gameScreen_showsTitleScoreTabsAndTwoTiles() {
        val act = launch()
        assertEquals(MainActivity.TAB_GAME, act.tab)
        assertEquals("초간단 2048", textOf(act, "game_title"))
        assertTrue(textOf(act, "game_subtitle").contains("스와이프"))
        assertEquals("0", textOf(act, "score_value"))
        assertEquals("0", textOf(act, "best_value"))
        assertEquals("되돌리기", textOf(act, "btn_undo"))
        assertEquals("새 게임", textOf(act, "btn_new_game"))

        val tabs = requireTag(act, "tab_bar") as LinearLayout
        assertEquals(3, tabs.childCount)
        assertEquals("게임", (tabs.getChildAt(0) as TextView).text.toString())
        assertEquals("기록", (tabs.getChildAt(1) as TextView).text.toString())
        assertEquals("설정", (tabs.getChildAt(2) as TextView).text.toString())

        val board = act.boardView!!
        assertEquals(4, board.boardSize)
        assertEquals(16, board.cells.size)
        assertEquals("시작 타일 두 개", 2, board.cells.count { it > 0 })
        assertTrue(board.inputEnabled)
        // 첫 게임은 플레이 횟수 1로 시작한다
        assertEquals(1, act.statsFor(4).playCount)
        // 테스트 환경에서는 광고를 요청하지 않는다
        assertNull(act.bannerAdView)
        assertEquals(View.GONE, requireTag(act, "banner_slot").visibility)
    }

    // ───────────── 스와이프 · 합치기 · 되돌리기 ─────────────

    @Test
    fun swipeLeft_mergesAndSpawns_thenUndoRestoresExactState() {
        val act = launch()
        setGame(act, listOf(2, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0))
        act.rng = Random(5)
        layoutAt(act)

        swipe(act, 600f, 800f, 100f, 800f)

        val st = act.currentState()
        assertEquals("합치기 결과", listOf(4, 0, 0, 0), st.cells.subList(0, 4))
        assertEquals("새 타일 하나 추가", 2, st.cells.count { it > 0 })
        assertEquals(4, st.score)
        assertEquals(1, st.moves)
        assertEquals("4", textOf(act, "score_value"))
        assertEquals("최고 점수 갱신", "4", textOf(act, "best_value"))
        assertEquals("되돌리기 1", textOf(act, "btn_undo"))

        val board = act.boardView!!
        assertEquals(setOf(0), board.mergedCells)
        assertTrue("새 타일 위치 표시", board.newCell >= 0)
        assertEquals("테스트 환경에서는 애니메이션을 끝낸 상태", 1f, board.animProgress)

        // 실행 취소 → 이동 전 상태 그대로
        clickTag(act, "btn_undo")
        val back = act.currentState()
        assertEquals(listOf(2, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0), back.cells)
        assertEquals(0, back.score)
        assertEquals("0", textOf(act, "score_value"))
        assertEquals("되돌리기", textOf(act, "btn_undo"))
        // 최고 점수 기록은 되돌려도 유지된다
        assertEquals(4, act.statsFor(4).bestScore)
    }

    @Test
    fun swipeUpDownRight_moveTilesInEachDirection() {
        val act = launch()
        setGame(act, listOf(0, 0, 0, 0, 0, 2, 0, 0, 0, 2, 0, 0, 0, 0, 0, 0))
        act.rng = Random(3)
        layoutAt(act)
        swipe(act, 500f, 1100f, 500f, 500f) // 위로
        assertEquals(4, act.currentState().cells[1])
        assertEquals(0, act.currentState().cells[5])
        assertEquals(4, act.currentState().score)

        setGame(act, listOf(0, 0, 0, 0, 0, 2, 0, 0, 0, 2, 0, 0, 0, 0, 0, 0))
        layoutAt(act)
        swipe(act, 500f, 500f, 500f, 1100f) // 아래로
        assertEquals(4, act.currentState().cells[13])

        setGame(act, listOf(2, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0))
        layoutAt(act)
        swipe(act, 200f, 700f, 800f, 700f) // 오른쪽으로
        assertEquals(4, act.currentState().cells[3])
        assertEquals(4, act.currentState().score)
    }

    @Test
    fun keyboardArrowKeys_moveTiles() {
        val act = launch()
        setGame(act, listOf(0, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0))
        act.rng = Random(8)
        val down = KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_LEFT)
        assertTrue(act.onKeyDown(KeyEvent.KEYCODE_DPAD_LEFT, down))
        idle()
        assertEquals(2, act.currentState().cells[0])
        assertEquals(1, act.currentState().moves)

        // 오른쪽 키 → 타일이 오른쪽 끝으로
        assertTrue(act.onKeyDown(KeyEvent.KEYCODE_DPAD_RIGHT, KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_RIGHT)))
        idle()
        assertEquals(2, act.currentState().moves)
        assertTrue("첫 줄의 타일이 오른쪽 끝으로", act.currentState().cells[3] >= 2)

        // 게임 탭이 아닐 때는 방향키가 게임을 움직이지 않는다
        clickTag(act, "tab_records")
        val movesBefore = act.currentState().moves
        act.onKeyDown(KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_LEFT))
        assertEquals(movesBefore, act.currentState().moves)
    }

    @Test
    fun undo_whenEmpty_returnsFalseAndKeepsState() {
        val act = launch()
        val before = act.currentState()
        assertFalse(act.undo())
        assertEquals(before, act.currentState())
    }

    @Test
    fun undo_keepsAtMostTenSteps() {
        val act = launch()
        setGame(act, listOf(2, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0), score = 100)
        // 이미 10개의 실행 취소 기록이 쌓여 있다고 가정
        act.undoStacks[4] = (1..10).map { i ->
            GameState(4, listOf(2, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0), score = i)
        }.toMutableList()
        act.rng = Random(5)
        assertTrue(act.move(Direction.LEFT))
        assertEquals("최대 10개 유지", 10, act.undoStacks[4]!!.size)
        assertEquals("가장 오래된 기록이 빠지고 직전 상태가 들어간다", 100, act.undoStacks[4]!!.last().score)
        assertEquals(2, act.undoStacks[4]!!.first().score)

        assertTrue(act.undo())
        assertEquals(100, act.currentState().score)
        repeat(9) { assertTrue(act.undo()) }
        assertEquals("열 번째 되돌리기 뒤 가장 오래된 기록의 상태", 2, act.currentState().score)
        assertFalse("10번을 다 되돌리면 더는 되돌릴 수 없다", act.undo())
    }

    // ───────────── 새 게임 ─────────────

    @Test
    fun newGameButton_withScore_asksFirst_thenStartsFresh() {
        val act = launch()
        setGame(act, listOf(4, 8, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0), score = 120)
        val playBefore = act.statsFor(4).playCount

        clickTag(act, "btn_new_game")
        val dialog = ShadowDialog.getLatestDialog() as AlertDialog
        assertTrue(dialog.isShowing)
        val texts = ArrayList<String>()
        collectTexts(dialog.window!!.decorView, texts)
        assertTrue(texts.any { it.contains("120") })
        // 취소하면 그대로
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).performClick()
        idle()
        assertEquals(120, act.currentState().score)

        clickTag(act, "btn_new_game")
        confirmLatestDialog()
        val st = act.currentState()
        assertEquals(0, st.score)
        assertEquals("새 게임은 타일 2개로 시작", 2, st.cells.count { it > 0 })
        assertTrue(act.undoStacks[4].isNullOrEmpty())
        assertEquals(playBefore + 1, act.statsFor(4).playCount)
        assertEquals("0", textOf(act, "score_value"))
    }

    @Test
    fun newGameButton_withZeroScore_startsImmediatelyWithoutDialog() {
        val act = launch()
        val playBefore = act.statsFor(4).playCount
        clickTag(act, "btn_new_game")
        assertNull("점수가 0이면 확인 없이 바로", ShadowDialog.getLatestDialog())
        assertEquals(playBefore + 1, act.statsFor(4).playCount)
        assertEquals(0, act.currentState().score)
    }

    // ───────────── 게임 오버 · 승리 ─────────────

    private val stuckBoard = listOf(
        2, 4, 2, 4,
        4, 2, 4, 2,
        2, 4, 2, 4,
        4, 2, 4, 2,
    )

    @Test
    fun gameOver_detected_showsCardAndBlocksInput_restartWorks() {
        val act = launch()
        setGame(act, stuckBoard, score = 480)

        assertNotNull("게임 오버 카드", findTag(act.window.decorView, "game_over_card"))
        assertEquals("게임 오버", textOf(act, "gameover_title"))
        assertTrue(textOf(act, "gameover_msg").contains("480"))
        assertFalse("게임 오버 상태에서는 보드 입력 막힘", act.boardView!!.inputEnabled)
        assertFalse("움직일 수 없다", act.move(Direction.LEFT))
        assertEquals(480, act.currentState().score)

        clickTag(act, "btn_restart")
        assertEquals(0, act.currentState().score)
        assertNull(findTag(act.window.decorView, "game_over_card"))
        assertTrue(act.boardView!!.inputEnabled)
    }

    @Test
    fun win2048_showsCelebration_continueAllowsEndlessPlay() {
        val act = launch()
        setGame(act, listOf(1024, 1024, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0))
        act.rng = Random(4)
        layoutAt(act)
        assertTrue(act.move(Direction.LEFT))
        val st = act.currentState()
        assertEquals(2048, st.maxTile)
        assertTrue(st.won2048)
        assertEquals(1, act.statsFor(4).clearCount)

        assertNotNull("2048 축하 카드", findTag(act.window.decorView, "win_card"))
        assertEquals("2048 달성!", textOf(act, "win_title"))
        assertTrue(textOf(act, "win_msg").contains("2048"))
        assertFalse("축하 카드가 떠 있는 동안 보드 입력 막힘", act.boardView!!.inputEnabled)
        assertFalse("계속하기 전에는 더 둘 수 없다", act.move(Direction.RIGHT))

        // 계속하기 → 끝없이 이어서 플레이
        clickTag(act, "btn_continue")
        assertNull(findTag(act.window.decorView, "win_card"))
        assertTrue(act.currentState().keepPlaying)
        assertTrue(act.boardView!!.inputEnabled)
        assertTrue("계속하기 후 다시 이동 가능", act.move(Direction.RIGHT))
        // 클리어 횟수는 게임당 한 번만
        assertEquals(1, act.statsFor(4).clearCount)
    }

    @Test
    fun winCard_newGameButton_startsNewGame() {
        val act = launch()
        setGame(act, listOf(1024, 1024, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0))
        act.rng = Random(4)
        assertTrue(act.move(Direction.LEFT))
        clickTag(act, "btn_new_game_win")
        assertEquals(0, act.currentState().score)
        assertFalse(act.currentState().won2048)
        assertNull(findTag(act.window.decorView, "win_card"))
    }

    // ───────────── 기록 탭 ─────────────

    @Test
    fun recordsTab_showsPerSizeStats_andClearRecordsResets() {
        val act = launch()
        setGame(act, listOf(2, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0))
        act.rng = Random(5)
        assertTrue(act.move(Direction.LEFT))

        clickTag(act, "tab_records")
        assertNotNull(findTag(act.window.decorView, "records_screen"))
        assertEquals("기록", textOf(act, "records_title"))
        for (size in listOf(3, 4, 5)) {
            assertNotNull("보드 $size 카드", findTag(act.window.decorView, "record_card_$size"))
        }
        assertNotNull("현재 보드 크기 표시", findTag(act.window.decorView, "record_current_4"))
        assertEquals("4 × 4", textOf(act, "record_title_4"))
        assertEquals("4", textOf(act, "record_best_score_4"))
        assertEquals("4", textOf(act, "record_best_tile_4"))
        assertEquals("1", textOf(act, "record_play_count_4"))
        assertEquals("0", textOf(act, "record_clear_count_4"))
        assertEquals("0", textOf(act, "record_best_score_3"))
        assertEquals("0", textOf(act, "record_best_score_5"))

        // 기록 초기화 — 확인 후 모두 0
        clickTag(act, "btn_clear_records")
        confirmLatestDialog()
        assertEquals("0", textOf(act, "record_best_score_4"))
        assertEquals("0", textOf(act, "record_best_tile_4"))
        assertEquals("0", textOf(act, "record_play_count_4"))
        assertEquals("0", textOf(act, "record_clear_count_4"))
        assertTrue(act.statsFor(4).let { it.bestScore == 0 && it.bestTile == 0 && it.playCount == 0 && it.clearCount == 0 })
        // 초기화 뒤 새 게임 보드가 준비돼 있다
        clickTag(act, "tab_game")
        assertEquals(2, act.currentState().cells.count { it > 0 })
        assertEquals(0, act.currentState().score)
    }

    @Test
    fun recordsTab_dialogCancel_keepsRecords() {
        val act = launch()
        setGame(act, listOf(2, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0))
        act.rng = Random(5)
        assertTrue(act.move(Direction.LEFT))
        clickTag(act, "tab_records")
        clickTag(act, "btn_clear_records")
        val dialog = ShadowDialog.getLatestDialog() as AlertDialog
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).performClick()
        idle()
        assertEquals("4", textOf(act, "record_best_score_4"))
    }

    // ───────────── 보드 크기 3×3 · 4×4 · 5×5 ─────────────

    @Test
    fun boardSizes_switchAndKeepSeparateProgress() {
        val act = launch()
        setGame(act, listOf(2, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0))
        act.rng = Random(5)
        assertTrue(act.move(Direction.LEFT))
        val saved4 = act.currentState()

        clickTag(act, "tab_settings")
        assertNotNull(findTag(act.window.decorView, "settings_board_card"))
        clickTag(act, "board_3")
        assertEquals(3, act.boardSize)
        assertEquals(3, act.store.boardSize)
        assertEquals(9, act.currentState().cells.size)
        assertEquals("새 보드 크기는 새 게임(타일 2개)으로 시작", 2, act.currentState().cells.count { it > 0 })
        assertEquals(1, act.statsFor(3).playCount)

        clickTag(act, "tab_game")
        assertEquals(3, act.boardView!!.boardSize)
        assertEquals(9, act.boardView!!.cells.size)

        // 3×3 에서 한 수 두고 4×4 로 돌아가면 4×4 는 원래 진행 그대로
        setGame(act, listOf(2, 2, 0, 0, 0, 0, 0, 0, 0), score = 0)
        act.rng = Random(2)
        assertTrue(act.move(Direction.LEFT))
        assertEquals(listOf(4, 0, 0, 0, 0, 0, 0, 0, 0).subList(0, 3), act.currentState().cells.subList(0, 3))
        val saved3 = act.currentState()

        clickTag(act, "tab_settings")
        clickTag(act, "board_4")
        assertEquals(4, act.boardSize)
        assertEquals(saved4, act.currentState())
        clickTag(act, "board_5")
        assertEquals(5, act.boardSize)
        assertEquals(25, act.currentState().cells.size)
        clickTag(act, "board_3")
        assertEquals("3×3 진행 상태 유지", saved3, act.currentState())
        assertEquals("3×3 실행 취소 기록도 유지", 1, act.undoStacks[3]!!.size)

        // 5×5 진행 중 게임도 기록 탭에 현재로 표시된다
        clickTag(act, "board_5")
        clickTag(act, "tab_records")
        assertNotNull(findTag(act.window.decorView, "record_current_5"))
    }

    // ───────────── 설정: 테마 · 진동 · 소리 · 언어 ─────────────

    @Test
    fun settings_themeVibrationSoundAndLanguage() {
        val act = launch()
        clickTag(act, "tab_settings")
        assertNotNull(findTag(act.window.decorView, "settings_screen"))
        assertEquals("설정", textOf(act, "settings_title"))
        assertEquals("v1.0.2", textOf(act, "app_version"))
        assertTrue((requireTag(act, "local_only_notice") as TextView).text.contains("이 기기에만 저장"))
        assertTrue((requireTag(act, "admob_notice") as TextView).text.contains("Google AdMob"))

        // 테마
        clickTag(act, "theme_dark")
        assertEquals(Game2048Store.THEME_DARK, act.store.themeMode)
        assertEquals(AppCompatDelegate.MODE_NIGHT_YES, AppCompatDelegate.getDefaultNightMode())
        clickTag(act, "theme_light")
        assertEquals(Game2048Store.THEME_LIGHT, act.store.themeMode)
        assertEquals(AppCompatDelegate.MODE_NIGHT_NO, AppCompatDelegate.getDefaultNightMode())
        clickTag(act, "theme_system")
        assertEquals(Game2048Store.THEME_SYSTEM, act.store.themeMode)
        assertEquals(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM, AppCompatDelegate.getDefaultNightMode())

        // 진동 · 소리 스위치
        val vib = requireTag(act, "switch_vibration") as SwitchCompat
        assertTrue(vib.isChecked)
        vib.performClick()
        idle()
        assertFalse(act.store.vibration)
        assertFalse((requireTag(act, "switch_vibration") as SwitchCompat).isChecked)
        (requireTag(act, "switch_vibration") as SwitchCompat).performClick()
        idle()
        assertTrue(act.store.vibration)

        val snd = requireTag(act, "switch_sound") as SwitchCompat
        assertTrue(snd.isChecked)
        snd.performClick()
        idle()
        assertFalse(act.store.sound)
        assertFalse((requireTag(act, "switch_sound") as SwitchCompat).isChecked)

        // 진동·소리를 꺼도 게임은 정상 동작
        clickTag(act, "tab_game")
        setGame(act, listOf(2, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0))
        act.rng = Random(5)
        assertTrue(act.move(Direction.LEFT))

        // 언어 선택 다이얼로그 — 시스템 기본 + 10개 언어
        clickTag(act, "tab_settings")
        assertEquals("시스템 기본", textOf(act, "language_value"))
        clickTag(act, "btn_language")
        val dialog = ShadowDialog.getLatestDialog() as AlertDialog
        val list = dialog.listView
        assertNotNull(list)
        assertEquals(11, list.adapter.count)
        assertEquals("시스템 기본", list.adapter.getItem(0).toString())
        val labels = (0 until list.adapter.count).map { list.adapter.getItem(it).toString() }
        assertTrue(labels.containsAll(listOf("한국어", "English", "日本語", "繁體中文", "Español", "Português (Brasil)", "Deutsch", "Français", "Bahasa Indonesia", "Tiếng Việt")))
        // 일본어 선택 (인덱스 3 = "ja")
        list.performItemClick(list.getChildAt(0), 3, list.adapter.getItemId(3))
        idle()
        assertEquals("ja", act.store.languageTag)
        assertFalse(dialog.isShowing)
    }

    // ───────────── 문의하기 · 앱 정보 ─────────────

    @Test
    fun infoScreen_opensFromSettingsRow_showsContactCopyEmailAndLinks() {
        val act = launch()
        // 헤더의 i 버튼은 제거 — 문의하기·앱 정보는 설정 탭의 행에서 연다.
        assertNull("헤더 i 버튼 없음", findTag(act.window.decorView, "btn_info"))
        clickTag(act, "tab_settings")
        assertNull("설정 헤더 i 버튼 없음", findTag(act.window.decorView, "btn_info"))
        clickTag(act, "btn_info_row")
        assertNotNull(findTag(act.window.decorView, "info_screen"))
        assertEquals("문의하기 · 앱 정보", textOf(act, "info_title"))
        assertEquals("psdus", textOf(act, "info_operator"))
        assertEquals("psdus0331@gmail.com", textOf(act, "info_email"))
        assertEquals("v1.0.2", textOf(act, "app_version"))

        // 이메일 복사
        clickTag(act, "btn_email_copy")
        assertEquals("psdus0331@gmail.com", clipboardText(act))

        // 메일 보내기 → mailto 인텐트
        clickTag(act, "btn_email_open")
        val mail = shadowOf(act).nextStartedActivity
        assertNotNull("메일 인텐트", mail)
        assertEquals(Intent.ACTION_SENDTO, mail.action)
        assertEquals("mailto:psdus0331@gmail.com", mail.dataString)

        // 문의 페이지 링크 → contact.html
        clickTag(act, "btn_contact_open")
        val contact = shadowOf(act).nextStartedActivity
        assertNotNull(contact)
        assertEquals("https://jootaanim.github.io/game-2048/contact.html", contact.dataString)

        // 개인정보처리방침 링크
        clickTag(act, "btn_privacy_open")
        val privacy = shadowOf(act).nextStartedActivity
        assertNotNull(privacy)
        assertEquals("https://jootaanim.github.io/game-2048/privacy-policy.html", privacy.dataString)

        // 뒤로 버튼 → 설정 화면 복귀
        clickTag(act, "btn_info_back")
        assertNotNull(findTag(act.window.decorView, "settings_screen"))
        assertFalse(act.infoOpen)
        assertEquals("https://jootaanim.github.io/game-2048/contact.html", getStringFrom(act, R.string.contact_url))
        assertEquals("https://jootaanim.github.io/game-2048/privacy-policy.html", getStringFrom(act, R.string.privacy_policy_url))
    }

    private fun getStringFrom(act: MainActivity, id: Int): String = act.getString(id)

    @Test
    fun infoScreen_onlyOpensFromSettingsRow_andNoInfoButtonInAnyHeader() {
        val act = launch()
        // 모든 탭 헤더에 i 버튼이 없다
        for (tabTag in listOf("tab_game", "tab_records", "tab_settings")) {
            clickTag(act, tabTag)
            assertNull("$tabTag: 헤더 i 버튼 없음", findTag(act.window.decorView, "btn_info"))
            val header = requireTag(act, "header_row") as ViewGroup
            val headerTexts = ArrayList<String>()
            collectTexts(header, headerTexts)
            assertFalse("$tabTag: 헤더에 i 라벨 없음", headerTexts.contains("i"))
            // 헤더에는 제목만 있고 클릭 가능한 버튼(i·문의 등)이 없다
            assertEquals("$tabTag: 헤더 자식은 제목 하나", 1, header.childCount)
            assertFalse("$tabTag: 헤더 버튼 없음", header.getChildAt(0).isClickable)
            assertFalse("$tabTag: 헤더에 문의 버튼 없음", headerTexts.any { it.contains("문의") })
        }
        // 설정 탭의 문의하기 행으로 열고, 하드웨어 뒤로가기로 닫는다
        clickTag(act, "tab_settings")
        clickTag(act, "btn_info_row")
        assertNotNull(findTag(act.window.decorView, "info_screen"))
        act.onBackPressedDispatcher.onBackPressed()
        idle()
        assertFalse(act.infoOpen)
        assertNotNull("returns to settings", findTag(act.window.decorView, "settings_screen"))
        // 설정의 문의하기·개인정보처리방침 행
        clickTag(act, "btn_info_row")
        assertNotNull(findTag(act.window.decorView, "info_screen"))
        clickTag(act, "btn_info_back")
        clickTag(act, "btn_privacy_row")
        val started = shadowOf(act).nextStartedActivity
        assertNotNull(started)
        assertEquals("https://jootaanim.github.io/game-2048/privacy-policy.html", started.dataString)
        clickTag(act, "btn_contact_row")
        val contact = shadowOf(act).nextStartedActivity
        assertNotNull(contact)
        assertEquals("https://jootaanim.github.io/game-2048/contact.html", contact.dataString)
    }

    // ───────────── 자동 저장 · 이어하기 ─────────────

    @Test
    fun autoSave_restoresBoardScoreUndoAndBoardSizeAfterRelaunch() {
        val controller1 = Robolectric.buildActivity(MainActivity::class.java).setup()
        idle()
        val act1 = controller1.get()
        setGame(act1, listOf(2, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0))
        act1.rng = Random(5)
        assertTrue(act1.move(Direction.LEFT))
        val saved = act1.currentState()
        assertEquals(4, saved.score)
        controller1.pause().stop().destroy()
        idle()

        val act2 = launch()
        assertEquals("앱을 다시 열면 진행 중이던 게임이 이어서", saved, act2.currentState())
        assertEquals("4", textOf(act2, "score_value"))
        assertEquals("4", textOf(act2, "best_value"))
        assertEquals("되돌리기 1", textOf(act2, "btn_undo"))
        // 실행 취소 기록도 함께 살아 있다
        assertTrue(act2.undo())
        assertEquals(0, act2.currentState().score)

        // 보드 크기 선택도 저장된다
        clickTag(act2, "tab_settings")
        clickTag(act2, "board_5")
        val act3 = launch()
        assertEquals(5, act3.boardSize)
        assertEquals(25, act3.currentState().cells.size)
    }

    @Test
    fun saveInstanceState_keepsTabAndInfoState() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        idle()
        val act = controller.get()
        clickTag(act, "tab_settings")
        val out = android.os.Bundle()
        controller.saveInstanceState(out)
        controller.pause().stop().destroy()

        val controller2 = Robolectric.buildActivity(MainActivity::class.java).setup(out)
        idle()
        val act2 = controller2.get()
        assertEquals(MainActivity.TAB_SETTINGS, act2.tab)
        assertNotNull(findTag(act2.window.decorView, "settings_screen"))
    }

    // ───────────── 광고 배너 3단 비겹침 ─────────────

    @Test
    fun layout_threeTier_bannerNeverCoversContentOrTabBar() {
        val act = launch()
        layoutAt(act)
        val root = requireTag(act, "root_column") as LinearLayout
        val pageHost = requireTag(act, "page_host")
        val bannerSlot = requireTag(act, "banner_slot")
        val tabBar = requireTag(act, "tab_bar")
        val density = act.resources.displayMetrics.density

        // 세로 3단: [본문(weight=1)] / [배너 슬롯] / [하단 탭바]
        assertEquals(3, root.childCount)
        assertEquals("page_host", root.getChildAt(0).tag)
        assertEquals("banner_slot", root.getChildAt(1).tag)
        assertEquals("tab_bar", root.getChildAt(2).tag)
        assertEquals(View.GONE, bannerSlot.visibility)

        val page0 = boundsIn(root, pageHost)
        val tab0 = boundsIn(root, tabBar)
        val slot0 = boundsIn(root, bannerSlot)
        assertEquals(0, slot0.height())
        assertTrue("본문이 탭바 위에서 끝난다", page0.bottom <= tab0.top)
        assertTrue("본문이 남는 높이 전부 차지", page0.height() > 1920 - tab0.height() - 80)
        assertTrue(tab0.bottom >= 1920 - 40 * density.toInt())
        assertTrue("보드가 본문 안에 있다", boundsIn(root, requireTag(act, "board_view")).bottom <= page0.bottom)

        // 배너가 떴을 때(모의 60dp 배너) → 슬롯이 전용 줄을 차지하고 본문만 그만큼 줄어든다
        val bannerH = (60 * density).toInt()
        act.bannerAdContainer.addView(View(act), FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, bannerH))
        bannerSlot.visibility = View.VISIBLE
        layoutAt(act)

        val page1 = boundsIn(root, pageHost)
        val tab1 = boundsIn(root, tabBar)
        val slot1 = boundsIn(root, bannerSlot)
        assertTrue("배너 슬롯이 실제로 높이를 가진다", slot1.height() >= bannerH)
        assertTrue("본문이 배너 위에서 끝난다", page1.bottom <= slot1.top)
        assertTrue("배너가 탭바를 가리지 않는다", slot1.bottom <= tab1.top)
        assertEquals("탭바는 배너 유무와 무관하게 하단 고정", tab0.top.toDouble(), tab1.top.toDouble(), 1.0)
        assertEquals("본문이 슬롯 높이만큼 정확히 줄어든다", (page0.height() - slot1.height()).toDouble(), page1.height().toDouble(), 2.0)
        // '새 게임' 버튼은 스크롤 본문 안에 있어 배너 슬롯에 가려지지 않는다
        val scroll = requireTag(act, "page_scroll")
        assertTrue("스크롤 본문이 배너 위에서 끝난다", boundsIn(root, scroll).bottom <= slot1.top)
        assertTrue(
            "보드·버튼은 본문 안에 있다",
            boundsIn(root, requireTag(act, "board_frame")).bottom <= boundsIn(root, scroll).bottom
        )
        assertNull(act.bannerAdView)

        // 배너가 다시 닫히면(GONE) 원래대로
        bannerSlot.visibility = View.GONE
        layoutAt(act)
        assertEquals(page0.height(), boundsIn(root, pageHost).height())

        // 다른 탭(기록·설정)에서도 같은 3단 구조가 유지된다
        clickTag(act, "tab_records")
        layoutAt(act)
        assertTrue(boundsIn(root, pageHost).bottom <= boundsIn(root, tabBar).top)
        assertTrue(boundsIn(root, requireTag(act, "record_card_4")).bottom <= boundsIn(root, pageHost).bottom)
        clickTag(act, "tab_settings")
        layoutAt(act)
        assertTrue(boundsIn(root, pageHost).bottom <= boundsIn(root, tabBar).top)
        clickTag(act, "btn_info_row")
        layoutAt(act)
        assertTrue(boundsIn(root, pageHost).bottom <= boundsIn(root, tabBar).top)
    }
}
