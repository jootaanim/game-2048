package com.jootaanim.game2048

import android.animation.ValueAnimator
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.media.AudioManager
import android.media.ToneGenerator
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.browser.customtabs.CustomTabsIntent
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import java.util.Locale
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    internal lateinit var store: Game2048Store

    /** 0 게임 · 1 기록 · 2 설정 */
    internal var tab: Int = TAB_GAME

    /** 문의하기 · 앱 정보 화면이 열려 있는지 */
    internal var infoOpen: Boolean = false

    /** 지금 고른 보드 크기(3·4·5). 보드 크기별로 진행 중인 게임을 따로 이어서 한다. */
    internal var boardSize: Int = Game2048Store.DEFAULT_SIZE

    /** 보드 크기별 진행 중인 게임. */
    internal val games = LinkedHashMap<Int, GameState>()

    /** 보드 크기별 실행 취소 기록(최대 10회). */
    internal val undoStacks = LinkedHashMap<Int, MutableList<GameState>>()

    /** 보드 크기별 누적 기록. */
    internal val stats = LinkedHashMap<Int, SizeStats>()

    /** 새 타일·점수 난수(테스트에서는 씨앗을 고정한다). */
    internal var rng: Random = Random.Default

    // 방금 한 수의 시각 피드백(합쳐진 타일·새 타일)
    internal var pendingMergedCells: Set<Int> = emptySet()
    internal var pendingNewCell: Int = -1
    internal var pendingAnimate: Boolean = false

    internal lateinit var root: LinearLayout
    internal lateinit var pageHost: FrameLayout
    internal lateinit var bannerSlot: FrameLayout
    internal lateinit var bannerAdContainer: FrameLayout
    internal lateinit var tabBar: LinearLayout
    internal var bannerAdView: AdView? = null
    internal val tabViews = ArrayList<TextView>()

    // 인앱 결제: 광고 제거 (remove_ads, 1회성 영구 · v1.0.1)
    internal lateinit var billing: BillingManager
    internal var adsRemoved = false
    internal var removeAdsCard: LinearLayout? = null
    internal var removeAdsBadge: TextView? = null
    internal var removeAdsSub: TextView? = null
    internal var removeAdsPriceBtn: TextView? = null
    internal var removeAdsRestoreBtn: TextView? = null
    internal var removeAdsPlayNote: TextView? = null
    internal var removeAdsStatus: TextView? = null
    internal var pageScroll: ScrollView? = null
    internal var boardView: BoardView? = null
    private var resetScrollNext: Boolean = false

    private var toneGenerator: ToneGenerator? = null

    private val backCallback = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() {
            when {
                infoOpen -> closeInfo()
                tab != TAB_GAME -> selectTab(TAB_GAME)
                else -> {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        }
    }

    /** 앱 언어 설정을 attachBaseContext 단계에서 바로 적용한다. */
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(wrapLanguage(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // 저장된 테마 설정을 화면을 만들기 전에 적용한다.
        applySavedTheme()
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        store = Game2048Store(this)
        adsRemoved = AdFreeStore.isAdFree(this)
        billing = BillingManager(this, object : BillingManager.Listener {
            override fun onBillingStateChanged(state: BillingManager.State) {
                this@MainActivity.onBillingStateChanged(state)
            }
        })
        boardSize = store.boardSize
        for ((k, v) in store.loadStats()) stats[k] = v
        for (size in Game2048Store.SIZE_OPTIONS) {
            if (size !in stats) stats[size] = SizeStats()
        }
        val loadedGames = store.loadGames()
        val loadedUndo = store.loadUndo()
        for (size in Game2048Store.SIZE_OPTIONS) {
            val g = loadedGames[size]
            if (g != null) {
                games[size] = g
                undoStacks[size] = (loadedUndo[size] ?: emptyList()).takeLast(Game2048Store.MAX_UNDO).toMutableList()
            }
        }
        if (games[boardSize] == null) {
            createFreshGame(boardSize, countPlay = true)
        }

        savedInstanceState?.let { st ->
            tab = st.getInt("tab", TAB_GAME).coerceIn(TAB_GAME, TAB_SETTINGS)
            infoOpen = st.getBoolean("infoOpen", false)
        }
        persist()

        setContentView(buildRoot())
        ViewCompat.setOnApplyWindowInsetsListener(root) { _, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            root.setPadding(0, bars.top, 0, bars.bottom)
            insets
        }
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = !isNight()
            isAppearanceLightNavigationBars = !isNight()
        }
        onBackPressedDispatcher.addCallback(this, backCallback)

        render()
        setupBanner()
        if (billingEnabled()) billing.start()
    }

    /** 스토어용 빌드는 true, 광고 없는 개인용 빌드는 false로 두어 결제 UI를 분리한다. */
    internal fun billingEnabled(): Boolean = resources.getBoolean(R.bool.billing_enabled)

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("tab", tab)
        outState.putBoolean("infoOpen", infoOpen)
    }

    override fun onResume() {
        super.onResume()
        bannerAdView?.resume()
        // 앱으로 돌아올 때마다 Play 구매 내역을 다시 확인해 기기 변경·재설치 구매를 자동 복원한다.
        if (::billing.isInitialized && billingEnabled()) billing.onResume()
    }

    override fun onPause() {
        bannerAdView?.pause()
        super.onPause()
    }

    override fun onDestroy() {
        bannerAdView?.destroy()
        bannerAdView = null
        if (::billing.isInitialized) billing.destroy()
        try {
            toneGenerator?.release()
        } catch (_: Throwable) {
        }
        toneGenerator = null
        super.onDestroy()
    }

    // ───────────────────────── 게임 상태 ─────────────────────────

    internal fun currentState(): GameState = games[boardSize] ?: GameState(boardSize, Game2048Logic.emptyCells(boardSize))

    internal fun statsFor(size: Int): SizeStats = stats[size] ?: SizeStats()

    internal fun undoRemaining(): Int = undoStacks[boardSize]?.size ?: 0

    private fun createFreshGame(size: Int, countPlay: Boolean): GameState {
        val st = Game2048Logic.newGame(size, rng)
        games[size] = st
        undoStacks[size] = mutableListOf()
        if (countPlay) {
            val s = stats[size] ?: SizeStats()
            stats[size] = s.copy(playCount = s.playCount + 1)
        }
        return st
    }

    private fun persist() {
        store.saveGames(games, undoStacks)
        store.saveStats(stats)
    }

    /** 한 수 이동한다. 움직일 수 없으면 false. */
    internal fun move(dir: Direction): Boolean {
        val st = currentState()
        if (st.showWinCard || st.isGameOver) return false
        val res = Game2048Logic.move(st, dir, rng)
        if (!res.moved) return false

        val stack = undoStacks.getOrPut(boardSize) { mutableListOf() }
        stack.add(st)
        while (stack.size > Game2048Store.MAX_UNDO) stack.removeAt(0)

        games[boardSize] = res.state
        val s = statsFor(boardSize)
        var ns = s.copy(
            bestScore = maxOf(s.bestScore, res.state.score),
            bestTile = maxOf(s.bestTile, res.state.maxTile),
        )
        if (res.reached2048Now) ns = ns.copy(clearCount = ns.clearCount + 1)
        stats[boardSize] = ns
        persist()

        if (store.vibration && res.mergedCells.isNotEmpty()) vibrate()
        if (store.sound) playSound(res.gained > 0)

        pendingMergedCells = res.mergedCells
        pendingNewCell = res.spawnedCell
        pendingAnimate = true
        render()
        return true
    }

    /** 실행 취소 — 직전 상태로 되돌린다(최대 10회). */
    internal fun undo(): Boolean {
        val stack = undoStacks[boardSize]
        if (stack.isNullOrEmpty()) {
            snackbar(getString(R.string.undo_empty))
            return false
        }
        val prev = stack.removeAt(stack.size - 1)
        games[boardSize] = prev
        pendingMergedCells = emptySet()
        pendingNewCell = -1
        pendingAnimate = false
        persist()
        render()
        snackbar(getString(R.string.undo_done))
        return true
    }

    /** 2048 달성 후 “계속하기” — 끝없이 이어서 플레이한다. */
    internal fun continueAfterWin() {
        val st = currentState()
        if (!st.showWinCard) return
        games[boardSize] = Game2048Logic.continuePlaying(st)
        persist()
        render()
    }

    /** 새 게임 시작. */
    internal fun startNewGame(size: Int = boardSize) {
        if (size != boardSize) {
            boardSize = size
            store.boardSize = size
        }
        createFreshGame(size, countPlay = true)
        pendingMergedCells = emptySet()
        pendingNewCell = -1
        pendingAnimate = false
        persist()
        render()
    }

    /** ‘새 게임’ 버튼 — 점수가 있으면 한 번 더 확인한다. */
    internal fun onNewGameClicked() {
        val st = currentState()
        if (st.score > 0 && !st.isGameOver) {
            MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_new_game_title)
                .setMessage(getString(R.string.dialog_new_game_msg, st.score))
                .setPositiveButton(R.string.btn_start) { _, _ -> startNewGame(boardSize) }
                .setNegativeButton(R.string.btn_cancel, null)
                .show()
        } else {
            startNewGame(boardSize)
        }
    }

    /** 설정에서 보드 크기를 바꾼다 — 그 크기의 진행 중인 게임을 이어서 한다. */
    internal fun selectBoardSize(size: Int) {
        if (size !in Game2048Store.SIZE_OPTIONS || size == boardSize) return
        boardSize = size
        store.boardSize = size
        if (games[size] == null) createFreshGame(size, countPlay = true)
        pendingMergedCells = emptySet()
        pendingNewCell = -1
        pendingAnimate = false
        persist()
        render()
        snackbar(getString(R.string.board_changed_format, size, size))
    }

    internal fun confirmClearRecords() {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.dialog_clear_records_title)
            .setMessage(R.string.dialog_clear_records_msg)
            .setPositiveButton(R.string.btn_reset) { _, _ -> clearAllRecords() }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }

    /** 모든 보드 크기의 기록과 진행 중인 게임을 지운다. */
    internal fun clearAllRecords() {
        for (size in Game2048Store.SIZE_OPTIONS) {
            stats[size] = SizeStats()
            undoStacks[size] = mutableListOf()
            games.remove(size)
        }
        store.clearSaves()
        store.clearStats()
        createFreshGame(boardSize, countPlay = false)
        pendingMergedCells = emptySet()
        pendingNewCell = -1
        pendingAnimate = false
        persist()
        render()
        snackbar(getString(R.string.toast_records_cleared))
    }

    internal fun setVibration(on: Boolean) {
        store.vibration = on
        render()
    }

    internal fun setSound(on: Boolean) {
        store.sound = on
        if (on) playSound(false)
        render()
    }

    private fun vibrate() {
        try {
            val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                getSystemService(VibratorManager::class.java)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(Vibrator::class.java)
            }
            vibrator?.vibrate(VibrationEffect.createOneShot(16L, VibrationEffect.DEFAULT_AMPLITUDE))
        } catch (_: Throwable) {
        }
    }

    private fun playSound(merged: Boolean) {
        try {
            val gen = toneGenerator ?: ToneGenerator(AudioManager.STREAM_MUSIC, 30).also { toneGenerator = it }
            gen.startTone(if (merged) ToneGenerator.TONE_PROP_BEEP else ToneGenerator.TONE_PROP_ACK, 45)
        } catch (_: Throwable) {
        }
    }

    // ───────────────────────── 화면 그리기 ─────────────────────────

    internal fun render() {
        if (!::pageHost.isInitialized) return
        boardView = null
        removeAdsCard = null
        removeAdsBadge = null
        removeAdsSub = null
        removeAdsPriceBtn = null
        removeAdsRestoreBtn = null
        removeAdsPlayNote = null
        removeAdsStatus = null
        pageHost.removeAllViews()
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
            isVerticalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
            tag = "page_scroll"
            setPadding(0, 0, 0, dp(8f))
        }
        val content: View = when {
            infoOpen -> buildInfoScreen()
            tab == TAB_GAME -> buildGameScreen()
            tab == TAB_RECORDS -> buildRecordsScreen()
            else -> buildSettingsScreen()
        }
        scroll.addView(content, FrameLayout.LayoutParams(MATCH, WRAP))
        pageHost.addView(scroll, FrameLayout.LayoutParams(MATCH, MATCH))
        pageScroll = scroll
        updateTabBar()
        backCallback.isEnabled = infoOpen || tab != TAB_GAME
        if (resetScrollNext) {
            resetScrollNext = false
            scroll.post { scroll.scrollTo(0, 0) }
        }
    }

    /** 합쳐진 타일·새 타일 애니메이션을 시작한다. */
    internal fun startPopAnimation(board: BoardView) {
        pendingAnimate = false
        if (isTestEnvironment()) {
            board.animProgress = 1f
            pendingMergedCells = emptySet()
            pendingNewCell = -1
            return
        }
        try {
            ValueAnimator.ofFloat(0f, 1f).apply {
                duration = 160L
                addUpdateListener { board.animProgress = it.animatedValue as Float }
                start()
            }
        } catch (_: Throwable) {
            board.animProgress = 1f
        }
    }

    private fun updateTabBar() {
        for ((i, v) in tabViews.withIndex()) {
            val selected = !infoOpen && i == tab
            v.setTextColor(col(if (selected) R.color.accent else R.color.text_secondary))
            v.background = rounded(col(if (selected) R.color.accent_soft else R.color.card), 15f)
        }
    }

    internal fun selectTab(index: Int) {
        val target = index.coerceIn(TAB_GAME, TAB_SETTINGS)
        val changed = tab != target || infoOpen
        tab = target
        infoOpen = false
        if (!changed) return
        pendingMergedCells = emptySet()
        pendingNewCell = -1
        pendingAnimate = false
        resetScrollNext = true
        render()
    }

    // ───────────────────────── 방향키 ─────────────────────────

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (!infoOpen && tab == TAB_GAME) {
            val dir = when (keyCode) {
                KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_W -> Direction.UP
                KeyEvent.KEYCODE_DPAD_DOWN, KeyEvent.KEYCODE_S -> Direction.DOWN
                KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_A -> Direction.LEFT
                KeyEvent.KEYCODE_DPAD_RIGHT, KeyEvent.KEYCODE_D -> Direction.RIGHT
                else -> null
            }
            if (dir != null) {
                move(dir)
                return true
            }
        }
        return super.onKeyDown(keyCode, event)
    }

    // ───────────────────────── 정보 화면 · 링크 ─────────────────────────

    internal fun openInfo() {
        if (infoOpen) return
        infoOpen = true
        resetScrollNext = true
        render()
    }

    internal fun closeInfo() {
        if (!infoOpen) return
        infoOpen = false
        resetScrollNext = true
        render()
    }

    internal fun openEmail() {
        try {
            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + getString(R.string.info_email_value)))
            startActivity(intent)
        } catch (_: Throwable) {
            snackbar(getString(R.string.toast_no_email_app))
        }
    }

    internal fun copyEmail() {
        copyToClipboard("email", getString(R.string.info_email_value))
        snackbar(getString(R.string.snack_email_copied))
    }

    internal fun copyToClipboard(label: String, text: String) {
        try {
            val cm = getSystemService(ClipboardManager::class.java)
            cm?.setPrimaryClip(ClipData.newPlainText(label, text))
        } catch (_: Throwable) {
        }
    }

    internal fun openUrl(url: String) {
        val uri = Uri.parse(url)
        try {
            CustomTabsIntent.Builder().build().launchUrl(this, uri)
        } catch (_: Throwable) {
            try {
                startActivity(Intent(Intent.ACTION_VIEW, uri))
            } catch (_: Throwable) {
                snackbar(getString(R.string.toast_cant_open_browser))
            }
        }
    }

    internal fun openPrivacyPolicy() = openUrl(getString(R.string.privacy_policy_url))

    internal fun openContactPage() = openUrl(getString(R.string.contact_url))

    // ───────────────────────── 언어 · 테마 ─────────────────────────

    internal fun currentLanguageTag(): String = store.languageTag

    internal fun showLanguageDialog() {
        val tags = LANGUAGE_TAGS
        val labels = arrayOf(
            getString(R.string.language_system),
            "한국어", "English", "日本語", "繁體中文", "Español",
            "Português (Brasil)", "Deutsch", "Français", "Bahasa Indonesia", "Tiếng Việt",
        )
        val current = currentLanguageTag()
        val checked = tags.indexOf(current).let { if (it < 0) 0 else it }
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.dialog_language_title)
            .setSingleChoiceItems(labels, checked) { dialog, which ->
                dialog.dismiss()
                if (tags[which] != current) applyLanguage(tags[which])
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }

    /** 앱 언어를 저장하고 화면을 다시 만든다. 빈 문자열이면 시스템 기본. */
    internal fun applyLanguage(tag: String) {
        store.languageTag = tag
        try {
            recreate()
        } catch (_: Throwable) {
        }
    }

    /** 라이트/다크/시스템 테마를 저장하고 적용한다. */
    internal fun applyThemeChoice(choice: String) {
        val normalized = when (choice) {
            Game2048Store.THEME_LIGHT, Game2048Store.THEME_DARK -> choice
            else -> Game2048Store.THEME_SYSTEM
        }
        if (store.themeMode == normalized) return
        store.themeMode = normalized
        val night = when (normalized) {
            Game2048Store.THEME_LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
            Game2048Store.THEME_DARK -> AppCompatDelegate.MODE_NIGHT_YES
            else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
        try {
            if (AppCompatDelegate.getDefaultNightMode() != night) AppCompatDelegate.setDefaultNightMode(night)
        } catch (_: Throwable) {
        }
        try {
            recreate()
        } catch (_: Throwable) {
        }
    }

    private fun applySavedTheme() {
        val t = getSharedPreferences(Game2048Store.PREFS_NAME, MODE_PRIVATE)
            .getString(Game2048Store.KEY_THEME, Game2048Store.THEME_SYSTEM) ?: Game2048Store.THEME_SYSTEM
        val night = when (t) {
            Game2048Store.THEME_LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
            Game2048Store.THEME_DARK -> AppCompatDelegate.MODE_NIGHT_YES
            else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
        try {
            AppCompatDelegate.setDefaultNightMode(night)
        } catch (_: Throwable) {
        }
    }

    // ───────────────────────── 알림 ─────────────────────────

    internal fun snackbar(message: String) {
        try {
            Snackbar.make(root, message, Snackbar.LENGTH_SHORT).show()
        } catch (_: Throwable) {
            try {
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
            } catch (_: Throwable) {
            }
        }
    }

    // ───────────────────────── 하단 광고 (Google AdMob) ─────────────────────────

    private fun setupBanner() {
        // 광고 제거를 구매했으면(오프라인 캐시 포함) 배너를 새로 불러오지 않고 슬롯을 접는다.
        if (adsRemoved || AdFreeStore.isAdFree(this)) {
            adsRemoved = true
            bannerSlot.visibility = View.GONE
            return
        }
        if (isTestEnvironment()) return
        try {
            MobileAds.initialize(this) {}
            val widthDp = resources.configuration.screenWidthDp
            val adView = AdView(this).apply {
                adUnitId = getString(R.string.admob_banner_unit_id)
                setAdSize(
                    if (widthDp > 0) AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(this@MainActivity, widthDp)
                    else AdSize.BANNER
                )
                adListener = object : AdListener() {
                    override fun onAdLoaded() {
                        // 로드가 끝나는 사이에 광고 제거를 구매했을 수 있다 — 다시 보이지 않게 차단한다.
                        if (adsRemoved || AdFreeStore.isAdFree(this@MainActivity)) {
                            bannerSlot.visibility = View.GONE
                            return
                        }
                        // 배너 슬롯은 본문 아래 전용 줄을 차지한다 — 본문을 가리지 않고 그만큼 본문이 줄어든다.
                        bannerSlot.visibility = View.VISIBLE
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        // 로드 실패·광고 없음 상태에서는 슬롯을 접어(높이 0) 빈 공간을 남기지 않는다.
                        bannerSlot.visibility = View.GONE
                    }
                }
            }
            bannerAdContainer.addView(
                adView,
                FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { gravity = Gravity.CENTER }
            )
            bannerAdView = adView
            adView.loadAd(AdRequest.Builder().build())
        } catch (_: Throwable) {
            bannerSlot.visibility = View.GONE
        }
    }

    /** Robolectric 같은 테스트 환경인지 — 테스트에서는 광고 SDK를 초기화하지 않는다. */
    internal fun isTestEnvironment(): Boolean =
        Build.FINGERPRINT.contains("robolectric", ignoreCase = true) ||
            Build.MODEL.contains("robolectric", ignoreCase = true)

    // ───────────────────────── 인앱 결제: 광고 제거 (remove_ads) ─────────────────────────

    /** 설정 화면 '광고 제거' 가격 버튼 — Play 결제 화면을 연다. */
    internal fun requestRemoveAdsPurchase() {
        if (::billing.isInitialized) billing.buy(this)
    }

    /** 설정 화면 '구매 복원' 버튼 — Play 구매 내역을 다시 조회한다. */
    internal fun requestRemoveAdsRestore() {
        if (::billing.isInitialized) billing.restore()
    }

    /** BillingManager 상태가 바뀔 때마다 호출 — 구매 즉시 배너를 숨기고 설정 화면의 결제 카드를 갱신한다. */
    internal fun onBillingStateChanged(state: BillingManager.State) {
        if (state.adFree && !adsRemoved) {
            hideBannerForAdFree()
        } else if (!state.adFree && adsRemoved) {
            // 환불·취소로 Play 구매 내역이 사라진 것이 확인된 경우 — 광고를 다시 불러온다.
            adsRemoved = false
            if (bannerAdView == null) setupBanner()
        }
        renderRemoveAdsCard()
        if (state.status == BillingManager.Status.PURCHASED) {
            try {
                Toast.makeText(this, getString(R.string.remove_ads_status_purchased), Toast.LENGTH_SHORT).show()
            } catch (_: Throwable) {
            }
        }
    }

    /** 광고 제거 구매가 확인되면 배너 영역을 즉시 숨기고 다시 로드되지 않게 막는다. */
    private fun hideBannerForAdFree() {
        adsRemoved = true
        bannerSlot.visibility = View.GONE
        val ad = bannerAdView
        if (ad != null) {
            try {
                ad.destroy()
            } catch (_: Throwable) {
                // 이미 해제된 AdView 정리는 실패해도 화면을 막지 않는다.
            }
        }
        bannerAdView = null
        try {
            bannerAdContainer.removeAllViews()
        } catch (_: Throwable) {
            // 배너 뷰 정리 실패가 화면을 막지 않는다.
        }
    }

    /** 설정 화면의 '광고 제거' 카드 상태를 갱신한다 — 구매 전에는 가격 버튼+구매 복원, 구매 후에는 완료 배지. */
    internal fun renderRemoveAdsCard() {
        val card = removeAdsCard ?: return
        if (!billingEnabled() || !::billing.isInitialized) {
            card.visibility = View.GONE
            return
        }
        val st = billing.state
        val price = st.priceText.ifBlank { AdFreeStore.DEFAULT_PRICE }
        removeAdsBadge?.visibility = if (st.adFree) View.VISIBLE else View.GONE
        removeAdsSub?.text = getString(if (st.adFree) R.string.remove_ads_done_sub else R.string.remove_ads_sub)
        removeAdsPriceBtn?.apply {
            visibility = if (st.adFree) View.GONE else View.VISIBLE
            text = getString(R.string.remove_ads_button, price)
            val enabled = st.status != BillingManager.Status.PURCHASING
            isEnabled = enabled
            alpha = if (enabled) 1f else 0.6f
        }
        removeAdsRestoreBtn?.apply {
            val enabled = st.status != BillingManager.Status.PURCHASING && st.status != BillingManager.Status.CONNECTING
            isEnabled = enabled
            alpha = if (enabled) 1f else 0.6f
        }
        val msg = removeAdsStatusMessage(st)
        removeAdsStatus?.apply {
            visibility = if (msg == null) View.GONE else View.VISIBLE
            text = msg ?: ""
            setTextColor(col(when (st.status) {
                BillingManager.Status.PURCHASED,
                BillingManager.Status.RESTORED,
                BillingManager.Status.CONNECTED -> R.color.accent
                BillingManager.Status.CANCELED,
                BillingManager.Status.RESTORE_EMPTY,
                BillingManager.Status.UNAVAILABLE -> R.color.text_secondary
                BillingManager.Status.FAILED,
                BillingManager.Status.PRODUCT_UNAVAILABLE -> R.color.danger
                else -> R.color.accent_deep
            }))
        }
    }

    private fun removeAdsStatusMessage(st: BillingManager.State): String? = when (st.status) {
        BillingManager.Status.IDLE -> null
        BillingManager.Status.CONNECTING -> getString(R.string.remove_ads_status_connecting)
        BillingManager.Status.CONNECTED -> getString(R.string.remove_ads_status_connected)
        BillingManager.Status.UNAVAILABLE -> getString(R.string.remove_ads_status_unavailable)
        BillingManager.Status.PRODUCT_UNAVAILABLE -> getString(R.string.remove_ads_status_product_unavailable)
        BillingManager.Status.PURCHASING -> getString(R.string.remove_ads_status_purchasing)
        BillingManager.Status.PENDING -> getString(R.string.remove_ads_status_pending)
        BillingManager.Status.PURCHASED -> getString(R.string.remove_ads_status_purchased)
        BillingManager.Status.RESTORED -> getString(R.string.remove_ads_status_restored)
        BillingManager.Status.RESTORE_EMPTY -> getString(R.string.remove_ads_status_restore_empty)
        BillingManager.Status.CANCELED -> getString(R.string.remove_ads_status_canceled)
        BillingManager.Status.FAILED -> getString(R.string.remove_ads_status_failed)
        BillingManager.Status.ALREADY_OWNED -> getString(R.string.remove_ads_status_already_owned)
    }

    // ───────────────────────── 기본 레이아웃 ─────────────────────────

    private fun buildRoot(): View {
        // 세로 3단 구조 — [본문(weight 1)] / [배너 슬롯] / [하단 탭바]
        // 각자 전용 줄을 차지하므로 배너가 떠 있거나 닫혀도(GONE) 본문·버튼을 가리지 않는다.
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(col(R.color.ground))
            tag = "root_column"
        }

        // 1) 본문 — 남는 높이 전부. 배너가 뜨면 그 높이만큼 줄어든다.
        pageHost = FrameLayout(this).apply { tag = "page_host" }
        root.addView(pageHost, LinearLayout.LayoutParams(MATCH, 0).apply { weight = 1f })

        // 2) AdMob 적응형 배너 슬롯 — 로드 전·실패 시 GONE(높이 0). 위쪽에 얇은 1dp 구분선.
        bannerSlot = FrameLayout(this).apply {
            visibility = View.GONE
            setBackgroundColor(col(R.color.card))
            tag = "banner_slot"
        }
        root.addView(bannerSlot, LinearLayout.LayoutParams(MATCH, WRAP))

        val topLine = View(this).apply {
            setBackgroundColor(col(R.color.divider))
            tag = "banner_top_line"
        }
        bannerSlot.addView(topLine, FrameLayout.LayoutParams(MATCH, dp(1f)).apply { gravity = Gravity.TOP })

        bannerAdContainer = FrameLayout(this).apply {
            setPadding(0, dp(4f), 0, dp(2f))
            tag = "banner_ad_container"
        }
        bannerSlot.addView(
            bannerAdContainer,
            FrameLayout.LayoutParams(MATCH, WRAP).apply { topMargin = dp(1f) }
        )

        // 3) 하단 탭 내비게이션 — 본문·배너 아래 전용 줄.
        tabBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = rounded(col(R.color.card), 21f)
            elevation = dp(10f).toFloat()
            clipToOutline = true
            setPadding(dp(6f), 0, dp(6f), 0)
            tag = "tab_bar"
        }
        root.addView(
            tabBar,
            LinearLayout.LayoutParams(MATCH, dp(56f)).apply {
                setMargins(dp(16f), dp(6f), dp(16f), dp(10f))
            }
        )

        val entries = listOf(
            Triple(R.string.tab_game, "tab_game", 0),
            Triple(R.string.tab_records, "tab_records", 1),
            Triple(R.string.tab_settings, "tab_settings", 2),
        )
        for (entry in entries) {
            val tv = TextView(this).apply {
                text = getString(entry.first)
                gravity = Gravity.CENTER
                setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 15f)
                typeface = boldTypeface()
                includeFontPadding = false
                isClickable = true
                isFocusable = true
                tag = entry.second
                layoutParams = LinearLayout.LayoutParams(0, dp(44f), 1f).apply {
                    topMargin = dp(6f)
                    bottomMargin = dp(6f)
                }
                setOnClickListener { selectTab(entry.third) }
            }
            tabViews.add(tv)
            tabBar.addView(tv)
        }
        return root
    }

    companion object {
        const val TAB_GAME = 0
        const val TAB_RECORDS = 1
        const val TAB_SETTINGS = 2

        const val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
        const val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT

        /** 언어 선택지 — "" 은 시스템 기본. */
        val LANGUAGE_TAGS = listOf("", "ko", "en", "ja", "zh-TW", "es", "pt-BR", "de", "fr", "id", "vi")

        /** 저장된 앱 언어 설정이 있으면 그 로케일로 리소스를 감싼다. */
        fun wrapLanguage(base: Context): Context {
            val tag = base.getSharedPreferences(Game2048Store.PREFS_NAME, Context.MODE_PRIVATE)
                .getString(Game2048Store.KEY_LANGUAGE, "") ?: ""
            if (tag.isEmpty()) return base
            val locale = Locale.forLanguageTag(tag)
            val config = Configuration(base.resources.configuration)
            config.setLocale(locale)
            config.setLayoutDirection(locale)
            return base.createConfigurationContext(config)
        }
    }
}
