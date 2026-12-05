package com.shortvideo.app.presentation.feed

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shortvideo.app.presentation.common.ErrorContent
import com.shortvideo.app.presentation.common.LoadingContent

/** 首页：红果短剧全屏风格，顶部悬浮透明 TabBar + 沉浸式竖向翻页。 */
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

    Box(modifier = modifier.fillMaxSize().background(Color.Black)) {
        when {
            state.isLoading && state.videos.isEmpty() -> LoadingContent(Modifier.fillMaxSize())

            state.error != null && state.videos.isEmpty() -> ErrorContent(
                message = state.error.orEmpty(),
                onRetry = { viewModel.onEvent(FeedEvent.Refresh) },
            )

            else -> {
                val pagerState = rememberPagerState(pageCount = { state.videos.size })
                val shouldLoadMore by remember {
                    derivedStateOf {
                        pagerState.currentPage >= state.videos.lastIndex - 2
                    }
                }
                LaunchedEffect(shouldLoadMore, state.hasMore) {
                    if (shouldLoadMore && state.hasMore && !state.isLoadingMore && !state.isLoading) {
                        viewModel.onEvent(FeedEvent.LoadMore)
                    }
                }
                Box(modifier = Modifier.fillMaxSize()) {
                    VerticalPager(
                        state = pagerState,
                        key = { page -> state.videos.getOrNull(page)?.id ?: page },
                        modifier = Modifier.fillMaxSize(),
                    ) { page ->
                        val video = state.videos[page]
                        VideoCard(
                            video = video,
                            isActive = page == pagerState.currentPage,
                            onLike = { viewModel.onEvent(FeedEvent.ToggleLike(it)) },
                            onComment = { viewModel.onEvent(FeedEvent.OpenComments(it)) },
                            onFavorite = { viewModel.onEvent(FeedEvent.ToggleFavorite(it)) },
                            onShare = { viewModel.onEvent(FeedEvent.Share(it)) },
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    if (state.isLoadingMore) {
                        CircularProgressIndicator(
                            color = Color(0xFFFF2C55),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 24.dp),
                        )
                    }
                }
            }
        }

        // 顶部悬浮导航栏（红果短剧风格透明 Tab 与搜索入口）
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 4.dp, end = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ScrollableTabRow(
                selectedTabIndex = state.tabs.indexOf(state.tab).coerceAtLeast(0),
                edgePadding = 16.dp,
                containerColor = Color.Transparent,
                contentColor = Color.White,
                indicator = { tabPositions ->
                    val index = state.tabs.indexOf(state.tab).coerceAtLeast(0)
                    if (index < tabPositions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[index]),
                            height = 3.dp,
                            color = Color(0xFFFF2C55),
                        )
                    }
                },
                divider = {},
                modifier = Modifier.weight(1f),
            ) {
                state.tabs.forEach { tab ->
                    val selected = state.tab == tab
                    Tab(
                        selected = selected,
                        onClick = { viewModel.onEvent(FeedEvent.SelectTab(tab)) },
                        text = {
                            Text(
                                text = tab.name,
                                color = if (selected) Color.White else Color.White.copy(alpha = 0.65f),
                                fontSize = if (selected) 17.sp else 15.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            )
                        },
                    )
                }
            }

            IconButton(onClick = { }) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = "搜索",
                    tint = Color.White,
                )
            }
        }
    }
}
