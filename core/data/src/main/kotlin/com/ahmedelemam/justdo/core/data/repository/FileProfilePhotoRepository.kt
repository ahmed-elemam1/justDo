package com.ahmedelemam.justdo.core.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import com.ahmedelemam.justdo.core.datastore.UserPreferencesDataSource
import com.ahmedelemam.justdo.core.domain.repository.ProfilePhotoRepository
import com.ahmedelemam.justdo.core.model.ProfilePhoto
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext
import java.io.File
import java.io.InputStream
import java.time.Clock
import javax.inject.Inject
import kotlin.math.min

/**
 * Keeps one small square JPEG in the app's private files. The original stays where it was:
 * we never hold on to gallery URIs (their read permission expires) or full-size camera shots.
 */
internal class FileProfilePhotoRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val dataSource: UserPreferencesDataSource,
    private val clock: Clock,
) : ProfilePhotoRepository {

    private val file: File get() = File(File(context.filesDir, "profile").apply { mkdirs() }, "avatar.jpg")

    override val photo: Flow<ProfilePhoto?> =
        combine(dataSource.profilePhotoVersion, dataSource.profileAvatar) { version, avatar ->
            avatar?.let(ProfilePhoto::Avatar)
                ?: version?.takeIf { file.exists() }?.let { ProfilePhoto.Image(file.absolutePath, it) }
        }

    override suspend fun setAvatar(id: String) {
        dataSource.setProfileAvatar(id)
        withContext(Dispatchers.IO) { file.delete() } // no stale photo left behind
    }

    override suspend fun setPhoto(uri: String): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val bitmap = decodeSquare(Uri.parse(uri)) ?: return@runCatching false
            // Write to a temp file first so a crash mid-write never leaves a broken avatar.
            val tmp = File(file.parentFile, "avatar.tmp")
            tmp.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it) }
            if (!tmp.renameTo(file)) {
                tmp.copyTo(file, overwrite = true)
                tmp.delete()
            }
            dataSource.setProfilePhotoVersion(clock.millis())
            true
        }.getOrDefault(false)
    }

    override suspend fun removePhoto() {
        withContext(Dispatchers.IO) { file.delete() }
        dataSource.setProfilePhotoVersion(null)
        dataSource.setProfileAvatar(null)
    }

    /** Decodes at a reduced size, fixes camera rotation, crops the centre square and scales it to [SIZE]. */
    private fun decodeSquare(uri: Uri): Bitmap? {
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        // Power-of-two downsampling keeps a 12 MP photo from ever being fully loaded into memory.
        var sample = 1
        while (min(bounds.outWidth, bounds.outHeight) / (sample * 2) >= SIZE) sample *= 2
        val decoded = resolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
        } ?: return null

        val rotation = resolver.openInputStream(uri)?.use(::exifRotation) ?: 0
        val side = min(decoded.width, decoded.height)
        val matrix = Matrix().apply {
            val scale = SIZE.toFloat() / side
            postScale(scale, scale)
            postRotate(rotation.toFloat())
        }
        return Bitmap.createBitmap(decoded, (decoded.width - side) / 2, (decoded.height - side) / 2, side, side, matrix, true)
    }

    private fun exifRotation(stream: InputStream): Int =
        when (ExifInterface(stream).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90
            ExifInterface.ORIENTATION_ROTATE_180 -> 180
            ExifInterface.ORIENTATION_ROTATE_270 -> 270
            else -> 0
        }

    private companion object {
        const val SIZE = 512 // px: sharp at 64dp on a 3x screen, ~50 KB on disk
    }
}
