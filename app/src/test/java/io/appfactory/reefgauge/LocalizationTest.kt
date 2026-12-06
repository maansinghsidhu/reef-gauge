package io.appfactory.reefgauge

import android.content.Context
import android.view.View
import androidx.test.core.app.ApplicationProvider
import io.appfactory.reefgauge.platform.AppLocaleManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [31])
class LocalizationTest {
    private val appContext: Context
        get() = ApplicationProvider.getApplicationContext()

    @Test
    fun supportedLocalesContainAllThirteenLanguages() {
        val tags = AppLocaleManager.supportedLocales.map { it.languageTag }
        assertEquals(
            listOf("en", "es", "pt-BR", "fr", "de", "it", "ja", "ko", "zh-CN", "hi", "id", "tr", "ar"),
            tags,
        )
    }

    @Test
    fun normalizeSupportedTagHandlesLegacyIndonesianAndRegionFallbacks() {
        assertEquals("id", AppLocaleManager.normalizeSupportedTag("in"))
        assertEquals("id", AppLocaleManager.normalizeSupportedTag("in-ID"))
        assertEquals("pt-BR", AppLocaleManager.normalizeSupportedTag("pt"))
        assertEquals("zh-CN", AppLocaleManager.normalizeSupportedTag("zh_Hans_CN"))
        assertEquals("ar", AppLocaleManager.normalizeSupportedTag("ar-SA"))
        assertEquals("", AppLocaleManager.normalizeSupportedTag("xx-UNKNOWN"))
    }

    @Test
    fun arabicLocaleEnablesRtlLayoutDirectionAndLoadsTranslatedStrings() {
        val enContext = AppLocaleManager.createLocalizedContext(appContext, "en")
        val arContext = AppLocaleManager.createLocalizedContext(appContext, "ar")

        assertEquals(View.LAYOUT_DIRECTION_RTL, arContext.resources.configuration.layoutDirection)
        val enSettings = enContext.getString(R.string.nav_settings)
        val arSettings = arContext.getString(R.string.nav_settings)
        assertTrue(arSettings.isNotBlank())
        assertNotEquals(enSettings, arSettings)
    }

    @Test
    fun allTwelveTargetLocalesResolveCoreStringsWithoutFormatErrors() {
        val enContext = AppLocaleManager.createLocalizedContext(appContext, "en")
        val enSettings = enContext.getString(R.string.nav_settings)
        val enCycleHeadline = enContext.getString(R.string.cycle_cycled_headline)
        val enAdvisorHeadline = enContext.getString(R.string.advisor_headline_optimal)
        for (locale in AppLocaleManager.supportedLocales.filter { it.languageTag != "en" }) {
            val localized = AppLocaleManager.createLocalizedContext(appContext, locale.languageTag)
            val appName = localized.getString(R.string.app_name)
            val settingsTitle = localized.getString(R.string.nav_settings)
            val langTitle = localized.getString(R.string.settings_language_title)
            val cycleHeadline = localized.getString(R.string.cycle_cycled_headline)
            val advisorHeadline = localized.getString(R.string.advisor_headline_optimal)
            val summary = localized.getString(
                R.string.advisor_summary_format,
                "Tank",
                localized.getString(R.string.tank_type_planted_high_tech),
                95,
                localized.getString(R.string.cycle_cycled),
                "0.0",
                "0.0",
                "12.0",
                "6.8",
            )
            assertFalse("Blank app_name for ${locale.languageTag}", appName.isBlank())
            assertFalse("Blank nav_settings for ${locale.languageTag}", settingsTitle.isBlank())
            assertFalse("Blank settings_language_title for ${locale.languageTag}", langTitle.isBlank())
            assertNotEquals("Untranslated nav_settings for ${locale.languageTag}", enSettings, settingsTitle)
            assertNotEquals(
                "Untranslated cycle_cycled_headline for ${locale.languageTag}",
                enCycleHeadline,
                cycleHeadline,
            )
            assertNotEquals(
                "Untranslated advisor_headline_optimal for ${locale.languageTag}",
                enAdvisorHeadline,
                advisorHeadline,
            )
            assertTrue("Blank formatted advisor summary for ${locale.languageTag}", summary.isNotBlank())
        }
    }
}
