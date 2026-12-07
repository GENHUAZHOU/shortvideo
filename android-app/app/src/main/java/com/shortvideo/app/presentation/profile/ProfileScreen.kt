package com.shortvideo.app.presentation.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Drafts
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VideoCall
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.shortvideo.app.domain.model.User
import com.shortvideo.app.domain.model.Video
import com.shortvideo.app.presentation.common.ErrorContent
import com.shortvideo.app.presentation.common.LoadingContent

/** 品牌强调色（全站统一）。 */
private val BrandRed = Color(0xFFFF2C55)

/** 深色卡片底色。 */
private val SurfaceDark = Color(0xFF1C1C1E)

/** 次要暗色底色。 */
private val SurfaceDarkSecondary = Color(0xFF2C2C2E)

/**
 * 个人中心“我”页面：按通用短视频 App 架构区分“普通用户功能”与“创作者中心入口”。
 * 1. 顶部用户基础信息 (头像、短视频号、签名、数据指标)
 * 2. 普通用户功能选项 (编辑资料、退出登录/登录注册)
 * 3. 创作者服务中心独立入口卡片 (数据看板、创作工具入口)
 * 4. 普通用户常用服务区 (我的收藏、浏览历史、钱包、草稿箱)
 * 5. 作品/喜欢/收藏 Tab 栏与宫格网格
 */
@Composable
fun ProfileScreen(
    userId: String,
    onOpenCreatorCenter: () -> Unit,
    onOpenLogin: () -> Unit,
    onLoggedOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: ProfileViewModel = hiltViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                ProfileEffect.OpenCreatorCenter -> onOpenCreatorCenter()
                ProfileEffect.OpenLogin -> onOpenLogin()
                ProfileEffect.LoggedOut -> onLoggedOut()
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        // 可滚动的上半部分区域 (个人信息、创作者卡片、常用工具)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
        ) {
            // 顶栏操作区 (分享、设置)
            ProfileTopBar()

            // 用户基础信息 (背景图、头像、昵称、短视频号)
            ProfileHeaderCard(user = state.user)

            // 核心统计指标 (获赞、关注、粉丝)
            ProfileStatsRow(user = state.user)

            // 普通用户基本操作 (编辑资料、登录/退出登录)
            ProfileUserActions(
                isLoggedIn = state.user != null,
                onLogout = { viewModel.onEvent(ProfileEvent.Logout) },
                onOpenLogin = { viewModel.onEvent(ProfileEvent.OpenLogin) },
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 创作者服务中心入口卡片 (独立区分普通用户与创作者模块)
            CreatorCenterEntranceCard(onOpenCreatorCenter = { viewModel.onEvent(ProfileEvent.OpenCreatorCenter) })

            Spacer(modifier = Modifier.height(12.dp))

            // 普通用户常用服务区 (收藏、历史、钱包、草稿箱)
            UserCommonServicesSection()

            Spacer(modifier = Modifier.height(12.dp))
        }

        // 固定的 Tab 分页栏 (作品、喜欢、收藏)
        ProfileTabs(
            selected = state.tab,
            onSelect = { viewModel.onEvent(ProfileEvent.SelectTab(it)) },
        )

        // 下半部分 Tab 内容宫格列表
        Box(modifier = Modifier.fillMaxSize()) {
            when {
                state.isLoading -> LoadingContent()
                state.error != null -> ErrorContent(
                    message = state.error.orEmpty(),
                    onRetry = { viewModel.onEvent(ProfileEvent.Refresh) },
                )

                state.videos.isEmpty() -> EmptyWorksPlaceholder(tab = state.tab)

                else -> LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(2.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    items(state.videos, key = { it.id }) { video -> GridWorkItem(video) }
                }
            }
        }
    }
}

/** 顶栏小功能按钮 (分享、设置)。 */
@Composable
private fun ProfileTopBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = { }) {
            Icon(Icons.Default.Share, contentDescription = "分享", tint = Color.White)
        }
        IconButton(onClick = { }) {
            Icon(Icons.Default.Settings, contentDescription = "设置", tint = Color.White)
        }
    }
}

/** 用户个人头部卡片 (背景、头像、昵称、短视频号、个性签名)。 */
@Composable
private fun ProfileHeaderCard(user: User?) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Avatar(
                    url = user?.avatarUrl.orEmpty(),
                    nickname = user?.nickname ?: "user",
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .border(2.dp, BrandRed, CircleShape),
                )

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = user?.nickname ?: "未登录用户",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "短视频号: sv_${(user?.id ?: "10086").hashCode().coerceAtLeast(100000)}",
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 12.sp,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(top = 2.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(SurfaceDarkSecondary)
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = "IP: 北京",
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 10.sp,
                            )
                        }
                    }
                }
            }

            Text(
                text = user?.bio.takeIf { !it.isNullOrBlank() } ?: "点击添加个性签名，让更多人了解你...",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

/** 核心数据统计行 (获赞、关注、粉丝)。 */
@Composable
private fun ProfileStatsRow(user: User?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StatItem(label = "获赞", value = user?.worksCount ?: 0)
        Spacer(modifier = Modifier.width(28.dp))
        StatItem(label = "关注", value = user?.followingCount ?: 0)
        Spacer(modifier = Modifier.width(28.dp))
        StatItem(label = "粉丝", value = user?.followersCount ?: 0)
    }
}

@Composable
private fun StatItem(label: String, value: Long) {
    Row(
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = value.toString(),
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.6f),
            fontSize = 12.sp,
            modifier = Modifier.padding(bottom = 1.dp),
        )
    }
}

