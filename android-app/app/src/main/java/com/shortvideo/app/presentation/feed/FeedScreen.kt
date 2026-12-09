package com.shortvideo.app.presentation.feed

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shortvideo.app.presentation.comment.CommentSheet
import com.shortvideo.app.presentation.common.ErrorContent
import com.shortvideo.app.presentation.common.LoadingContent

/** 品牌强调色（全站统一）。 */
private val BrandRed = Color(0xFFFF2C55)

/** 首页：全屏短视频流，顶部悬浮透明 TabBar + 沉浸式竖向翻页。 */
@Composable
fun FeedScreen(
    modifier: Modifier = Modifier,
    onOpenComments: ((String) -> Unit)? = null,
) {
    val viewModel: FeedViewModel = hiltViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var activeCommentVideoId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is FeedEffect.OpenComments -> {
                    activeCommentVideoId = effect.videoId
                    onOpenComments?.invoke(effect.videoId)
                }
                is FeedEffect.ShowMessage -> Unit
            }
        }
    }

    Box(modifier = modifier.fillMaxSize().background(Color.Black)) {
        when {
            // 首次全屏加载状态
            state.isLoading && state.videos.isEmpty() -> LoadingContent(Modifier.fillMaxSize())

            // 加载出错状态
            (state.error != null) && state.videos.isEmpty() -> ErrorContent(
                message = state.error.orEmpty(),
                onRetry = { viewModel.onEvent(FeedEvent.Refresh) },
            )

            // 分类下无视频数据时的通用提示（解决原本显示纯黑空白的问题）
            state.videos.isEmpty() -> EmptyFeedContent(
                tabName = state.tab.name,
                onRefresh = { viewModel.onEvent(FeedEvent.Refresh) },
                modifier = Modifier.fillMaxSize(),
            )

            // 正常的短视频竖向翻页 Pager 展现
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
                            color = BrandRed,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 24.dp),
                        )
                    }
                }
            }
        }

        // 顶部悬浮导航栏（透明 Tab 与搜索入口）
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
                            color = BrandRed,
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

        // 评论弹窗（在 Feed 页面内作为 BottomSheet 悬浮在正在播放的视频上方）
        activeCommentVideoId?.let { videoId ->
            CommentSheet(
                videoId = videoId,
                onDismiss = { activeCommentVideoId = null },
            )
        }
    }
}

/** 分类下暂无视频时的通用友好提示组件。 */
@Composable
private fun EmptyFeedContent(
    tabName: String,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .background(BrandRed.copy(alpha = 0.15f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Default.VideoLibrary,
                contentDescription = null,
                tint = BrandRed,
                modifier = Modifier.size(40.dp),
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "「$tabName」分类下暂无视频",
            color = Color.White,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "创作者们正在努力创作中，切换其他分类看看吧",
            color = Color.White.copy(alpha = 0.55f),
            fontSize = 13.sp,
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onRefresh,
            colors = ButtonDefaults.buttonColors(
                containerColor = BrandRed,
                contentColor = Color.White,
            ),
            shape = RoundedCornerShape(20.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
        ) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("刷新试一试", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
