package com.shortvideo.app.presentation.message

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/** 品牌强调色（全站统一）。 */
private val BrandRed = Color(0xFFFF2C55)

/** 深色卡片底色。 */
private val SurfaceDark = Color(0xFF1C1C1E)

/** 次要暗色底色。 */
private val SurfaceDarkSecondary = Color(0xFF2C2C2E)

/**
 * 消息通知页面：全暗黑沉浸风格 + 互动入口 + 私信列表。
 * 遵循现代短视频 App (如抖音/快手) 的通用消息管理规范。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessageScreen(modifier: Modifier = Modifier) {
    val viewModel: MessageViewModel = hiltViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is MessageEffect.ShowMessage -> snackbarHostState.showSnackbar(effect.text)
            }
        }
    }

    Scaffold(
        modifier = modifier,
        containerColor = Color.Black,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "消息",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                    )
                },
                actions = {
                    IconButton(onClick = { viewModel.onEvent(MessageEvent.MarkAllRead) }) {
                        Icon(
                            imageVector = Icons.Default.DoneAll,
                            contentDescription = "清除未读",
                            tint = Color.White.copy(alpha = 0.8f),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Black),
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color.Black),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // 1. 互动通知四大入口区 (赞和@、新增粉丝、评论互动、系统通知)
            item {
                QuickInteractionHeader(
                    interactions = state.quickInteractions,
                    onItemClick = { type ->
                        viewModel.onEvent(MessageEvent.OpenConversation(type.name))
                    },
                )
            }

            // 2. 分类 Filter Chips (全部 / 私信 / 官方)
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(vertical = 4.dp),
                ) {
                    state.tabs.forEach { tab ->
                        val isSelected = state.selectedTab == tab
                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.onEvent(MessageEvent.SelectTab(tab)) },
                            label = { Text(tab, fontSize = 13.sp) },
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
            }

            // 3. 筛选过滤后的对话列表
            val filteredConversations = when (state.selectedTab) {
                "私信" -> state.conversations.filter { it.type == ConversationType.USER }
                "官方" -> state.conversations.filter { it.type == ConversationType.SYSTEM }
                else -> state.conversations
            }

            items(filteredConversations, key = { it.id }) { conversation ->
                ConversationItem(
                    conversation = conversation,
                    onClick = { viewModel.onEvent(MessageEvent.OpenConversation(conversation.title)) },
                )
            }
        }
    }
}

/** 互动通知四大分类快捷卡片区 (赞和@、新增粉丝、评论互动、系统通知)。 */
@Composable
private fun QuickInteractionHeader(
    interactions: List<QuickInteraction>,
    onItemClick: (ConversationType) -> Unit,
) {
    val categoryIcons = listOf(
        Icons.Default.Favorite to BrandRed,
        Icons.Default.PersonAdd to Color(0xFF4CAF50),
        Icons.AutoMirrored.Filled.Comment to Color(0xFF2196F3),
        Icons.Default.Campaign to Color(0xFFFF9800),
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
        ) {
            interactions.forEachIndexed { index, interaction ->
                val (icon, tintColor) = categoryIcons.getOrElse(index) { Icons.Default.Notifications to BrandRed }
                QuickCategoryCell(
                    title = interaction.title,
                    unread = interaction.unreadCount,
                    icon = icon,
                    tintColor = tintColor,
                    onClick = { onItemClick(interaction.type) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

/** 快捷分类单元格。 */
@Composable
private fun QuickCategoryCell(
    title: String,
    unread: Int,
    icon: ImageVector,
    tintColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(tintColor.copy(alpha = 0.18f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = tintColor,
                    modifier = Modifier.size(24.dp),
                )
            }

            if (unread > 0) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(BrandRed),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (unread > 99) "99+" else unread.toString(),
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = title,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

/** 对话列表条目卡片。 */
@Composable
private fun ConversationItem(conversation: Conversation, onClick: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // 头像卡片
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        when (conversation.type) {
                            ConversationType.SYSTEM -> BrandRed.copy(alpha = 0.2f)
                            ConversationType.INTERACTION -> Color(0xFF2196F3).copy(alpha = 0.2f)
                            else -> SurfaceDarkSecondary
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = conversation.title.take(1).uppercase(),
                    color = when (conversation.type) {
                        ConversationType.SYSTEM -> BrandRed
                        ConversationType.INTERACTION -> Color(0xFF2196F3)
                        else -> Color.White
                    },
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            // 标题与预览内容
            Column(
                modifier = Modifier
                    .padding(start = 12.dp)
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = conversation.title,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                    )
                    if (conversation.type == ConversationType.SYSTEM) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(BrandRed.copy(alpha = 0.15f))
                                .padding(horizontal = 4.dp, vertical = 1.dp),
                        ) {
                            Text(
                                text = "官方",
                                color = BrandRed,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                Text(
                    text = conversation.preview,
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // 时间与未读数角标
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = conversation.time,
                    color = Color.White.copy(alpha = 0.45f),
                    fontSize = 11.sp,
                )

                if (conversation.unread > 0) {
                    Box(
                        modifier = Modifier
                            .height(18.dp)
                            .padding(horizontal = 6.dp)
                            .clip(CircleShape)
                            .background(BrandRed),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = conversation.unread.toString(),
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}
