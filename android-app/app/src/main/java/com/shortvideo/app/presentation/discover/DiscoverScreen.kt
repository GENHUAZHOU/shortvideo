package com.shortvideo.app.presentation.discover

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.shortvideo.app.domain.model.Video
import com.shortvideo.app.presentation.common.ErrorContent
import com.shortvideo.app.presentation.common.LoadingContent

/** 品牌强调色（与全站统一）。 */
private val BrandRed = Color(0xFFFF2C55)

/** 深色卡片/输入框底色。 */
private val SurfaceDark = Color(0xFF1C1C1E)

/** 次要暗色底色。 */
private val SurfaceDarkSecondary = Color(0xFF2C2C2E)

/**
 * 发现/搜索页面：全暗黑沉浸风格。
 * 适配全站统一品牌调性（黑底 + 品牌红 Accent + 深色卡片）。
 */
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun DiscoverScreen(modifier: Modifier = Modifier) {
    val viewModel: DiscoverViewModel = hiltViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is DiscoverEffect.ShowMessage -> snackbarHostState.showSnackbar(effect.text)
            }
        }
    }

    Scaffold(
        modifier = modifier,
        containerColor = Color.Black,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color.Black)
                .statusBarsPadding(),
        ) {
            // 顶栏搜索框区域
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = state.query,
                    onValueChange = { viewModel.onEvent(DiscoverEvent.QueryChanged(it)) },
                    placeholder = {
                        Text(
                            text = "搜索视频、话题或用户",
                            color = Color.White.copy(alpha = 0.45f),
                            fontSize = 14.sp,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "搜索",
                            tint = BrandRed,
                        )
                    },
                    trailingIcon = {
                        if (state.query.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onEvent(DiscoverEvent.Clear) }) {
                                Icon(
                                    imageVector = Icons.Filled.Clear,
                                    contentDescription = "清空",
                                    tint = Color.White.copy(alpha = 0.6f),
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    colors = darkSearchFieldColors(),
                    modifier = Modifier.weight(1f),
                )
                Button(
                    onClick = { viewModel.onEvent(DiscoverEvent.Search) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandRed,
                        contentColor = Color.White,
                    ),
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                ) {
                    Text("搜索", fontWeight = FontWeight.Bold)
                }
            }

            // 热门话题推荐 Chips 快捷选项
            FlowRow(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                listOf("美食", "旅行", "音乐", "运动", "搞笑", "科技").forEach { topic ->
                    val isSelected = (state.selectedTopic == topic) || (state.query == topic)
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.onEvent(DiscoverEvent.SearchKeyword(topic)) },
                        label = { Text("#$topic", fontSize = 13.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = SurfaceDark,
                            labelColor = Color.White.copy(alpha = 0.85f),
                            selectedContainerColor = BrandRed.copy(alpha = 0.25f),
                            selectedLabelColor = BrandRed,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = Color.Transparent,
                            selectedBorderColor = BrandRed,
                        ),
                        shape = RoundedCornerShape(16.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 状态渲染：加载中、错误、未搜索默认热门榜单、搜索结果列表
            when {
                state.isSearching -> LoadingContent(modifier = Modifier.fillMaxSize())

                state.error != null -> ErrorContent(
                    message = state.error.orEmpty(),
                    onRetry = { viewModel.onEvent(DiscoverEvent.Search) },
                )

                state.results.isEmpty() -> HotSearchesPlaceholder(
                    hotSearches = state.hotSearches,
                    onSelectKeyword = { viewModel.onEvent(DiscoverEvent.SearchKeyword(it)) },
                )

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(state.results, key = { it.id }) { video ->
                        SearchResultItem(video)
                    }
                }
            }
        }
    }
}

/** 尚未搜索时的热门榜单与引导面板。 */
@Composable
private fun HotSearchesPlaceholder(
    hotSearches: List<String>,
    onSelectKeyword: (String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, bottom = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .background(BrandRed.copy(alpha = 0.15f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = BrandRed,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "输入关键词，发现精彩内容",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    Text(
                        text = "热门剧集、爆款美食与精选达人",
                        color = Color.White.copy(alpha = 0.45f),
                        fontSize = 12.sp,
                    )
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = "热搜",
                            tint = BrandRed,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = "热搜榜单",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    hotSearches.forEachIndexed { index, keyword ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onSelectKeyword(keyword) }
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = (index + 1).toString(),
                                color = if (index < 3) BrandRed else Color.White.copy(alpha = 0.45f),
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                modifier = Modifier.width(28.dp),
                            )
                            Text(
                                text = keyword,
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = if (index < 3) FontWeight.Medium else FontWeight.Normal,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = when (index) {
                                    0 -> "爆"
                                    1 -> "热"
                                    2 -> "新"
                                    else -> ""
                                },
                                color = BrandRed,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
    }
}

/** 搜索结果单个视频条目卡片。 */
@Composable
private fun SearchResultItem(video: Video) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { },
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(110.dp)
                    .height(72.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(SurfaceDarkSecondary),
            ) {
                if (video.coverUrl.isNotBlank()) {
                    AsyncImage(
                        model = video.coverUrl,
                        contentDescription = video.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            Column(
                modifier = Modifier
                    .padding(start = 12.dp)
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = video.title.ifBlank { "精彩短视频作品" },
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "@${video.author.nickname.ifBlank { "短视频创作者" }}",
                        color = Color.White.copy(alpha = 0.55f),
                        fontSize = 12.sp,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = null,
                            tint = BrandRed,
                            modifier = Modifier.size(12.dp),
                        )
                        Text(
                            text = video.likeCount.toString(),
                            color = Color.White.copy(alpha = 0.55f),
                            fontSize = 12.sp,
                        )
                    }
                }
            }
        }
    }
}

/** 深色搜索输入框 Color 配置。 */
@Composable
private fun darkSearchFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    cursorColor = BrandRed,
    focusedBorderColor = BrandRed,
    unfocusedBorderColor = Color.White.copy(alpha = 0.25f),
    focusedContainerColor = SurfaceDark,
    unfocusedContainerColor = SurfaceDark,
)
