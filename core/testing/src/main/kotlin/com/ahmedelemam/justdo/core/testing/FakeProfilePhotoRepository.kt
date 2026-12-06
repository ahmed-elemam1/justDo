package com.ahmedelemam.justdo.core.testing

import com.ahmedelemam.justdo.core.domain.repository.ProfilePhotoRepository
import com.ahmedelemam.justdo.core.model.ProfilePhoto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeProfilePhotoRepository(initial: ProfilePhoto? = null) : ProfilePhotoRepository {
    private val state = MutableStateFlow(initial)
    private var version = 0L

    /** Set to false to simulate an unreadable image. */
    var acceptPhotos = true

    override val photo: Flow<ProfilePhoto?> = state
    override suspend fun setPhoto(uri: String): Boolean {
        if (!acceptPhotos) return false
        state.value = ProfilePhoto.Image(path = uri, version = ++version)
        return true
    }
    override suspend fun setAvatar(id: String) { state.value = ProfilePhoto.Avatar(id) }
    override suspend fun removePhoto() { state.value = null }
}
