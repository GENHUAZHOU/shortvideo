package com.shortvideo.app.presentation.feed

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.shortvideo.app.domain.model.Video

/** 红果短剧风格全屏视频卡片：沉浸式暗黑遮罩 + 剧集选集栏 + 关注头像 + 侧边操作栏 + 旋转唱片 + 播放/暂停交互。 */
@Composable
fun VideoCard(
    video: Video,
    isActive: Boolean,
    onLike: (Video) -> Unit,
    onComment: (String) -> Unit,
    onFavorite: (Video) -> Unit,
    onShare: (Video) -> Unit,
    modifier: Modifier = Modifier,
) {
    var isPaused by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) {
                isPaused = !isPaused
            },
    ) {
        // 视频封面底图（在加载或缓冲期间垫底显示，保持原始视频比例）
        if (video.coverUrl.isNotBlank()) {
            AsyncImage(
                model = video.coverUrl,
                contentDescription = "视频封面",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
            )
        }

        // 视频底层播放器
        VideoPlayer(
            videoUrl = video.videoUrl,
            isActive = isActive,
            isPaused = isPaused,
            modifier = Modifier.fillMaxSize(),
        )

        // 暂停状态下的中央播放图标
        AnimatedVisibility(
            visible = isPaused,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center),
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(Color.Black.copy(alpha = 0.45f), CircleShape)
                    .border(1.dp, Color.White.copy(alpha = 0.6f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = "播放",
                    tint = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier.size(38.dp),
                )
            }
        }

        // 顶部黑色渐变阴影（遮罩顶栏文字）
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Black.copy(alpha = 0.65f), Color.Transparent),
                    ),
                ),
        )

        // 底部黑色渐变阴影（遮罩剧集标题与操作栏）
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.88f)),
                    ),
                ),
        )

        // 左下角：剧集/作者信息区
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, bottom = 24.dp, end = 80.dp),
        ) {
            // 红果短剧特色：选集 / 全集列表入口
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White.copy(alpha = 0.18f),
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { },
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = Color(0xFFFFD54F),
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "红果剧场 · 选集 (全集完结) >",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 作者昵称与关注状态
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "@${video.author.nickname}",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = Color(0xFFFF2C55),
                    modifier = Modifier.clip(RoundedCornerShape(4.dp)),
                ) {
                    Text(
                        text = "热播剧场",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                    )
                }
            }

            // 视频/剧集标题描述
            Text(
                text = video.title,
                color = Color.White.copy(alpha = 0.95f),
                fontSize = 14.sp,
                lineHeight = 20.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 6.dp),
            )

            // 话题标签
            Text(
                text = "#红果免费短剧 #热门推荐 #精彩看点",
                color = Color.White.copy(alpha = 0.75f),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(top = 4.dp),
            )
        }

        // 右下角：侧边交互操作栏（头像关注、点赞、评论、收藏、分享、旋转唱片）
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 12.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // 作者头像 + 红色关注加号
            Box(
                modifier = Modifier.size(48.dp),
                contentAlignment = Alignment.TopCenter,
            ) {
                AsyncImage(
                    model = video.author.avatarUrl.ifBlank { "https://picsum.photos/100" },
                    contentDescription = "作者头像",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, Color.White, CircleShape),
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .size(18.dp)
                        .background(Color(0xFFFF2C55), CircleShape)
                        .border(1.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "关注",
                        tint = Color.White,
                        modifier = Modifier.size(12.dp),
                    )
                }
            }

            // 点赞
            VideoAction(
                icon = if (video.isLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                label = formatCount(video.likeCount),
                tint = if (video.isLiked) Color(0xFFFF2C55) else Color.White,
                onClick = { onLike(video) },
            )

            // 评论
            VideoAction(
                icon = Icons.AutoMirrored.Filled.Comment,
                label = formatCount(video.commentCount),
                onClick = { onComment(video.id) },
            )

            // 收藏
            VideoAction(
                icon = if (video.isFavorite) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                label = if (video.isFavorite) "已收藏" else formatCount(video.shareCount.coerceAtLeast(100)),
                tint = if (video.isFavorite) Color(0xFFFFD54F) else Color.White,
                onClick = { onFavorite(video) },
            )

            // 分享
            VideoAction(
                icon = Icons.Filled.Share,
                label = "分享",
                onClick = { onShare(video) },
            )

            // 底部旋转唱片动画
            SpinningDisc(
                avatarUrl = video.author.avatarUrl,
                isActive = isActive && !isPaused,
            )
        }
    }
}

@Composable
private fun VideoAction(
    icon: ImageVector,
    label: String,
    tint: Color = Color.White,
    onClick: () -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(
            onClick = onClick,
            modifier = Modifier.size(40.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(32.dp),
            )
        }
        Text(
            text = label,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

/** 红果短剧 / 抖音经典旋转黑胶唱片动画 */
@Composable
private fun SpinningDisc(
    avatarUrl: String,
    isActive: Boolean,
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "disc_rotate")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "disc_angle",
    )

    Box(
        modifier = modifier
            .size(46.dp)
            .rotate(if (isActive) rotation else 0f)
            .background(Color(0xFF181818), CircleShape)
            .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .background(Color(0xFF282828), CircleShape)
                .border(1.dp, Color.White.copy(alpha = 0.15f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            AsyncImage(
                model = avatarUrl.ifBlank { "https://picsum.photos/100" },
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape),
            )
        }
    }
}

private fun formatCount(count: Long): String = when {
    count >= 10_000_000 -> String.format("%.1f千万", count / 10_000_000f)
    count >= 10_000 -> String.format("%.1f万", count / 10_000f)
    count > 0 -> count.toString()
    else -> "0"
}
