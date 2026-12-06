package com.ahmedelemam.justdo.core.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTheme

/** One built-in avatar: vector artwork plus a name TalkBack reads ("Developer", "Nurse"). */
@Immutable
data class AvatarArt(val id: String, @DrawableRes val drawable: Int, @StringRes val label: Int)

/**
 * The avatars, in picker order. Ids are what we store, so never reuse or rename one; to retire an
 * avatar keep its entry (or map the old id to a new one) so existing users don't lose their choice.
 */
val AvatarCatalog: List<AvatarArt> = listOf(
    AvatarArt("m01", R.drawable.core_ui_avatar_m01, R.string.core_ui_avatar_m01),
    AvatarArt("m02", R.drawable.core_ui_avatar_m02, R.string.core_ui_avatar_m02),
    AvatarArt("m03", R.drawable.core_ui_avatar_m03, R.string.core_ui_avatar_m03),
    AvatarArt("m04", R.drawable.core_ui_avatar_m04, R.string.core_ui_avatar_m04),
    AvatarArt("m05", R.drawable.core_ui_avatar_m05, R.string.core_ui_avatar_m05),
    AvatarArt("m06", R.drawable.core_ui_avatar_m06, R.string.core_ui_avatar_m06),
    AvatarArt("m07", R.drawable.core_ui_avatar_m07, R.string.core_ui_avatar_m07),
    AvatarArt("m08", R.drawable.core_ui_avatar_m08, R.string.core_ui_avatar_m08),
    AvatarArt("f01", R.drawable.core_ui_avatar_f01, R.string.core_ui_avatar_f01),
    AvatarArt("f02", R.drawable.core_ui_avatar_f02, R.string.core_ui_avatar_f02),
    AvatarArt("f03", R.drawable.core_ui_avatar_f03, R.string.core_ui_avatar_f03),
    AvatarArt("f04", R.drawable.core_ui_avatar_f04, R.string.core_ui_avatar_f04),
    AvatarArt("f05", R.drawable.core_ui_avatar_f05, R.string.core_ui_avatar_f05),
    AvatarArt("f06", R.drawable.core_ui_avatar_f06, R.string.core_ui_avatar_f06),
    AvatarArt("f07", R.drawable.core_ui_avatar_f07, R.string.core_ui_avatar_f07),
    AvatarArt("f08", R.drawable.core_ui_avatar_f08, R.string.core_ui_avatar_f08),
)

fun avatarById(id: String): AvatarArt? = AvatarCatalog.firstOrNull { it.id == id }

/** The artwork on its circle: white in light mode, the surface colour in dark. Fills [modifier]'s size. */
@Composable
fun AvatarImage(art: AvatarArt, modifier: Modifier = Modifier) {
    Box(modifier.clip(CircleShape).background(JustDoTheme.colors.surface)) {
        Image(
            painter = painterResource(art.drawable),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
    }
}
