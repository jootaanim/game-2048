package com.jootaanim.game2048

import android.content.Context
import android.content.res.Configuration
import android.graphics.Rect
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatDelegate
import androidx.test.core.app.ApplicationProvider
import com.google.android.gms.ads.RequestConfiguration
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
import java.util.Locale

/**
 * v1.0.3 (Guide Rule 16) 검증 — 설정 탭의 불필요한 회색 부제 제거.
 * - 제거: 상단 `설정` 부제, `앱 공유하기`·`개발자의 다른 앱 보기` 부제,
 *   `문의 페이지`·`개인정보처리방침` 부제 (문의하기 · 앱 정보 화면의 같은 행 포함)
 * - 유지: `보드 크기` 설명, `게임`(진동·소리) 설명, `문의하기 · 앱 정보` 이메일 부제,
 *   `앱 버전` 아래 안내 문구 2문단(기기 저장·AdMob)
 * - 10개 언어 모두 동일, Rule 13/14/15 유지, 버전 v1.0.3(versionCode 4)
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "ko")
class Rule16Test {

    private val locales = listOf("en", "ko", "ja", "zh-TW", "es", "pt-BR", "de", "fr", "id", "vi")
    private val removedKeys = listOf(
        R.string.settings_subtitle,
        R.string.settings_share_sub,
        R.string.settings_more_apps_sub,
        R.string.row_contact_sub,
        R.string.row_privacy_sub,
    )
    private val keptKeys = listOf(
        R.string.board_hint,
        R.string.vibration_sub,
        R.string.sound_sub,
        R.string.row_info_sub,
        R.string.info_local_notice,
        R.string.info_ad_notice,
    )

    @Before
    fun setUp() {
        reset()
    }

    @After
    fun tearDown() {
        reset()
    }

    private fun reset() {
        try {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        } catch (_: Throwable) {
        }
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        ctx.getSharedPreferences(Game2048Store.PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
    }

    private fun idle(rounds: Int = 2) {
        repeat(rounds) { shadowOf(Looper.getMainLooper()).idle() }
    }

    private fun launchWith(tag: String): Pair<org.robolectric.android.controller.ActivityController<MainActivity>, MainActivity> {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val prefs = ctx.getSharedPreferences(Game2048Store.PREFS_NAME, Context.MODE_PRIVATE)
        if (tag.isEmpty()) prefs.edit().remove(Game2048Store.KEY_LANGUAGE).commit()
        else prefs.edit().putString(Game2048Store.KEY_LANGUAGE, tag).commit()
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        idle()
        return controller to controller.get()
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

    private fun clickTag(act: MainActivity, tag: String) {
        val v = requireTag(act, tag)
        assertTrue("clickable: $tag", v.isClickable)
        v.performClick()
        idle()
    }

    private fun collectTexts(v: View, out: MutableList<String>) {
        if (v is TextView && !v.text.isNullOrEmpty()) out.add(v.text.toString())
        if (v is ViewGroup) for (i in 0 until v.childCount) collectTexts(v.getChildAt(i), out)
    }

    private fun allTexts(act: MainActivity): List<String> {
        val out = ArrayList<String>()
        collectTexts(act.window.decorView, out)
        return out
    }

    private fun localized(tag: String): Context {
        val base = ApplicationProvider.getApplicationContext<Context>()
        val config = Configuration(base.resources.configuration)
        config.setLocale(Locale.forLanguageTag(tag))
        return base.createConfigurationContext(config)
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
        val decor = act.window.decorView
        decor.measure(
            View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY),
        )
        decor.layout(0, 0, w, h)
    }

    // ───────────── 설정 탭: 제거한 부제 · 유지할 설명 ─────────────

    @Test
    fun settingsTab_removesRedundantSubtitles_andKeepsEssentialDescriptions() {
        val (_, act) = launchWith("ko")
        clickTag(act, "tab_settings")
        val texts = allTexts(act)

        // 제거한 부제 5개 — 문자열 리소스에는 남아 있지만 화면에는 보이지 않는다.
        for (id in removedKeys) {
            val name = act.resources.getResourceEntryName(id)
            val s = act.getString(id)
            assertTrue("리소스 유지: $name", s.isNotBlank())
            assertFalse("설정 탭에 제거된 부제가 보이면 안 된다($name): $s", texts.contains(s))
        }
        // 상단 `설정` 부제 뷰 자체가 없다.
        assertNull(findTag(act.window.decorView, "settings_subtitle"))

        // 유지할 설명 — 보드 크기 · 진동 · 소리 · 이메일 부제 · 앱 버전 아래 안내 2문단
        for (id in keptKeys) {
            val s = act.getString(id)
            assertTrue("유지 설명(${act.resources.getResourceEntryName(id)}): $s", texts.contains(s))
        }
        assertTrue(texts.contains("운영자 psdus · psdus0331@gmail.com"))

        // 행 제목과 버전은 그대로 보인다.
        for (label in listOf(
            "앱 공유하기", "개발자의 다른 앱 보기", "문의 페이지", "개인정보처리방침",
            "앱 버전", "v1.0.3", "보드 크기", "게임", "진동", "소리",
        )) {
            assertTrue("텍스트 $label", texts.contains(label))
        }
    }

    @Test
    fun settingsTab_spacingStaysCrisp_afterSubtitleRemoval() {
        val (_, act) = launchWith("ko")
        clickTag(act, "tab_settings")
        layoutAt(act)
        val screen = requireTag(act, "settings_screen")
        val header = requireTag(act, "header_row")
        val shareCard = requireTag(act, "settings_share_card")
        val headerRect = boundsIn(screen, header)
        val shareRect = boundsIn(screen, shareCard)
        // 상단 부제가 빠진 자리만큼 공유 카드가 헤더 바로 아래에 자연스럽게 붙는다.
        assertTrue(
            "헤더 아래 공유 카드 간격: ${shareRect.top - headerRect.bottom}px",
            shareRect.top - headerRect.bottom in 0..act.dp(24f),
        )
        // 부제 없는 행은 한 줄 높이로 컴팩트하다.
        val shareRow = requireTag(act, "btn_share_app")
        val moreRow = requireTag(act, "btn_more_apps")
        assertEquals(shareRow.height, moreRow.height)
        assertTrue("부제 없는 행 높이: ${shareRow.height}px", shareRow.height <= act.dp(48f))
        // 공유 카드 첫 행이 테마 카드보다 위에 있고 첫 화면 안에 들어온다.
        val themeRect = boundsIn(screen, requireTag(act, "settings_theme_card"))
        assertTrue(shareRect.top < themeRect.top)
    }

    // ───────────── 앱 버전 아래 안내 문구 2문단 유지 ─────────────

    @Test
    fun appVersionNotices_stayBelowVersionRow_verbatim() {
        val (_, act) = launchWith("ko")
        clickTag(act, "tab_settings")
        val version = requireTag(act, "app_version") as TextView
        val local = requireTag(act, "local_only_notice") as TextView
        val ads = requireTag(act, "admob_notice") as TextView
        assertEquals("v1.0.3", version.text.toString())
        assertEquals(act.getString(R.string.info_local_notice), local.text.toString())
        assertEquals(act.getString(R.string.info_ad_notice), ads.text.toString())

        layoutAt(act)
        val card = requireTag(act, "settings_about_card")
        val verRect = boundsIn(card, version)
        val localRect = boundsIn(card, local)
        val adsRect = boundsIn(card, ads)
        assertTrue("앱 버전 아래 기기 저장 안내", verRect.bottom <= localRect.top)
        assertTrue("기기 저장 안내 아래 AdMob 안내", localRect.bottom <= adsRect.top)
        assertTrue("AdMob 안내가 카드 안에 있다", adsRect.bottom <= boundsIn(card, card).bottom)
    }

    // ───────────── 10개 언어 모두 같은 규칙 ─────────────

    @Test
    fun allTenLanguages_hideRedundantSubtitles_andKeepEssentialOnes() {
        for (tag in locales) {
            val c = localized(tag)
            val (controller, act) = launchWith(tag)
            try {
                clickTag(act, "tab_settings")
                val texts = allTexts(act)
                for (id in removedKeys) {
                    val s = c.getString(id)
                    assertFalse("$tag: 제거 부제가 보이면 안 된다: $s", texts.contains(s))
                }
                for (id in keptKeys) {
                    val s = c.getString(id)
                    assertTrue("$tag: 유지 설명이 보여야 한다: $s", texts.contains(s))
                }
                for (id in listOf(
                    R.string.settings_share_title, R.string.settings_more_apps_title,
                    R.string.row_contact, R.string.row_privacy, R.string.section_board,
                    R.string.section_game, R.string.info_app_version,
                )) {
                    val s = c.getString(id)
                    assertTrue("$tag: 행 제목 $s", texts.contains(s))
                }
                assertTrue("$tag: 버전", texts.contains("v1.0.3"))
            } finally {
                controller.pause().stop().destroy()
                idle()
            }
        }
    }

    // ───────────── 문의하기 · 앱 정보 화면의 같은 행 ─────────────

    @Test
    fun infoScreen_removesContactAndPrivacySubtitles_keepsEmailAndNotices() {
        val (_, act) = launchWith("ko")
        clickTag(act, "tab_settings")
        clickTag(act, "btn_info_row")
        assertNotNull(findTag(act.window.decorView, "info_screen"))
        val texts = allTexts(act)
        assertFalse("문의 페이지 부제 제거", texts.contains(act.getString(R.string.row_contact_sub)))
        assertFalse("개인정보처리방침 부제 제거", texts.contains(act.getString(R.string.row_privacy_sub)))
        for (label in listOf("문의하기 · 앱 정보", "문의 페이지", "개인정보처리방침")) {
            assertTrue("텍스트 $label", texts.contains(label))
        }
        assertTrue(texts.contains("psdus"))
        assertTrue(texts.contains("psdus0331@gmail.com"))
        assertTrue(texts.contains(act.getString(R.string.info_local_notice)))
        assertTrue(texts.contains(act.getString(R.string.info_ad_notice)))
    }

    // ───────────── 버전 · Rule 13/14/15 유지 ─────────────

    @Test
    fun versionBumped_andRule13to15RemainIntact() {
        assertEquals("1.0.3", BuildConfig.VERSION_NAME)
        assertEquals(4, BuildConfig.VERSION_CODE)
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("v1.0.3", ctx.getString(R.string.app_version_label))

        val (_, act) = launchWith("ko")
        // Rule 15: 헤더에는 제목만 있고 i·문의 버튼이 없다.
        for (tab in listOf("tab_game", "tab_records", "tab_settings")) {
            clickTag(act, tab)
            val header = requireTag(act, "header_row") as ViewGroup
            assertEquals("$tab: 헤더 자식은 제목 하나", 1, header.childCount)
            val headerTexts = ArrayList<String>()
            collectTexts(header, headerTexts)
            assertFalse("$tab: 헤더 i 없음", headerTexts.contains("i"))
            assertFalse("$tab: 헤더 문의 버튼 없음", headerTexts.any { it.contains("문의") })
            assertNull("$tab: btn_info 없음", findTag(act.window.decorView, "btn_info"))
        }
        // Rule 14: 설정 탭 제일 위 카드는 공유 카드.
        clickTag(act, "tab_settings")
        val screen = requireTag(act, "settings_screen") as LinearLayout
        val tags = (0 until screen.childCount).map { (screen.getChildAt(it).tag as? String) ?: "" }
        val shareIndex = tags.indexOf("settings_share_card")
        assertTrue("공유 카드가 있다: $tags", shareIndex >= 0)
        for (i in 0 until shareIndex) {
            assertFalse("공유 카드 앞에 다른 카드가 없다: ${tags[i]}", tags[i].endsWith("_card"))
        }
        // Rule 13: 광고는 전체이용가(G 등급) 상한.
        assertEquals(RequestConfiguration.MAX_AD_CONTENT_RATING_G, act.adRequestConfiguration().maxAdContentRating)

        // Rule 16 대상 문자열은 리소스에서 지우지 않는다(10개 언어 키 일치 유지).
        val names = R.string::class.java.declaredFields
            .filter { it.type == Int::class.javaPrimitiveType }
            .map { it.name }
        for (key in listOf(
            "settings_subtitle", "settings_share_sub", "settings_more_apps_sub",
            "row_contact_sub", "row_privacy_sub",
        )) {
            assertTrue("리소스 키 유지: $key", names.contains(key))
        }
    }
}
