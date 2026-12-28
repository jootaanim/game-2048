package com.jootaanim.game2048

import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView

// ───────────────────────── 공통 헤더 ─────────────────────────

/** 화면 맨 위 제목 줄 — 오른쪽 i 버튼으로 어디서나 ‘문의하기 · 앱 정보’를 연다. */
internal fun MainActivity.buildHeader(title: String, titleTag: String, showBack: Boolean = false): View {
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        tag = "header_row"
    }
    if (showBack) {
        val back = TextView(this).apply {
            text = "←"
            gravity = Gravity.CENTER
            setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 19f)
            setTextColor(col(R.color.text_primary))
            typeface = boldTypeface()
            includeFontPadding = false
            background = rippleBg(col(R.color.fill), 18f)
            tag = "btn_info_back"
            contentDescription = getString(R.string.back_desc)
            isClickable = true
            isFocusable = true
            setOnClickListener { closeInfo() }
        }
        row.addView(back, LinearLayout.LayoutParams(dp(36f), dp(36f)).apply { rightMargin = dp(8f) })
    }
    val tv = styledText(title, 19f, col(R.color.text_primary), bold = true).apply {
        tag = titleTag
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
    }
    row.addView(tv, LinearLayout.LayoutParams(0, dp(36f), 1f).apply { gravity = Gravity.CENTER_VERTICAL })
    if (!showBack) {
        val info = TextView(this).apply {
            text = "i"
            gravity = Gravity.CENTER
            setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 14f)
            setTextColor(col(R.color.text_secondary))
            typeface = boldTypeface()
            includeFontPadding = false
            background = rippleBg(col(R.color.card), 18f, strokeWidthDp = 1f, strokeColor = col(R.color.card_stroke))
            tag = "btn_info"
            contentDescription = getString(R.string.btn_info_desc)
            isClickable = true
            isFocusable = true
            setOnClickListener { openInfo() }
        }
        row.addView(info, LinearLayout.LayoutParams(dp(36f), dp(36f)).apply { leftMargin = dp(8f) })
    }
    return row
}

// ───────────────────────── 게임 화면 ─────────────────────────

internal fun MainActivity.buildGameScreen(): View {
    val state = currentState()
    val col = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        tag = "game_screen"
        setPadding(dp(16f), dp(14f), dp(16f), dp(8f))
    }
    col.addView(buildHeader(getString(R.string.app_name), "game_title"), matchWrap())
    col.addView(
        styledText(getString(R.string.game_subtitle), 12.5f, col(R.color.text_secondary)).apply {
            tag = "game_subtitle"
            setPadding(dp(2f), dp(2f), 0, 0)
        },
        matchWrap(),
    )

    // 점수 · 최고 점수
    val scoreRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        tag = "score_row"
    }
    scoreRow.addView(
        scoreCard(getString(R.string.score_label), state.score.toString(), "score_value", false),
        LinearLayout.LayoutParams(0, WRAP, 1f).apply { rightMargin = dp(8f) },
    )
    val stats = statsFor(state.size)
    scoreRow.addView(
        scoreCard(getString(R.string.best_label), stats.bestScore.toString(), "best_value", true),
        LinearLayout.LayoutParams(0, WRAP, 1f),
    )
    col.addView(scoreRow, matchWrap().apply { topMargin = dp(8f) })

    // 2048 달성 축하 카드 또는 게임 오버 카드
    if (state.showWinCard) {
        col.addView(buildWinCard(state), matchWrap().apply { topMargin = dp(10f) })
    } else if (state.isGameOver) {
        col.addView(buildGameOverCard(state), matchWrap().apply { topMargin = dp(10f) })
    }

    // 보드
    val board = BoardView(this).apply {
        tag = "board_view"
        boardSize = state.size
        cells = state.cells
        mergedCells = pendingMergedCells
        newCell = pendingNewCell
        animProgress = if (pendingAnimate && !isTestEnvironment()) 0f else 1f
        inputEnabled = !state.showWinCard && !state.isGameOver
        swipeThresholdDp = 24f
        onSwipe = { dir -> move(dir) }
    }
    boardView = board
    val boardFrame = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = cardBackground(24f)
        setPadding(dp(6f), dp(6f), dp(6f), dp(6f))
        tag = "board_frame"
    }
    boardFrame.addView(board, matchWrap())
    col.addView(boardFrame, matchWrap().apply { topMargin = dp(10f) })
    if (pendingAnimate) startPopAnimation(board)

    // 되돌리기 · 새 게임
    val remaining = undoRemaining()
    val controls = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        tag = "game_controls"
    }
    val undoText = if (remaining > 0) getString(R.string.undo_with_count, remaining) else getString(R.string.btn_undo)
    val undoBtn = pillButton(
        text = undoText,
        textColor = col(if (remaining > 0) R.color.accent_deep else R.color.text_faint),
        bg = col(if (remaining > 0) R.color.accent_soft else R.color.fill),
        strokeColor = if (remaining > 0) col(R.color.accent_border) else 0,
        tag = "btn_undo",
        heightDp = 48f,
        radiusDp = 14f,
        sizeSp = 15f,
    ).apply { setOnClickListener { undo() } }
    val newBtn = pillButton(
        text = getString(R.string.btn_new_game),
        textColor = col(R.color.white),
        bg = col(R.color.accent),
        tag = "btn_new_game",
        heightDp = 48f,
        radiusDp = 14f,
        sizeSp = 15f,
    ).apply { setOnClickListener { onNewGameClicked() } }
    controls.addView(undoBtn, LinearLayout.LayoutParams(0, dp(48f), 1f).apply { rightMargin = dp(8f) })
    controls.addView(newBtn, LinearLayout.LayoutParams(0, dp(48f), 1f))
    col.addView(controls, matchWrap().apply { topMargin = dp(10f) })

    col.addView(
        styledText(getString(R.string.game_goal), 11.5f, col(R.color.text_muted)).apply {
            tag = "game_goal"
            gravity = Gravity.CENTER
            setPadding(0, dp(8f), 0, 0)
        },
        matchWrap(),
    )
    return col
}

