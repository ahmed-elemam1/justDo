package com.ahmedelemam.justdo.core.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import com.ahmedelemam.justdo.core.designsystem.icon.JustDoIcons
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTheme
import com.ahmedelemam.justdo.core.model.ProfilePhoto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * The user's photo or avatar in a circle; falls back to their initial, then to a person icon.
 * [emphasized]: Iris circle (Profile) vs soft Iris (Home header).
 */
@Composable
fun ProfileAvatar(
    photo: ProfilePhoto?,
    name: String?,
    size: Dp,
    modifier: Modifier = Modifier,
    emphasized: Boolean = false,
    onClick: (() -> Unit)? = null,
    onClickLabel: String? = null,
) {
    val colors = JustDoTheme.colors
    val image = photo as? ProfilePhoto.Image
    // Decoded off the main thread; the version key reloads it as soon as the photo changes.
    val bitmap by produceState<ImageBitmap?>(initialValue = null, image?.path, image?.version) {
        value = image?.let { withContext(Dispatchers.IO) { BitmapFactory.decodeFile(it.path)?.asImageBitmap() } }
    }
    val avatar = (photo as? ProfilePhoto.Avatar)?.let { avatarById(it.id) }
    val content = if (emphasized) colors.onPrimary else colors.primaryInk

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(if (emphasized) colors.primary else colors.primarySoft)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClickLabel = onClickLabel, onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        val decoded = bitmap
        val initial = name?.firstOrNull()?.uppercase()
        when {
            avatar != null -> AvatarImage(avatar, Modifier.fillMaxSize())
            decoded != null -> Image(decoded, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            initial != null -> Text(
                text = initial,
                style = JustDoTheme.type.headline.copy(fontSize = (size.value * 0.4f).sp, fontWeight = FontWeight.ExtraBold),
                color = content,
            )
            else -> Icon(JustDoIcons.User, contentDescription = null, tint = content, modifier = Modifier.size(size * 0.45f))
        }
    }
}
