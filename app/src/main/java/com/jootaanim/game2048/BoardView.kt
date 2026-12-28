package com.jootaanim.game2048

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import kotlin.math.abs

/**
 * 2048 보드 — 둥근 타일과 숫자를 직접 그리고, 스와이프 제스처를 방향으로 바꿔 알린다.
 * 합쳐진 타일은 살짝 커졌다 돌아오고, 새 타일은 작게 나타나는 애니메이션을 지원한다.
 */
class BoardView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : View(context, attrs) {

    var boardSize: Int = 4
        set(value) {
            if (field != value) {
                field = value
                updateContentDescription()
                invalidate()
            }
        }

    var cells: List<Int> = emptyList()
        set(value) {
            if (field != value) {
                field = value
                updateContentDescription()
                invalidate()
            }
        }

    /** 방금 합쳐져 새로 만들어진 타일의 셀 인덱스 — 살짝 커졌다 돌아오는 애니메이션. */
    var mergedCells: Set<Int> = emptySet()

    /** 방금 새로 놓인 타일의 셀 인덱스 — 작게 나타나는 애니메이션. */
    var newCell: Int = -1

    /** 0(애니메이션 시작) → 1(끝). 1이면 타일을 원래 크기로 그린다. */
    var animProgress: Float = 1f
        set(value) {
            field = value.coerceIn(0f, 1f)
            invalidate()
        }

    /** 스와이프 방향을 받을 리스너. */
    var onSwipe: ((Direction) -> Unit)? = null

    /** 게임 오버·승리 카드가 떠 있을 때는 입력을 막는다. */
    var inputEnabled: Boolean = true

    /** 스와이프로 인정할 최소 이동 거리(dp). */
    var swipeThresholdDp: Float = 24f

    private val density = resources.displayMetrics.density
    private val boardRect = RectF()
    private val tileRect = RectF()

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif", Typeface.BOLD)
    }

    private var downX = 0f
    private var downY = 0f
    private var tracking = false

    init {
        isClickable = true
        isFocusable = true
        contentDescription = ""
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val w = MeasureSpec.getSize(widthMeasureSpec)
        val hMode = MeasureSpec.getMode(heightMeasureSpec)
        val hSize = MeasureSpec.getSize(heightMeasureSpec)
        val side = if (hMode == MeasureSpec.EXACTLY && hSize < w) hSize else w
        setMeasuredDimension(side, side)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val n = boardSize
        if (n <= 0) return
        val w = width.toFloat()
        val h = height.toFloat()
        val side = minOf(w, h)
        val left = (w - side) / 2f
        val top = (h - side) / 2f

        // 보드 바탕
        boardRect.set(left, top, left + side, top + side)
        fillPaint.color = context.col(R.color.board_bg)
        canvas.drawRoundRect(boardRect, dp(18f).toFloat(), dp(18f).toFloat(), fillPaint)

        val pad = side * 0.028f
        val gap = side * 0.022f
        val cell = (side - pad * 2 - gap * (n - 1)) / n
        val radius = cell * 0.16f

        for (i in 0 until n * n) {
            val r = i / n
            val c = i % n
            val x = left + pad + c * (cell + gap)
            val y = top + pad + r * (cell + gap)
            val v = cells.getOrElse(i) { 0 }
            if (v <= 0) {
                tileRect.set(x, y, x + cell, y + cell)
                fillPaint.color = context.col(R.color.board_cell)
                canvas.drawRoundRect(tileRect, radius, radius, fillPaint)
                continue
            }
            var scale = 1f
            if (i in mergedCells) scale = 1f + 0.16f * (1f - animProgress)
            if (i == newCell) scale = 0.72f + 0.28f * animProgress
            val cx = x + cell / 2f
            val cy = y + cell / 2f
            val half = cell / 2f * scale
            tileRect.set(cx - half, cy - half, cx + half, cy + half)

            val colors = tileColors(v)
            fillPaint.color = context.col(colors.first)
            canvas.drawRoundRect(tileRect, radius * scale, radius * scale, fillPaint)

            textPaint.color = context.col(colors.second)
            textPaint.textSize = tileTextSize(cell, v.toString().length)
            val fm = textPaint.fontMetrics
            val baseline = cy - (fm.ascent + fm.descent) / 2f
            canvas.drawText(v.toString(), cx, baseline, textPaint)
        }
    }

    private fun tileTextSize(cell: Float, digits: Int): Float = when {
        digits <= 2 -> cell * 0.46f
        digits == 3 -> cell * 0.38f
        digits == 4 -> cell * 0.30f
        else -> cell * 0.24f
    }

    private fun dp(v: Float): Int = (v * density + 0.5f).toInt()

    private fun updateContentDescription() {
        val n = boardSize
        val summary = (0 until n).joinToString(" | ") { r ->
            (0 until n).joinToString(",") { c -> cells.getOrElse(r * n + c) { 0 }.toString() }
        }
        contentDescription = "${n}x$n: $summary"
    }

    /** 테스트용 보드 읽기: 셀 값 목록. */
    fun snapshot(): List<Int> = cells.toList()

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!inputEnabled) return false
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = event.x
                downY = event.y
                tracking = true
                return true
            }
            MotionEvent.ACTION_UP -> {
                if (!tracking) return false
                tracking = false
                val dx = event.x - downX
                val dy = event.y - downY
                val threshold = swipeThresholdDp * density
                if (maxOf(abs(dx), abs(dy)) >= threshold) {
                    val dir = if (abs(dx) > abs(dy)) {
                        if (dx > 0) Direction.RIGHT else Direction.LEFT
                    } else {
                        if (dy > 0) Direction.DOWN else Direction.UP
                    }
                    performClick()
                    onSwipe?.invoke(dir)
                }
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                tracking = false
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }
}
