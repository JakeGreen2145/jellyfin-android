package org.jellyfin.mobile.ui.screens.downloads

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.LinearProgressIndicator
import androidx.compose.material.ListItem
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import org.jellyfin.mobile.R
import org.jellyfin.mobile.data.entity.DownloadEntity
import org.jellyfin.mobile.downloads.DownloadProgress
import org.jellyfin.mobile.downloads.DownloadProgressState
import org.jellyfin.mobile.downloads.DownloadsViewModel
import org.jellyfin.sdk.api.client.ApiClient
import org.jellyfin.sdk.api.client.extensions.imageApi
import org.jellyfin.sdk.model.api.ImageType
import org.koin.compose.koinInject

@Composable
fun DownloadsList(
    viewModel: DownloadsViewModel = viewModel(),
    contentPadding: PaddingValues = PaddingValues.Zero,
) {
    val downloads by viewModel.downloads.collectAsState()
    val activeDownloads by viewModel.activeDownloads.collectAsState()
    LazyColumn(
        contentPadding = contentPadding,
    ) {
        items(
            activeDownloads,
            key = DownloadProgress::id,
        ) { download ->
            ActiveDownloadItem(download)
        }

        items(
            downloads,
            key = DownloadEntity::itemId,
        ) { download ->
            DownloadItem(
                download,
                modifier = Modifier.combinedClickable(
                    onClick = { viewModel.playDownload(download) },
                    onLongClick = { viewModel.removeDownload(download) },
                ),
            )
        }
    }
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun ActiveDownloadItem(
    download: DownloadProgress,
    modifier: Modifier = Modifier,
) {
    ListItem(
        modifier = modifier,
        text = {
            Text(
                text = download.title,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
            )
        },
        secondaryText = {
            val state = when (download.state) {
                DownloadProgressState.PREPARING -> stringResource(R.string.download_preparing_state)
                DownloadProgressState.TRANSCODING -> stringResource(R.string.download_transcoding_state)
                DownloadProgressState.DOWNLOADING -> stringResource(R.string.downloading)
            }

            if (download.isDeterminate) {
                Column {
                    Text(
                        text = "$state ${download.progress.toInt()}%",
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 1,
                    )
                    LinearProgressIndicator(progress = download.progress / 100)
                }
            } else {
                Text(
                    text = state,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1,
                )
            }
        },
        singleLineSecondaryText = false,
    )
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun DownloadItem(
    download: DownloadEntity,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val apiClient: ApiClient = koinInject()

    ListItem(
        modifier = modifier,
        text = {
            val name = remember(download.mediaSource.itemId) {
                download.mediaSource.getName(context)
            }
            Text(
                text = name,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
            )
        },
        icon = {
            val maxSize = context.resources.getDimensionPixelSize(R.dimen.movie_thumbnail_list_size)
            val url = remember(download.mediaSource.itemId) {
                apiClient.imageApi.getItemImageUrl(
                    itemId = download.mediaSource.itemId,
                    imageType = ImageType.PRIMARY,
                    maxWidth = maxSize,
                    maxHeight = maxSize,
                )
            }

            AsyncImage(
                model = url,
                placeholder = painterResource(R.drawable.ic_local_movies_white_64),
                fallback = painterResource(R.drawable.ic_local_movies_white_64),
                contentDescription = null,
            )
        },
        secondaryText = {
            val quality = download.mediaSource.downloadQuality
            val details = remember(quality, download.fileSize) {
                listOfNotNull(quality, download.fileSize).joinToString(" - ")
            }
            Text(
                text = details,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
            )
        },
        singleLineSecondaryText = true,
    )
}