/** 普通用户基础操作按钮 (编辑资料、退出登录/登录注册)。 */
@Composable
private fun ProfileUserActions(
    isLoggedIn: Boolean,
    onLogout: () -> Unit,
    onOpenLogin: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        OutlinedButton(
            onClick = { },
            modifier = Modifier
                .weight(1f)
                .height(40.dp),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
        ) {
            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("编辑资料", fontSize = 13.sp, fontWeight = FontWeight.Medium)
        }

        OutlinedButton(
            onClick = if (isLoggedIn) onLogout else onOpenLogin,
            modifier = Modifier
                .weight(1f)
                .height(40.dp),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
        ) {
            Text(
                text = if (isLoggedIn) "退出登录" else "登录 / 注册",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

/** 创作者服务中心独立入口卡片 (与普通用户功能完全隔离)。 */
@Composable
private fun CreatorCenterEntranceCard(onOpenCreatorCenter: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clickable { onOpenCreatorCenter() },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(BrandRed.copy(alpha = 0.18f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.VideoCall,
                        contentDescription = null,
                        tint = BrandRed,
                        modifier = Modifier.size(24.dp),
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "创作者服务中心",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(BrandRed.copy(alpha = 0.2f))
                                .padding(horizontal = 4.dp, vertical = 1.dp),
                        ) {
                            Text(
                                text = "Pro",
                                color = BrandRed,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    Text(
                        text = "播放数据看板 · 爆款工具 · 创作激励",
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 11.sp,
                    )
                }
            }

            Button(
                onClick = onOpenCreatorCenter,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrandRed,
                    contentColor = Color.White,
                ),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.height(34.dp),
            ) {
                Text(
                    text = "进入中心",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                )
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}

/** 普通用户常用服务区域 (收藏、历史、钱包、草稿箱)。 */
@Composable
private fun UserCommonServicesSection() {
    val services = listOf(
        UserServiceItem("我的收藏", Icons.Default.Star, Color(0xFFFFC107)),
        UserServiceItem("观看历史", Icons.Default.History, Color(0xFF2196F3)),
        UserServiceItem("我的钱包", Icons.Default.AccountBalanceWallet, Color(0xFFFF9800)),
        UserServiceItem("草稿箱", Icons.Default.Drafts, Color(0xFF4CAF50)),
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
        ) {
            services.forEach { item ->
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.title,
                        tint = item.tint,
                        modifier = Modifier.size(24.dp),
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = item.title,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        }
    }
}

private data class UserServiceItem(
    val title: String,
    val icon: ImageVector,
    val tint: Color,
)

/** Tab 切换指示栏 (修正在原有渲染中指示条充满整行导致全红的问题)。 */
@Composable
private fun ProfileTabs(
    selected: ProfileTab,
    onSelect: (ProfileTab) -> Unit,
) {
    TabRow(
        selectedTabIndex = selected.ordinal,
        containerColor = Color.Black,
        contentColor = Color.White,
        indicator = { tabPositions ->
            if (selected.ordinal < tabPositions.size) {
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selected.ordinal]),
                    height = 3.dp,
                    color = BrandRed,
                )
            }
        },
        divider = { },
    ) {
        listOf(ProfileTab.WORKS, ProfileTab.LIKED, ProfileTab.FAVORITES)
            .forEach { tab ->
                val isSelected = selected == tab
                Tab(
                    selected = isSelected,
                    onClick = { onSelect(tab) },
                    text = {
                        Text(
                            text = when (tab) {
                                ProfileTab.WORKS -> "作品"
                                ProfileTab.LIKED -> "喜欢"
                                ProfileTab.FAVORITES -> "收藏"
                            },
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            fontSize = if (isSelected) 15.sp else 14.sp,
                            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.55f),
                        )
                    },
                )
            }
    }
}

/** 三列作品宫格项。 */
@Composable
private fun GridWorkItem(video: Video) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(4.dp))
            .clickable { },
    ) {
        AsyncImage(
            model = video.coverUrl,
            contentDescription = video.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.75f)),
                    ),
                )
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Default.Favorite,
                contentDescription = null,
                tint = BrandRed,
                modifier = Modifier.size(12.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = video.likeCount.toString(),
                color = Color.White,
                style = MaterialTheme.typography.labelSmall,
            )
        }
    }
}

/** 暂无作品时的引导占位图。 */
@Composable
private fun EmptyWorksPlaceholder(tab: ProfileTab) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .background(BrandRed.copy(alpha = 0.15f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Default.VideoCall,
                contentDescription = null,
                tint = BrandRed,
                modifier = Modifier.size(36.dp),
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = when (tab) {
                ProfileTab.WORKS -> "暂无发布作品"
                ProfileTab.LIKED -> "暂无喜欢的视频"
                ProfileTab.FAVORITES -> "暂无收藏的视频"
            },
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
        )
        Text(
            text = "记录美好生活，发布属于你的短视频吧",
            color = Color.White.copy(alpha = 0.45f),
            fontSize = 12.sp,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

/** 头像组件。 */
@Composable
private fun Avatar(
    url: String,
    nickname: String,
    modifier: Modifier = Modifier,
) {
    if (url.isNotBlank()) {
        AsyncImage(
            model = url,
            contentDescription = nickname,
            contentScale = ContentScale.Crop,
            modifier = modifier,
        )
    } else {
        Box(
            modifier = modifier.background(BrandRed),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = nickname.take(1).ifBlank { "U" }.uppercase(),
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
