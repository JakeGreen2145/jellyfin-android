package org.jellyfin.mobile.downloads

import android.net.Uri
import java.util.Locale

data class DownloadQuality(
    val label: String,
    val maxHeight: Int? = null,
    val videoBitrate: Int? = null,
) {
    val isOriginal: Boolean
        get() = maxHeight == null && videoBitrate == null

    fun applyTo(uri: Uri): Uri {
        if (isOriginal) return uri

        return uri.buildUpon()
            .appendQueryParameter("MaxHeight", requireNotNull(maxHeight).toString())
            .appendQueryParameter("VideoBitRate", requireNotNull(videoBitrate).toString())
            .appendQueryParameter("AudioBitRate", AUDIO_BITRATE.toString())
            .build()
    }

    companion object {
        private const val AUDIO_BITRATE = 192000
        private const val BITRATE_MEGA_BIT = 1_000_000

        val ORIGINAL = DownloadQuality("Original")

        val PRESETS = listOf(
            ORIGINAL,
            DownloadQuality("1080p - ${formatBitrate(8000000)}", maxHeight = 1080, videoBitrate = 8000000),
            DownloadQuality("720p - ${formatBitrate(4000000)}", maxHeight = 720, videoBitrate = 4000000),
            DownloadQuality("480p - ${formatBitrate(1500000)}", maxHeight = 480, videoBitrate = 1500000),
        )

        private fun formatBitrate(bitrate: Int): String {
            val value = bitrate.toDouble() / BITRATE_MEGA_BIT
            return "%.1f".format(Locale.getDefault(), value).removeSuffix(".0") + " Mbps"
        }
    }
}

data class DownloadFileRequest(
    val uri: Uri,
    val title: String,
    val filename: String,
)
