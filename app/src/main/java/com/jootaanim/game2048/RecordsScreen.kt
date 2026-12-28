package com.jootaanim.game2048

import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView

/** 기록 화면에 보여 줄 보드 크기 순서 — 기본 4×4 를 맨 위에 둔다. */
private val RECORD_ORDER = listOf(4, 3, 5)

/** ‘기록’ 화면 — 보드 크기별 최고 점수·최고 타일·플레이 횟수·2048 클리어. */
internal fun MainActivity.buildRecordsScreen(): View {
    val col = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        tag = "records_screen"
        setPadding(dp(16f), dp(14f), dp(16f), dp(24f))
    }
    col.addView(buildHeader(getString(R.string.tab_records), "records_title"), matchWrap())
    col.addView(
        styledText(getString(R.string.records_subtitle), 12.5f, col(R.color.text_secondary)).apply {
            tag = "records_subtitle"
            setPadding(dp(2f), dp(2f), 0, 0)
        },
        matchWrap(),
    )

    for ((i, size) in RECORD_ORDER.withIndex()) {
        col.addView(
            buildRecordCard(size),
            matchWrap().apply { topMargin = if (i == 0) dp(8f) else dp(8f) },
        )
    }

    val clear = pillButton(
        text = getString(R.string.btn_clear_records),
        textColor = col(R.color.danger),
        bg = col(R.color.card),
        strokeColor = col(R.color.card_stroke),
        tag = "btn_clear_records",
        heightDp = 46f,
        radiusDp = 14f,
        sizeSp = 14f,
    ).apply { setOnClickListener { confirmClearRecords() } }
    col.addView(clear, matchWrap().apply { topMargin = dp(14f) })

    col.addView(
        styledText(getString(R.string.records_footnote), 11.5f, col(R.color.text_muted)).apply {
            tag = "records_footnote"
            gravity = Gravity.CENTER
            setPadding(0, dp(10f), 0, 0)
            setLineSpacing(0f, 1.2f)
        },
        matchWrap(),
    )
    return col
}

private fun MainActivity.buildRecordCard(size: Int): View {
    val s = statsFor(size)
    val isCurrent = size == boardSize
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = cardBackground(22f)
        setPadding(dp(16f), dp(12f), dp(16f), dp(12f))
        tag = "record_card_$size"
    }

    // 제목 줄 — "4 × 4" + 현재 보드 표시
    val titleRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    titleRow.addView(
        styledText(getString(R.string.board_size_format, size, size), 16f, col(R.color.text_primary), bold = true).apply {
            tag = "record_title_$size"
        },
        LinearLayout.LayoutParams(0, WRAP, 1f),
    )
    if (isCurrent) {
        titleRow.addView(
            pillButton(
                text = getString(R.string.current_chip),
                textColor = col(R.color.accent_deep),
                bg = col(R.color.accent_soft),
                strokeColor = col(R.color.accent_border),
                tag = "record_current_$size",
                heightDp = 24f,
                radiusDp = 8f,
                sizeSp = 11f,
                hPadDp = 9f,
            ),
        )
    }
    card.addView(titleRow, matchWrap())

    // 최고 점수
    card.addView(
        styledText(getString(R.string.stat_best_score), 11.5f, col(R.color.text_secondary), medium = true).apply {
            setPadding(0, dp(6f), 0, 0)
        },
    )
    card.addView(
        styledText(s.bestScore.toString(), 26f, col(R.color.accent), bold = true).apply {
            tag = "record_best_score_$size"
            setPadding(0, dp(2f), 0, 0)
        },
        matchWrap(),
    )

    card.addView(
        View(this).apply { setBackgroundColor(col(R.color.divider)) },
        LinearLayout.LayoutParams(MATCH, dp(1f)).apply { topMargin = dp(8f); bottomMargin = dp(8f) },
    )

    // 최고 타일 · 플레이 횟수 · 2048 클리어
    val statsRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        tag = "record_stats_row_$size"
    }
    statsRow.addView(statCell(s.bestTile.toString(), getString(R.string.stat_best_tile), "record_best_tile_$size"), weight1())
    statsRow.addView(statCell(s.playCount.toString(), getString(R.string.stat_play_count), "record_play_count_$size"), weight1())
    statsRow.addView(statCell(s.clearCount.toString(), getString(R.string.stat_clear_count), "record_clear_count_$size"), weight1())
    card.addView(statsRow, matchWrap())
    return card
}

private fun MainActivity.statCell(value: String, label: String, valueTag: String): View {
    val cell = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
    }
    cell.addView(
        styledText(value, 17f, col(R.color.text_primary), bold = true).apply {
            tag = valueTag
            gravity = Gravity.CENTER
        },
    )
    cell.addView(
        styledText(label, 11f, col(R.color.text_muted)).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(3f), 0, 0)
            maxLines = 1
        },
    )
    return cell
}

private fun weight1(): LinearLayout.LayoutParams = LinearLayout.LayoutParams(0, WRAP, 1f)

private val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT
private val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
