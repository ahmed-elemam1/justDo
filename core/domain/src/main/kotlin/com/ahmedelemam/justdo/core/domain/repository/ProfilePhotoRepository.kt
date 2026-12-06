package com.ahmedelemam.justdo.core.domain.repository

import com.ahmedelemam.justdo.core.model.ProfilePhoto
import kotlinx.coroutines.flow.Flow

interface ProfilePhotoRepository {
    /** null until the user picks a photo or an avatar. */
    val photo: Flow<ProfilePhoto?>

    /** Copies the image at [uri] (gallery or camera) into the app, cropped square, replacing any avatar. False if it can't be read. */
    suspend fun setPhoto(uri: String): Boolean

    /** Shows a built-in avatar instead of a photo (the photo file is deleted). */
    suspend fun setAvatar(id: String)

    /** Back to the initial: removes the photo or the avatar. */
    suspend fun removePhoto()
}
