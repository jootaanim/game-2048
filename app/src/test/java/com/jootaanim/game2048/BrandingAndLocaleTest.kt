package com.jootaanim.game2048

import android.content.Context
import android.content.res.Configuration
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.xmlpull.v1.XmlPullParser
import java.io.File
import java.util.Locale

/**
 * 10개 언어 리소스 · 금지 브랜드 표기 0건 · locales_config · AdMob ID(디버그 테스트/릴리스 실제) 검증.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class BrandingAndLocaleTest {

    private val locales = listOf("en", "ko", "ja", "zh-TW", "es", "pt-BR", "de", "fr", "id", "vi")
    private val banned = listOf("\uD1A0\uC2A4", "to" + "ss", "\uD53C\uD06C", "pic" + "kle")

    @Before
    fun setUp() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        ctx.getSharedPreferences(Game2048Store.PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
        AppCompatDelegateShim.reset()
    }

    @After
    fun tearDown() {
        AppCompatDelegateShim.reset()
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        ctx.getSharedPreferences(Game2048Store.PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
    }

    /** 테스트 사이 야간 모드 기본값을 되돌린다. */
    private object AppCompatDelegateShim {
        fun reset() {
            try {
                androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(
                    androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
                )
            } catch (_: Throwable) {
            }
        }
    }

    private fun idle(rounds: Int = 2) {
        repeat(rounds) { shadowOf(Looper.getMainLooper()).idle() }
    }

    private fun localized(tag: String): Context {
        val base = ApplicationProvider.getApplicationContext<Context>()
        val config = Configuration(base.resources.configuration)
        config.setLocale(Locale.forLanguageTag(tag))
        return base.createConfigurationContext(config)
    }

    private fun resDir(): File {
        val candidates = listOf(File("src/main/res"), File("app/src/main/res"))
        return candidates.firstOrNull { it.isDirectory } ?: error("res dir not found")
    }

    private fun projectDir(): File {
        val candidates = listOf(File("."), File(".."), File("../.."))
        return candidates.map { it.absoluteFile }
            .first { File(it, "app/src/main").isDirectory || File(it, "docs").isDirectory }
    }

    private fun containsBanned(text: String): Boolean {
        val low = text.lowercase()
        return banned.any { low.contains(it) }
    }

    private fun collectTexts(v: View, out: MutableList<String>) {
        if (v is TextView && !v.text.isNullOrEmpty()) out.add(v.text.toString())
        if (v is ViewGroup) for (i in 0 until v.childCount) collectTexts(v.getChildAt(i), out)
    }

    // ───────────── 금지 브랜드 표기 0건 ─────────────

    @Test
    fun noBannedBranding_inAnyLocaleStringResource() {
        val stringFields = R.string::class.java.declaredFields.map { it.getInt(null) as Int }
        assertTrue("문자열 리소스가 충분히 많다 (${stringFields.size})", stringFields.size >= 70)
        val hits = ArrayList<String>()
        for (tag in locales) {
            val c = localized(tag)
            for (id in stringFields) {
                val value = runCatching { c.getString(id) }.getOrNull() ?: continue
                if (containsBanned(value)) hits.add("$tag: $value")
            }
        }
        assertTrue("금지 브랜드 표기 흔적: $hits", hits.isEmpty())
    }

    @Test
    fun noBannedBranding_inResXmlDocsReadmeToolsAndStoreTexts() {
        val hits = ArrayList<String>()
        val res = resDir()
        res.walkTopDown().filter { it.isFile && it.extension == "xml" }.forEach { f ->
            if (containsBanned(f.readText(Charsets.UTF_8))) hits.add(f.path)
        }
        val root = projectDir()
        val extras = listOf(
            File(root, "docs/index.html"),
            File(root, "docs/contact.html"),
            File(root, "docs/privacy-policy.html"),
            File(root, "README.md"),
            File(root, "tools/gen_assets.py"),
            File(root, "tools/gen_feature.py"),
            File(root, "tools/gen_strings.py"),
            File(root, "tools/playstore_listings_10lang.py"),
            File("/workspace/downloads/game-2048-store-v1.0.0/playstore_listings_10lang.json"),
            File("/workspace/downloads/game-2048-store-v1.0.0/playstore_listings_10lang.md"),
            File("/workspace/downloads/game-2048-store-v1.0.0/NOTES.md"),
        )
        for (f in extras) {
            if (f.isFile && containsBanned(f.readText(Charsets.UTF_8))) hits.add(f.path)
        }
        // 소스 코드에도 없다
        val src = File(root, "app/src/main/java")
        if (src.isDirectory) {
            src.walkTopDown().filter { it.isFile && it.extension == "kt" }.forEach { f ->
                if (containsBanned(f.readText(Charsets.UTF_8))) hits.add(f.path)
            }
        }
        assertTrue("금지 브랜드 표기 흔적: $hits", hits.isEmpty())
    }

    // ───────────── 10개 언어 ─────────────

    @Test
    fun allTenLocales_appNameAndCoreStringsTranslated() {
        val expectedNames = mapOf(
            "en" to "Simple 2048",
            "ko" to "초간단 2048",
            "ja" to "シンプル 2048",
            "zh-TW" to "簡易 2048",
            "es" to "2048 Simple",
            "pt-BR" to "2048 Simples",
            "de" to "Einfaches 2048",
            "fr" to "2048 Simple",
            "id" to "2048 Sederhana",
            "vi" to "2048 Đơn Giản",
        )
        val en = localized("en")
        val ko = localized("ko")
        val translatedIds = listOf(
            R.string.tab_game, R.string.tab_settings,
            R.string.game_subtitle, R.string.game_goal, R.string.btn_undo, R.string.btn_new_game,
            R.string.win_title, R.string.gameover_title,
            R.string.btn_continue, R.string.section_board, R.string.section_theme, R.string.section_game,
            R.string.stat_best_score, R.string.stat_best_tile, R.string.stat_play_count,
            R.string.stat_clear_count, R.string.btn_clear_records, R.string.records_subtitle,
            R.string.sound_label, R.string.info_title,
        )
        for ((tag, expected) in expectedNames) {
            val c = localized(tag)
            assertEquals("app_name $tag", expected, c.getString(R.string.app_name))
            assertTrue("app_name <= 30자 $tag", c.getString(R.string.app_name).length <= 30)
            for (id in listOf(
                R.string.tab_game, R.string.tab_records, R.string.tab_settings, R.string.game_subtitle,
                R.string.game_goal, R.string.score_label, R.string.best_label, R.string.btn_undo,
                R.string.undo_with_count, R.string.btn_new_game, R.string.undo_empty, R.string.undo_done,
                R.string.dialog_new_game_title, R.string.dialog_new_game_msg, R.string.btn_start,
                R.string.win_title, R.string.win_msg, R.string.btn_continue, R.string.gameover_title,
                R.string.gameover_msg, R.string.records_subtitle, R.string.stat_best_score,
                R.string.stat_best_tile, R.string.stat_play_count, R.string.stat_clear_count,
                R.string.current_chip, R.string.btn_clear_records, R.string.dialog_clear_records_title,
                R.string.dialog_clear_records_msg, R.string.toast_records_cleared, R.string.records_footnote,
                R.string.settings_subtitle, R.string.section_board, R.string.board_size_format,
                R.string.board_hint, R.string.board_changed_format, R.string.section_game,
                R.string.vibration_label, R.string.vibration_sub, R.string.sound_label, R.string.sound_sub,
                R.string.section_theme, R.string.theme_system, R.string.theme_light, R.string.theme_dark,
                R.string.section_language, R.string.language_label, R.string.language_system,
                R.string.dialog_language_title, R.string.section_about, R.string.row_info,
                R.string.row_contact, R.string.row_privacy, R.string.info_title, R.string.info_local_notice,
                R.string.info_ad_notice, R.string.info_operator, R.string.info_email,
                R.string.btn_send_email, R.string.btn_copy_email, R.string.btn_change, R.string.btn_cancel,
                R.string.btn_ok, R.string.btn_info_desc, R.string.back_desc,
                R.string.privacy_policy_url, R.string.contact_url, R.string.admob_banner_unit_id,
            )) {
                assertTrue("non-blank $tag id=$id", c.getString(id).isNotBlank())
            }
            // 번역되면 안 되는 값
            assertEquals("v1.0.3", c.getString(R.string.app_version_label))
            assertEquals("psdus", c.getString(R.string.info_operator_value))
            assertEquals("psdus0331@gmail.com", c.getString(R.string.info_email_value))
            assertEquals("https://jootaanim.github.io/game-2048/privacy-policy.html", c.getString(R.string.privacy_policy_url))
            assertEquals("https://jootaanim.github.io/game-2048/contact.html", c.getString(R.string.contact_url))
            assertEquals("4 × 4", c.getString(R.string.board_size_format, 4, 4))
            assertTrue(c.getString(R.string.undo_with_count, 3).contains("3"))

            if (tag != "en") {
                for (id in translatedIds) {
                    assertFalse("translated $tag id=$id", c.getString(id) == en.getString(id))
                }
            }
            if (tag != "ko") {
                assertFalse("app_name differs from ko $tag", c.getString(R.string.app_name) == ko.getString(R.string.app_name))
            }
        }
        // 지원하지 않는 언어(예: 러시아어)는 영어로 폴백
        assertEquals("Simple 2048", localized("ru").getString(R.string.app_name))
        assertEquals("Game", localized("ru").getString(R.string.tab_game))
    }

    @Test
    fun localeXmlFiles_coverSameKeysAsDefault() {
        val res = resDir()
        val untranslated = setOf(
            "privacy_policy_url", "contact_url", "play_store_url", "developer_apps_url",
            "admob_banner_unit_id", "app_version_label", "info_operator_value", "info_email_value",
        )
        val defaultKeys = stringKeys(File(res, "values/strings.xml")) - untranslated
        assertEquals("기본 문자열 87개", 87, defaultKeys.size)
        val dirs = listOf(
            "values-ko", "values-ja", "values-zh-rTW", "values-es", "values-pt-rBR",
            "values-de", "values-fr", "values-in", "values-vi",
        )
        for (d in dirs) {
            val f = File(res, "$d/strings.xml")
            assertTrue("$d exists", f.isFile)
            assertEquals("$d has same keys", defaultKeys, stringKeys(f))
        }
    }

    private fun stringKeys(file: File): Set<String> {
        val out = HashSet<String>()
        val p = android.util.Xml.newPullParser()
        file.inputStream().use { input ->
            p.setInput(input, "utf-8")
            var ev = p.eventType
            while (ev != XmlPullParser.END_DOCUMENT) {
                if (ev == XmlPullParser.START_TAG && p.name == "string") {
                    p.getAttributeValue(null, "name")?.let { out.add(it) }
                }
                ev = p.next()
            }
        }
        return out
    }

    @Test
    fun localesConfig_listsAllTenSupportedLanguages() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val parser = ctx.resources.getXml(R.xml.locales_config)
        val tags = ArrayList<String>()
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG && parser.name == "locale") {
                parser.getAttributeValue("http://schemas.android.com/apk/res/android", "name")?.let { tags.add(it) }
            }
            event = parser.next()
        }
        assertEquals(10, tags.size)
        assertTrue(tags.containsAll(locales))
    }

    // ───────────── 기기 언어별 화면 · 앱 내 언어 전환 ─────────────

    private fun launchWith(tag: String): MainActivity {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val prefs = ctx.getSharedPreferences(Game2048Store.PREFS_NAME, Context.MODE_PRIVATE)
        if (tag.isEmpty()) prefs.edit().remove(Game2048Store.KEY_LANGUAGE).commit()
        else prefs.edit().putString(Game2048Store.KEY_LANGUAGE, tag).commit()
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        idle()
        return controller.get()
    }

    @Test
    @Config(sdk = [35], qualifiers = "ko")
    fun inAppLanguage_japanese_zhTW_vietnamese_showTranslatedUi() {
        val ja = launchWith("ja")
        val jaTexts = ArrayList<String>()
        collectTexts(ja.window.decorView, jaTexts)
        assertTrue(jaTexts.contains("シンプル 2048"))
        assertTrue(jaTexts.contains("ゲーム"))
        assertTrue(jaTexts.contains("記録"))
        assertTrue(jaTexts.contains("設定"))
        assertTrue(jaTexts.contains("新しいゲーム"))

        val vi = launchWith("vi")
        val viTexts = ArrayList<String>()
        collectTexts(vi.window.decorView, viTexts)
        assertTrue(viTexts.contains("2048 Đơn Giản"))
        assertTrue(viTexts.contains("Trò chơi"))
        assertTrue(viTexts.contains("Kỷ lục"))
        assertTrue(viTexts.contains("Cài đặt"))

        val zh = launchWith("zh-TW")
        val zhTexts = ArrayList<String>()
        collectTexts(zh.window.decorView, zhTexts)
        assertTrue(zhTexts.contains("簡易 2048"))
        assertTrue(zhTexts.contains("遊戲"))
        assertTrue(zhTexts.contains("紀錄"))
        assertTrue(zhTexts.contains("設定"))
    }

    @Test
    @Config(sdk = [35], qualifiers = "en-rUS")
    fun deviceEnglish_showsEnglishByDefault() {
        val act = launchWith("")
        val texts = ArrayList<String>()
        collectTexts(act.window.decorView, texts)
        assertTrue(texts.contains("Simple 2048"))
        assertTrue(texts.contains("Game"))
        assertTrue(texts.contains("Records"))
        assertTrue(texts.contains("Settings"))
        assertTrue(texts.contains("New game"))
        assertTrue(texts.contains("Undo"))
        assertTrue(texts.contains("Score"))
    }

    @Test
    @Config(sdk = [35], qualifiers = "ko")
    fun deviceKorean_showsKoreanByDefault() {
        val act = launchWith("")
        val texts = ArrayList<String>()
        collectTexts(act.window.decorView, texts)
        assertTrue(texts.contains("초간단 2048"))
        assertTrue(texts.contains("게임"))
        assertTrue(texts.contains("기록"))
        assertTrue(texts.contains("설정"))
        assertTrue(texts.contains("새 게임"))
        assertTrue(texts.contains("되돌리기"))
    }

    // ───────────── AdMob ID: 디버그 테스트 ID / 릴리스 실제 ID ─────────────

    @Test
    fun admobIds_debugUsesGoogleTestIds_releaseUsesRealIds() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val banner = ctx.getString(R.string.admob_banner_unit_id)
        if (BuildConfig.DEBUG) {
            assertEquals("디버그 빌드는 Google 공식 테스트 배너", "ca-app-pub-3940256099942544/6300978111", banner)
        } else {
            assertEquals("릴리스 빌드는 실제 발급 배너", "ca-app-pub-4656291081553950/4299123336", banner)
        }
        // 소스 설정 파일: 릴리스 앱 ID·배너 ID, 디버그 테스트 앱 ID
        val root = projectDir()
        val gradle = File(root, "app/build.gradle.kts").readText(Charsets.UTF_8)
        assertTrue("릴리스 AdMob 앱 ID", gradle.contains("ca-app-pub-4656291081553950~4791124101"))
        assertTrue("디버그 테스트 AdMob 앱 ID", gradle.contains("ca-app-pub-3940256099942544~3347511713"))
        assertTrue("매니페스트 플레이스홀더", gradle.contains("manifestPlaceholders[\"admobAppId\"]"))
        val manifest = File(root, "app/src/main/AndroidManifest.xml").readText(Charsets.UTF_8)
        assertTrue(manifest.contains("com.google.android.gms.ads.APPLICATION_ID"))
        assertTrue(manifest.contains("\${admobAppId}"))
        assertTrue(manifest.contains("android.permission.VIBRATE"))
        val mainStrings = File(root, "app/src/main/res/values/strings.xml").readText(Charsets.UTF_8)
        assertTrue("릴리스 배너 단위 ID", mainStrings.contains("ca-app-pub-4656291081553950/4299123336"))
        val debugStrings = File(root, "app/src/debug/res/values/strings.xml").readText(Charsets.UTF_8)
        assertTrue("디버그 테스트 배너 단위 ID", debugStrings.contains("ca-app-pub-3940256099942544/6300978111"))
        // 패키지명·버전
        assertEquals("com.jootaanim.game2048", ctx.packageName)
        assertEquals("1.0.3", ctx.getString(R.string.app_version_label).removePrefix("v"))
    }
}
