package com.ahmedelemam.justdo.core.model

/** What the user's circle shows: their own photo, or one of the built-in avatars. Never both. */
sealed interface ProfilePhoto {
    /** A local file, plus a version that changes on every update so screens reload it. */
    data class Image(val path: String, val version: Long) : ProfilePhoto

    /** A built-in avatar, by its stable id ("m01" … "f08"); the artwork lives in core:ui. */
    data class Avatar(val id: String) : ProfilePhoto
}
