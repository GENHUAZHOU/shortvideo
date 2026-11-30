package com.shortvideo.app.presentation.feed

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillParentMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shortvideo.app.domain.model.FeedTab
import com.shortvideo.app.presentation.common.ErrorContent
import com.shortvideo.app.presentation.common.LoadingContent

/** 首页：推荐 / 关注双 Tab 全屏视频流。 */
@Composable
fun FeedScreen(
    onOpenComments: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: FeedViewModel = hiltViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is FeedEffect.OpenComments -> onOpenComments(effect.videoId)
                is FeedEffect.ShowMessage -> Unit
            }
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = state.tab.ordinal) {
            listOf(FeedTab.RECOMMEND, FeedTab.FOLLOWING).forEachIndexed { index, tab ->
                Tab(
                    selected = state.tab == tab,
                    onClick = { viewModel.onEvent(FeedEvent.SelectTab(tab)) },
                    text = { Text(if (tab == FeedTab.RECOMMEND) "推荐" else "关注") },
                )
            }
        }

        when {
            state.isLoading && state.videos.isEmpty() -> LoadingContent(Modifier.fillMaxSize())

            state.error != null && state.videos.isEmpty() -> ErrorContent(
                message = state.error.orEmpty(),
                onRetry = { viewModel.onEvent(FeedEvent.Refresh) },
            )

            else -> LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(state.videos, key = { it.id }) { video ->
                    VideoCard(
                        video = video,
                        onLike = { viewModel.onEvent(FeedEvent.ToggleLike(it)) },
                        onComment = { viewModel.onEvent(FeedEvent.OpenComments(it)) },
                        onFavorite = { viewModel.onEvent(FeedEvent.ToggleFavorite(it)) },
                        onShare = { viewModel.onEvent(FeedEvent.Share(it)) },
                        modifier = Modifier.fillParentMaxSize(),
                    )
                }
            }
        }
    }
}
