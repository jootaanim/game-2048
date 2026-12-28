package com.jootaanim.game2048

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

/** 보드 크기별 누적 기록. */
data class SizeStats(
    val bestScore: Int = 0,
    val bestTile: Int = 0,
    val playCount: Int = 0,
    val clearCount: Int = 0,
)

/**
 * 게임 진행 상태(보드 크기별)·실행 취소 기록·누적 기록·설정을
 * 기기 안 SharedPreferences 에만 저장한다. 외부 서버로 보내지 않는다.
 */
class Game2048Store(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    // ── 설정 ──

    var languageTag: String
        get() = prefs.getString(KEY_LANGUAGE, "") ?: ""
        set(value) {
            val e = prefs.edit()
            if (value.isEmpty()) e.remove(KEY_LANGUAGE) else e.putString(KEY_LANGUAGE, value)
            e.commit()
        }

    var themeMode: String
        get() = prefs.getString(KEY_THEME, THEME_SYSTEM)
            ?.takeIf { it == THEME_SYSTEM || it == THEME_LIGHT || it == THEME_DARK } ?: THEME_SYSTEM
        set(value) {
            prefs.edit().putString(KEY_THEME, value).commit()
        }

    var boardSize: Int
        get() = prefs.getInt(KEY_BOARD_SIZE, DEFAULT_SIZE).takeIf { it in SIZE_OPTIONS } ?: DEFAULT_SIZE
        set(value) {
            prefs.edit().putInt(KEY_BOARD_SIZE, if (value in SIZE_OPTIONS) value else DEFAULT_SIZE).commit()
        }

    var vibration: Boolean
        get() = prefs.getBoolean(KEY_VIBRATION, true)
        set(value) {
            prefs.edit().putBoolean(KEY_VIBRATION, value).commit()
        }

    var sound: Boolean
        get() = prefs.getBoolean(KEY_SOUND, true)
        set(value) {
            prefs.edit().putBoolean(KEY_SOUND, value).commit()
        }

    // ── 진행 중인 게임 + 실행 취소 기록 ──

    fun loadGames(): Map<Int, GameState> {
        val raw = prefs.getString(KEY_STATES, "") ?: ""
        if (raw.isBlank()) return emptyMap()
        val out = LinkedHashMap<Int, GameState>()
        try {
            val root = JSONObject(raw)
            for (size in SIZE_OPTIONS) {
                val o = root.optJSONObject(size.toString()) ?: continue
                val cur = o.optJSONObject("current") ?: continue
                val st = parseState(cur, size) ?: continue
                out[size] = st
            }
        } catch (_: Throwable) {
            return emptyMap()
        }
        return out
    }

    fun loadUndo(): Map<Int, List<GameState>> {
        val raw = prefs.getString(KEY_STATES, "") ?: ""
        if (raw.isBlank()) return emptyMap()
        val out = LinkedHashMap<Int, List<GameState>>()
        try {
            val root = JSONObject(raw)
            for (size in SIZE_OPTIONS) {
                val o = root.optJSONObject(size.toString()) ?: continue
                val arr = o.optJSONArray("undo") ?: continue
                val list = ArrayList<GameState>(arr.length())
                for (i in 0 until arr.length()) {
                    val so = arr.optJSONObject(i) ?: continue
                    parseState(so, size)?.let { list.add(it) }
                }
                out[size] = list
            }
        } catch (_: Throwable) {
            return emptyMap()
        }
        return out
    }

    fun saveGames(games: Map<Int, GameState>, undo: Map<Int, List<GameState>>) {
        val root = JSONObject()
        for (size in SIZE_OPTIONS) {
            val st = games[size] ?: continue
            val o = JSONObject()
            o.put("current", stateToJson(st))
            val arr = JSONArray()
            for (u in (undo[size] ?: emptyList()).takeLast(MAX_UNDO)) arr.put(stateToJson(u))
            o.put("undo", arr)
            root.put(size.toString(), o)
        }
        prefs.edit().putString(KEY_STATES, root.toString()).commit()
    }

    /** 진행 중인 게임과 실행 취소 기록만 지운다(누적 기록·설정은 유지). */
    fun clearSaves() {
        prefs.edit().remove(KEY_STATES).commit()
    }

    // ── 보드 크기별 누적 기록 ──

    fun loadStats(): Map<Int, SizeStats> {
        val raw = prefs.getString(KEY_STATS, "") ?: ""
        val out = LinkedHashMap<Int, SizeStats>()
        for (size in SIZE_OPTIONS) out[size] = SizeStats()
        if (raw.isBlank()) return out
        try {
            val root = JSONObject(raw)
            for (size in SIZE_OPTIONS) {
                val o = root.optJSONObject(size.toString()) ?: continue
                out[size] = SizeStats(
                    bestScore = o.optInt("bestScore", 0).coerceAtLeast(0),
                    bestTile = o.optInt("bestTile", 0).coerceAtLeast(0),
                    playCount = o.optInt("playCount", 0).coerceAtLeast(0),
                    clearCount = o.optInt("clearCount", 0).coerceAtLeast(0),
                )
            }
        } catch (_: Throwable) {
            for (size in SIZE_OPTIONS) out[size] = SizeStats()
        }
        return out
    }

    fun saveStats(stats: Map<Int, SizeStats>) {
        val root = JSONObject()
        for (size in SIZE_OPTIONS) {
            val s = stats[size] ?: continue
            val o = JSONObject()
            o.put("bestScore", s.bestScore)
            o.put("bestTile", s.bestTile)
            o.put("playCount", s.playCount)
            o.put("clearCount", s.clearCount)
            root.put(size.toString(), o)
        }
        prefs.edit().putString(KEY_STATS, root.toString()).commit()
    }

    fun clearStats() {
        prefs.edit().remove(KEY_STATS).commit()
    }

    fun clearAll() {
        prefs.edit().clear().commit()
    }

    companion object {
        const val PREFS_NAME = "game_2048_prefs"
        const val KEY_LANGUAGE = "language"
        const val KEY_THEME = "theme"
        const val KEY_BOARD_SIZE = "board_size"
        const val KEY_VIBRATION = "vibration"
        const val KEY_SOUND = "sound"
        const val KEY_STATES = "states_json"
        const val KEY_STATS = "stats_json"

        const val THEME_SYSTEM = "system"
        const val THEME_LIGHT = "light"
        const val THEME_DARK = "dark"

        val SIZE_OPTIONS = listOf(3, 4, 5)
        const val DEFAULT_SIZE = 4
        const val MAX_UNDO = 10

        fun stateToJson(st: GameState): JSONObject = JSONObject().apply {
            put("cells", JSONArray(st.cells))
            put("score", st.score)
            put("won2048", st.won2048)
            put("keepPlaying", st.keepPlaying)
            put("moves", st.moves)
        }

        fun parseState(o: JSONObject, size: Int): GameState? {
            val arr = o.optJSONArray("cells") ?: return null
            if (arr.length() != size * size) return null
            val cells = ArrayList<Int>(arr.length())
            for (i in 0 until arr.length()) {
                val v = arr.optInt(i, 0)
                cells.add(if (v < 0) 0 else v)
            }
            return GameState(
                size = size,
                cells = cells,
                score = o.optInt("score", 0).coerceAtLeast(0),
                won2048 = o.optBoolean("won2048", false),
                keepPlaying = o.optBoolean("keepPlaying", false),
                moves = o.optInt("moves", 0).coerceAtLeast(0),
            )
        }
    }
}
