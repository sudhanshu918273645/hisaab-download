package com.hisaab.app

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import java.util.Locale
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hisaab.app.core.ui.theme.HisaabTheme
import com.hisaab.app.core.update.UpdateHost
import com.hisaab.app.core.util.LanguagePreference
import com.hisaab.app.data.db.dao.SettingDao
import com.hisaab.app.data.repository.SettingsKeys
import com.hisaab.app.feature.onboarding.AppRoot
import com.hisaab.app.feature.onboarding.AppSession
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * Single-activity host. The real navigation graph arrives with the onboarding step;
 * until then this renders the design-system preview so the theme can be verified on a
 * device.
 */
@AndroidEntryPoint
/** FragmentActivity is required by BiometricPrompt; Compose hosting is unchanged. */
class MainActivity : FragmentActivity() {

    @Inject
    lateinit var settings: SettingDao

    override fun attachBaseContext(newBase: Context) {
        val language = LanguagePreference.get(newBase)
        val locale = Locale(language)
        Locale.setDefault(locale)
        val config = Configuration(newBase.resources.configuration)
        config.setLocale(locale)
        super.attachBaseContext(newBase.createConfigurationContext(config))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val storedTheme by settings.observe(SettingsKeys.THEME)
                .collectAsStateWithLifecycle(initialValue = null)
            val darkTheme = when (storedTheme) {
                "light" -> false
                "dark" -> true
                // No explicit choice yet: follow the phone.
                else -> androidx.compose.foundation.isSystemInDarkTheme()
            }
            HisaabTheme(darkTheme = darkTheme) {
                UpdateHost {
                    AppRoot()
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        AppSession.onForeground()
    }

    override fun onStop() {
        AppSession.onBackground()
        super.onStop()
    }
}
