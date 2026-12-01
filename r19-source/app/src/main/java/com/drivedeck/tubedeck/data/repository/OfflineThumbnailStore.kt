package com.drivedeck.tubedeck.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import com.drivedeck.tubedeck.data.model.OfflineMedia
import java.io.File
import java.security.MessageDigest

/** Local frame recovery with bounded, serialized decoder use and atomic cache publication. */
internal object OfflineThumbnailStore {
    private fun validImage(file: File): Boolean {
        if (!file.isFile || file.length() == 0L) return false
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        return bounds.outWidth > 0 && bounds.outHeight > 0
    }

    @Synchronized
    fun preview(context: Context, media: OfflineMedia): File? {
        if (media.isAudioOnly || media.mediaUri.isBlank()) return null
        val dir = File(context.applicationContext.filesDir, "mytube_thumbnails")
        if (!dir.isDirectory && !dir.mkdirs()) return null
        val key = MessageDigest.getInstance("SHA-256")
            .digest("r5:${media.id}:${media.mediaUri}:${media.fileSizeBytes}:${media.downloadDate}".toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }.take(32)
        val result = File(dir, "$key.jpg")
        if (runCatching { validImage(result) }.getOrDefault(false)) {
            result.setLastModified(System.currentTimeMillis())
            return result
        }
        val tmp = File(dir, "$key.pending")
        val retriever = runCatching { MediaMetadataRetriever() }.getOrNull() ?: return null
        return try {
            val uri = Uri.parse(media.mediaUri)
            when (uri.scheme) {
                "file" -> retriever.setDataSource(uri.path ?: return null)
                "content" -> retriever.setDataSource(context, uri)
                null -> retriever.setDataSource(media.mediaUri)
                else -> return null // never download remote video for a local preview
            }
            val durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull()?.coerceAtLeast(0L) ?: 0L
            val durationUs = durationMs.coerceAtMost(Long.MAX_VALUE / 1000) * 1000
            val times = listOf(if (durationUs > 0) minOf(durationUs / 3, 5_000_000L) else 1_000_000L,
                0L, durationUs / 2, -1L).distinct()
            var frame: Bitmap? = null
            for (time in times) {
                frame = runCatching {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1)
                        retriever.getScaledFrameAtTime(time, MediaMetadataRetriever.OPTION_CLOSEST_SYNC, 480, 270)
                    else retriever.getFrameAtTime(time, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                }.getOrNull()
                if (frame == null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                    frame = runCatching { retriever.getFrameAtTime(time, MediaMetadataRetriever.OPTION_CLOSEST_SYNC) }.getOrNull()
                }
                if (frame != null) break
            }
            val bitmap = frame ?: return null
            try {
                val scale = minOf(1f, 480f / bitmap.width, 270f / bitmap.height)
                val resized = if (scale < 1f) Bitmap.createScaledBitmap(bitmap,
                    (bitmap.width * scale).toInt().coerceAtLeast(1),
                    (bitmap.height * scale).toInt().coerceAtLeast(1), true) else bitmap
                try {
                    tmp.outputStream().buffered().use { stream ->
                        check(resized.compress(Bitmap.CompressFormat.JPEG, 83, stream))
                    }
                    if (!validImage(tmp)) return null
                    if (result.exists() && !result.delete()) return null
                    if (!tmp.renameTo(result)) return null
                    result
                } finally { if (resized !== bitmap) resized.recycle() }
            } finally { bitmap.recycle() }
        } catch (_: Exception) {
            null
        } catch (_: OutOfMemoryError) {
            null
        } finally {
            runCatching { retriever.release() }
            if (tmp.exists()) tmp.delete()
            runCatching {
                val candidates = dir.listFiles { f -> f.extension == "jpg" }.orEmpty()
                if (candidates.size > 500) candidates.sortedBy { it.lastModified() }
                    .take(candidates.size - 500).forEach { it.delete() }
            }
        }
    }
}