private fun MainActivity.scoreCard(label: String, value: String, valueTag: String, highlight: Boolean): View {
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_VERTICAL
        background = if (highlight) {
            rounded(col(R.color.accent_soft), 18f, 1f, col(R.color.accent_border))
        } else {
            cardBackground(18f)
        }
        setPadding(dp(14f), dp(10f), dp(14f), dp(10f))
        tag = if (highlight) "best_card" else "score_card"
    }
    card.addView(
        styledText(label, 11.5f, col(if (highlight) R.color.accent_deep else R.color.text_secondary), medium = true),
    )
    card.addView(
        styledText(value, 24f, col(R.color.text_primary), bold = true).apply {
            tag = valueTag
            setPadding(0, dp(2f), 0, 0)
            maxLines = 1
        },
        matchWrap(),
    )
    return card
}

private fun MainActivity.buildWinCard(state: GameState): View {
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = rounded(col(R.color.amber_soft), 20f, 1.5f, col(R.color.amber_border))
        setPadding(dp(16f), dp(14f), dp(16f), dp(14f))
        tag = "win_card"
    }
    card.addView(
        styledText(getString(R.string.win_title), 17f, col(R.color.amber_text), bold = true).apply {
            tag = "win_title"
        },
    )
    card.addView(
        styledText(getString(R.string.win_msg, state.score), 12.5f, col(R.color.amber_text)).apply {
            tag = "win_msg"
            setPadding(0, dp(4f), 0, 0)
            setLineSpacing(0f, 1.2f)
        },
        matchWrap(),
    )
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        setPadding(0, dp(12f), 0, 0)
    }
    val cont = pillButton(
        text = getString(R.string.btn_continue),
        textColor = col(R.color.white),
        bg = col(R.color.accent),
        tag = "btn_continue",
        heightDp = 42f,
        radiusDp = 13f,
        sizeSp = 14f,
    ).apply { setOnClickListener { continueAfterWin() } }
    val again = pillButton(
        text = getString(R.string.btn_new_game),
        textColor = col(R.color.amber_text),
        bg = col(R.color.card),
        strokeColor = col(R.color.amber_border),
        tag = "btn_new_game_win",
        heightDp = 42f,
        radiusDp = 13f,
        sizeSp = 14f,
    ).apply { setOnClickListener { startNewGame(boardSize) } }
    row.addView(cont, LinearLayout.LayoutParams(0, dp(42f), 1f).apply { rightMargin = dp(8f) })
    row.addView(again, LinearLayout.LayoutParams(0, dp(42f), 1f))
    card.addView(row, matchWrap())
    return card
}

private fun MainActivity.buildGameOverCard(state: GameState): View {
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = rounded(col(R.color.fill), 20f, 1f, col(R.color.card_stroke))
        setPadding(dp(16f), dp(14f), dp(16f), dp(14f))
        tag = "game_over_card"
    }
    card.addView(
        styledText(getString(R.string.gameover_title), 17f, col(R.color.text_primary), bold = true).apply {
            tag = "gameover_title"
        },
    )
    card.addView(
        styledText(getString(R.string.gameover_msg, state.score), 12.5f, col(R.color.text_secondary)).apply {
            tag = "gameover_msg"
            setPadding(0, dp(4f), 0, 0)
            setLineSpacing(0f, 1.2f)
        },
        matchWrap(),
    )
    val again = pillButton(
        text = getString(R.string.btn_new_game),
        textColor = col(R.color.white),
        bg = col(R.color.accent),
        tag = "btn_restart",
        heightDp = 42f,
        radiusDp = 13f,
        sizeSp = 14f,
    ).apply { setOnClickListener { startNewGame(boardSize) } }
    card.addView(again, matchWrap().apply { topMargin = dp(12f) })
    return card
}

private val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT
