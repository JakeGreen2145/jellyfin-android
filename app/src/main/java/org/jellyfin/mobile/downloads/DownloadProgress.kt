package org.jellyfin.mobile.downloads

import androidx.media3.common.util.Util
import androidx.media3.exoplayer.offline.Download

data class DownloadProgress(
    val id: String,
    val title: String,
    val progress: Float,
    val state: DownloadProgressState,
) {
    val isDeterminate: Boolean
        get() = progress >= 0
}

enum class DownloadProgressState {
    PREPARING,
    TRANSCODING,
    DOWNLOADING,
}

fun Download.toProgress(): DownloadProgress? {
    if (request.data.isEmpty()) return null

    val progress = percentDownloaded.takeUnless { it < 0 } ?: -1f
    val state = when (this.state) {
        Download.STATE_DOWNLOADING -> {
            if (progress <= 0f && request.uri.getQueryParameter("VideoBitRate") != null) {
                DownloadProgressState.TRANSCODING
            } else {
                DownloadProgressState.DOWNLOADING
            }
        }
        Download.STATE_QUEUED,
        Download.STATE_RESTARTING,
        Download.STATE_STOPPED,
        -> DownloadProgressState.PREPARING
        else -> return null
    }

    return DownloadProgress(
        id = request.id,
        title = Util.fromUtf8Bytes(request.data),
        progress = progress,
        state = state,
    )
}
