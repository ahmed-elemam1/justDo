package com.ahmedelemam.justdo.core.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.ahmedelemam.justdo.core.designsystem.icon.JustDoIcons
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoRadius
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTheme
import com.ahmedelemam.justdo.core.designsystem.theme.cardElevation
import com.ahmedelemam.justdo.core.model.ProfilePhoto
import java.io.File

/**
 * Its own FileProvider subclass (not androidx's class directly), so it can never clash with
 * another library's FileProvider entry when manifests are merged.
 */
class ProfilePhotoFileProvider : FileProvider(R.xml.core_ui_file_paths)

/** Gallery and camera launchers. Kept on the screen (not the sheet) so results arrive after the sheet closes. */
@Stable
class PhotoActions(
    val canTakePhoto: Boolean,
    val choose: () -> Unit,
    val take: () -> Unit,
)

@Composable
fun rememberPhotoActions(onPhotoPicked: (String) -> Unit): PhotoActions {
    val context = LocalContext.current
    // Survives process death while the camera app is in front.
    var pendingCameraUri by rememberSaveable { mutableStateOf<String?>(null) }

    // The system photo picker: no storage permission needed, and the user only shares the one image.
    val pick = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { onPhotoPicked(it.toString()) }
    }
    // The camera app writes into a file we own; no CAMERA permission needed for this intent.
    val take = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { saved ->
        pendingCameraUri?.takeIf { saved }?.let(onPhotoPicked)
        pendingCameraUri = null
    }
    val canTakePhoto = remember { context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY) }

    return remember(pick, take, canTakePhoto) {
        PhotoActions(
            canTakePhoto = canTakePhoto,
            choose = { pick.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
            take = {
                val uri = cameraCaptureUri(context)
                pendingCameraUri = uri.toString()
                try {
                    take.launch(uri)
                } catch (e: ActivityNotFoundException) {
                    pendingCameraUri = null // no camera app installed
                }
            },
        )
    }
}

private fun cameraCaptureUri(context: Context): Uri {
    val file = File(File(context.cacheDir, "camera").apply { mkdirs() }, "capture.jpg")
    return FileProvider.getUriForFile(context, "${context.packageName}.photo.fileprovider", file)
}

/** The Iris avatar with a small camera badge; tapping either opens the photo options. Used on Profile and in onboarding. */
@Composable
fun EditableAvatar(
    name: String?,
    photo: ProfilePhoto?,
    onEditPhoto: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
) {
    val colors = JustDoTheme.colors
    val label = stringResource(R.string.core_ui_photo_change)
    Box(modifier) {
        ProfileAvatar(
            photo = photo,
            name = name,
            size = size,
            emphasized = true,
            onClick = onEditPhoto,
            onClickLabel = label,
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(if (size < 56.dp) 20.dp else 24.dp)
                .cardElevation(colors, CircleShape)
                .clip(CircleShape)
                .background(colors.surface)
                .clickable(role = Role.Button, onClickLabel = label, onClick = onEditPhoto),
            contentAlignment = Alignment.Center,
        ) {
            Icon(JustDoIcons.Camera, contentDescription = null, tint = colors.ink, modifier = Modifier.size(if (size < 56.dp) 12.dp else 14.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotoSheet(
    hasPhoto: Boolean,
    canTakePhoto: Boolean,
    onChoose: () -> Unit,
    onTake: () -> Unit,
    onRemove: () -> Unit,
    onDismiss: () -> Unit,
    onChooseAvatar: (() -> Unit)? = null,
) {
    val colors = JustDoTheme.colors
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = colors.surface,
        scrimColor = colors.ink.copy(alpha = 0.48f),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.core_ui_photo_title),
                style = JustDoTheme.type.titleLarge,
                color = colors.ink,
                modifier = Modifier.padding(bottom = 6.dp).semantics { heading() },
            )
            SheetOption(JustDoIcons.Image, stringResource(R.string.core_ui_photo_gallery), onChoose)
            if (canTakePhoto) SheetOption(JustDoIcons.Camera, stringResource(R.string.core_ui_photo_camera), onTake)
            if (onChooseAvatar != null) {
                SheetOption(JustDoIcons.User, stringResource(R.string.core_ui_avatar_title), onChooseAvatar) {
                    // A peek at the set: three overlapping avatars
                    Box {
                        listOf("m01", "f01", "m04").mapNotNull(::avatarById).forEachIndexed { i, art ->
                            AvatarImage(art, Modifier.padding(start = (20 * i).dp).size(30.dp).border(2.dp, colors.bg, CircleShape))
                        }
                    }
                }
            }
            if (hasPhoto) SheetOption(JustDoIcons.Trash, stringResource(R.string.core_ui_photo_remove), onRemove, destructive = true)
        }
    }
}

@Composable
private fun SheetOption(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    destructive: Boolean = false,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = JustDoTheme.colors
    val content = if (destructive) colors.dangerInk else colors.ink
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(JustDoRadius.lg)
            .background(if (destructive) colors.dangerSoft else colors.bg)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(22.dp))
        Text(label, style = JustDoTheme.type.body.copy(fontWeight = FontWeight.SemiBold), color = content, modifier = Modifier.weight(1f))
        trailing?.invoke()
    }
}
