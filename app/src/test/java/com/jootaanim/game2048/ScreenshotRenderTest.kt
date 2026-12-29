package com.jootaanim.game2048

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatDelegate
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.Purchase
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream

/**
 * Robolectric API 35 · 1080×1920(360×640dp xxhdpi)에서 스토어용 스크린샷 4장을 광고 없이 렌더해 PNG 로 저장한다.
 * v1.0.1: 광고 제거 카드(`remove_ads`)와 구매 후 화면(`ad_removed`)도 함께 렌더한다.
 * 저장 위치: downloads/game-2048-store-v1.0.1/
 *  - 01_play_light.png · 02_play_dark.png · 03_stats.png · 04_settings.png · remove_ads.png · ad_removed.png
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "ko-w360dp-h640dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ScreenshotRenderTest {

    private val ctx: Context get() = ApplicationProvider.getApplicationContext()

    /** 스크린샷용으로 보기 좋은 4×4 보드(1024까지, 빈 칸 1개). */
    private val prettyBoard = listOf(
        2, 4, 8, 16,
        32, 64, 128, 256,
        512, 1024, 2, 4,
        8, 16, 32, 0,
    )

    private val outDir: File
        get() {
            val env = System.getenv("SCREENSHOT_OUT_DIR")
            val candidates = listOfNotNull(
                env?.takeIf { it.isNotBlank() }?.let { File(it) },
                File("/workspace/downloads/game-2048-store-v1.0.1")
                    .takeIf { File("/workspace/downloads").isDirectory },
                File("build/screenshots"),
            )
            for (dir in candidates) {
                if (dir.isDirectory || dir.mkdirs()) return dir
            }
            return File("build/screenshots").apply { mkdirs() }
        }

    @Before
    fun setUp() {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        ctx.getSharedPreferences(Game2048Store.PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
        ctx.getSharedPreferences("billing_prefs", Context.MODE_PRIVATE).edit().clear().commit()
    }

    @After
    fun tearDown() {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        ctx.getSharedPreferences(Game2048Store.PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
        ctx.getSharedPreferences("billing_prefs", Context.MODE_PRIVATE).edit().clear().commit()
    }

    private fun idle(rounds: Int = 3) {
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

    private fun clickTag(act: MainActivity, tag: String) {
        val v = findTag(act.window.decorView, tag) ?: error("view not found: $tag")
        v.performClick()
        idle()
    }

    private fun prepareShowcase(act: MainActivity) {
        act.games[4] = GameState(4, prettyBoard, score = 12480, won2048 = false, keepPlaying = false, moves = 86)
        act.undoStacks[4] = List(4) {
            GameState(4, prettyBoard, score = 12000 + it, moves = 80 + it)
        }.toMutableList()
        act.stats[3] = SizeStats(bestScore = 4096, bestTile = 512, playCount = 11, clearCount = 0)
        act.stats[4] = SizeStats(bestScore = 15320, bestTile = 1024, playCount = 27, clearCount = 1)
        act.stats[5] = SizeStats(bestScore = 28740, bestTile = 2048, playCount = 9, clearCount = 1)
        act.store.saveStats(act.stats)
        act.render()
        idle()
    }

    private fun layoutFull(act: MainActivity) {
        val decor = act.window.decorView
        decor.measure(
            View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(1920, View.MeasureSpec.EXACTLY),
        )
        decor.layout(0, 0, 1080, 1920)
        idle()
    }

    private fun captureBitmap(act: MainActivity): Bitmap {
        layoutFull(act)
        val decor = act.window.decorView
        val bmp = Bitmap.createBitmap(1080, 1920, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(if (act.isNight()) Color.rgb(15, 17, 21) else Color.rgb(242, 244, 246))
        decor.draw(canvas)
        return bmp
    }

    private fun save(bmp: Bitmap, name: String): File {
        val file = File(outDir, name)
        FileOutputStream(file).use { out -> bmp.compress(Bitmap.CompressFormat.PNG, 100, out) }
        assertEquals(1080, bmp.width)
        assertEquals(1920, bmp.height)
        assertTrue(file.length() > 10_000)
        println("SCREENSHOT ${file.absolutePath} ${bmp.width}x${bmp.height} ${file.length()} bytes")
        return file
    }

    @Test
    fun renderLightPlayStatsAndSettings() {
        val act = launch()
        prepareShowcase(act)

        // 01 게임 화면(라이트)
        save(captureBitmap(act), "01_play_light.png")
        assertNotNull(findTag(act.window.decorView, "board_view"))

        // 03 기록 화면
        clickTag(act, "tab_records")
        assertNotNull(findTag(act.window.decorView, "records_screen"))
        save(captureBitmap(act), "03_stats.png")

        // 04 설정 화면
        clickTag(act, "tab_settings")
        assertNotNull(findTag(act.window.decorView, "settings_screen"))
        save(captureBitmap(act), "04_settings.png")

        for (f in listOf("01_play_light.png", "03_stats.png", "04_settings.png")) {
            val file = File(outDir, f)
            assertTrue("screenshot exists: ${file.absolutePath}", file.isFile)
            assertTrue(file.length() > 10_000)
        }
    }

    @Test
    @Config(sdk = [35], qualifiers = "ko-w360dp-h640dp-night-xxhdpi")
    fun renderDarkPlay() {
        val act = launch()
        assertTrue("야간 모드", act.isNight())
        prepareShowcase(act)

        save(captureBitmap(act), "02_play_dark.png")
        val file = File(outDir, "02_play_dark.png")
        assertTrue("screenshot exists: ${file.absolutePath}", file.isFile)
        assertTrue(file.length() > 10_000)
    }

    // ───────────── v1.0.1 인앱 결제: 광고 제거 카드 ─────────────

    /** 설정 화면을 아래로 스크롤해 `광고 제거` 카드가 화면에 들어오게 한다. */
    private fun scrollToRemoveAdsCard(act: MainActivity) {
        layoutFull(act)
        val scroll = act.pageScroll ?: return
        val card = findTag(act.window.decorView, "remove_ads_card") ?: return
        var top = 0
        var v: View? = card
        while (v != null && v !== scroll) {
            top += v.top
            v = v.parent as? View
        }
        scroll.scrollTo(0, (top - 120).coerceAtLeast(0))
        layoutFull(act)
    }

    @Test
    fun renderRemoveAdsScreens() {
        val act = launch()
        clickTag(act, "tab_settings")
        // Play 연결·상품 조회가 끝난 보통 상태(광고 제거 · ₩2,900)
        act.billing.simulateConnectedForTest("₩2,900")
        idle()
        scrollToRemoveAdsCard(act)
        save(captureBitmap(act), "remove_ads.png")

        // 구매 완료 → `광고 제거 완료 ✓` 배지 · 즉시 배너 숨김
        val ok: BillingResult = BillingResult.newBuilder()
            .setResponseCode(BillingClient.BillingResponseCode.OK).build()
        val purchase = Purchase(
            """{"orderId":"GPA.1234-5678-1234-56789","packageName":"com.jootaanim.game2048",""" +
                """"productId":"remove_ads","purchaseTime":1767000000000,"purchaseState":0,""" +
                """"purchaseToken":"tok-screenshot-001","acknowledged":false}""",
            "sig"
        )
        act.billing.simulatePurchasesUpdatedForTest(ok, listOf(purchase))
        idle()
        scrollToRemoveAdsCard(act)
        assertEquals(View.GONE, findTag(act.window.decorView, "banner_slot")?.visibility)
        assertEquals(View.VISIBLE, findTag(act.window.decorView, "remove_ads_badge")?.visibility)
        save(captureBitmap(act), "ad_removed.png")
    }
}
