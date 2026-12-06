package com.ahmedelemam.justdo.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ahmedelemam.justdo.core.designsystem.icon.JustDoIcons
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoRadius
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTheme
import com.ahmedelemam.justdo.core.designsystem.theme.cardElevation
import com.ahmedelemam.justdo.core.model.AppLanguage
import java.util.Locale

/** The language's name in its own language ("Deutsch", "العربية"): never translated, so anyone can find theirs. */
fun AppLanguage.nativeName(): String {
    val locale = Locale.forLanguageTag(tag)
    return locale.getDisplayLanguage(locale).replaceFirstChar { it.titlecase(locale) }
}

/** The language's name in the app's current language ("German" in English, "ألمانية" in Arabic). */
@Composable
@ReadOnlyComposable
fun AppLanguage.localizedName(): String {
    val current = currentLocale()
    return Locale.forLanguageTag(tag).getDisplayLanguage(current).replaceFirstChar { it.titlecase(current) }
}

/** Two letters in the language's own script for the tile (no flags: a language isn't a country). */
val AppLanguage.badge: String
    get() = when (this) {
        AppLanguage.ENGLISH -> "En"
        AppLanguage.ARABIC -> "ع"
        AppLanguage.FRENCH -> "Fr"
        AppLanguage.GERMAN -> "De"
        AppLanguage.SPANISH -> "Es"
        AppLanguage.RUSSIAN -> "Ру"
        AppLanguage.UKRAINIAN -> "Ук"
    }

/** A language in a list: its own name on top, its name in the current language underneath. */
@Composable
fun LanguageOption(
    language: AppLanguage,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SelectableOption(
        title = language.nativeName(),
        subtitle = language.localizedName(),
        selected = selected,
        onClick = onClick,
        modifier = modifier,
    ) { Text(language.badge, style = JustDoTheme.type.label.copy(fontWeight = FontWeight.ExtraBold), color = it) }
}

/** Card row with a leading tile and a radio tick. Selection is ink, as everywhere in justDo. */
@Composable
fun SelectableOption(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tileContent: @Composable (contentColor: Color) -> Unit,
) {
    val colors = JustDoTheme.colors
    val shape = JustDoRadius.lg
    Row(
        modifier = modifier
            .fillMaxWidth()
            .cardElevation(colors, shape)
            .clip(shape)
            .background(colors.surface)
            .border(2.dp, if (selected) colors.ink else Color.Transparent, shape)
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val tileContentColor = if (selected) colors.primaryInk else colors.inkMuted
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(JustDoRadius.md)
                .background(if (selected) colors.primarySoft else colors.surfaceSunken),
            contentAlignment = Alignment.Center,
        ) { tileContent(tileContentColor) }
        Column(Modifier.weight(1f)) {
            Text(title, style = JustDoTheme.type.title, color = colors.ink, maxLines = 1)
            Text(subtitle, style = JustDoTheme.type.caption, color = colors.inkMuted, maxLines = 1)
        }
        if (selected) {
            Box(
                Modifier.size(24.dp).clip(CircleShape).background(colors.ink),
                contentAlignment = Alignment.Center,
            ) { Icon(JustDoIcons.Check, contentDescription = null, tint = colors.surface, modifier = Modifier.size(14.dp)) }
        } else {
            Box(Modifier.size(24.dp).border(2.dp, colors.controlBorder, CircleShape))
        }
    }
}
