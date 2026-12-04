package com.shortvideo.app.presentation.feed

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shortvideo.app.presentation.common.ErrorContent
import com.shortvideo.app.presentation.common.LoadingContent

/** 首页：Tab 由服务端一级分类动态下发，支持左右滚动。 */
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
        ScrollableTabRow(
            selectedTabIndex = state.tabs.indexOf(state.tab).coerceAtLeast(0),
            edgePadding = 8.dp,
        ) {
            state.tabs.forEach { tab ->
                Tab(
                    selected = state.tab == tab,
                    onClick = { viewModel.onEvent(FeedEvent.SelectTab(tab)) },
                    text = { Text(tab.name) },
                )
            }
        }

        when {
            state.isLoading && state.videos.isEmpty() -> LoadingContent(Modifier.fillMaxSize())

            state.error != null && state.videos.isEmpty() -> ErrorContent(
                message = state.error.orEmpty(),
                onRetry = { viewModel.onEvent(FeedEvent.Refresh) },
            )

            else -> {
                val listState = rememberLazyListState()
                val shouldLoadMore by remember {
                    derivedStateOf {
                        val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                        lastVisible >= state.videos.lastIndex - 2
                    }
                }
                LaunchedEffect(shouldLoadMore, state.hasMore) {
                    if (shouldLoadMore && state.hasMore && !state.isLoadingMore && !state.isLoading) {
                        viewModel.onEvent(FeedEvent.LoadMore)
                    }
                }
                LazyColumn(modifier = Modifier.fillMaxSize(), state = listState) {
                    items(state.videos, key = { it.id }) { video ->
                        VideoCard(
                            video = video,
                            onLike = { viewModel.onEvent(FeedEvent.ToggleLike(it)) },
                            onComment = { viewModel.onEvent(FeedEvent.OpenComments(it)) },
                            onFavorite = { viewModel.onEvent(FeedEvent.ToggleFavorite(it)) },
                            onShare = { viewModel.onEvent(FeedEvent.Share(it)) },
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    if (state.isLoadingMore) {
                        item {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                }
            }
        }
    }
}
