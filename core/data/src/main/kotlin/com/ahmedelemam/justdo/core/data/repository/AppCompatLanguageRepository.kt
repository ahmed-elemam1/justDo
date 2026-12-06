package com.ahmedelemam.justdo.core.data.repository

import android.content.Context
import android.content.res.Resources
import android.os.Build
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.ahmedelemam.justdo.core.domain.repository.AppLanguageRepository
import com.ahmedelemam.justdo.core.model.AppLanguage
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/**
 * AppCompat's per-app language API: on Android 13+ it hands off to the system (the choice also shows in
 * system Settings › Apps › justDo › Language); on older versions AppCompat stores and applies it itself.
 *
 * Below Android 13, AppCompat only knows the choice once a screen has opened, so a reminder fired in the
 * background would not see it. The choice is mirrored in a tiny preferences file for that case.
 */
internal class AppCompatLanguageRepository @Inject constructor(
    @ApplicationContext context: Context,
) : AppLanguageRepository {

    private val mirror = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun selected(): AppLanguage? {
        val locales = AppCompatDelegate.getApplicationLocales()
        if (!locales.isEmpty) return AppLanguage.fromTag(locales[0]?.toLanguageTag())
        // Android 13+: empty really means "follow the phone" (the user may have reset it in system Settings).
        return if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) AppLanguage.fromTag(mirror.getString(KEY_TAG, null)) else null
    }

    /** The system configuration, untouched by the app's own language. */
    override fun phoneLanguage(): AppLanguage? =
        AppLanguage.fromTag(Resources.getSystem().configuration.locales[0]?.toLanguageTag())

    override fun select(language: AppLanguage?) {
        mirror.edit().apply { if (language == null) remove(KEY_TAG) else putString(KEY_TAG, language.tag) }.commit()
        AppCompatDelegate.setApplicationLocales(
            language?.let { LocaleListCompat.create(it.locale) } ?: LocaleListCompat.getEmptyLocaleList(),
        )
    }

    private companion object {
        const val PREFS_NAME = "app_language"
        const val KEY_TAG = "tag"
    }
}
