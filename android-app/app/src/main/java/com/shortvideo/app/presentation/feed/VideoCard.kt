package com.shortvideo.app.presentation.feed

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Comment
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.shortvideo.app.domain.model.Video

/** 全屏视频卡片：播放器 + 作者信息 + 点赞/评论/收藏/分享操作栏。 */
@Composable
fun VideoCard(
    video: Video,
    onLike: (Video) -> Unit,
    onComment: (String) -> Unit,
    onFavorite: (Video) -> Unit,
    onShare: (Video) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize().background(Color.Black)) {
        VideoPlayer(videoUrl = video.videoUrl, modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    model = video.author.avatarUrl,
                    contentDescription = "作者头像",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape),
                )
                Text(
                    text = "@${video.author.nickname}",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
            Text(
                text = video.title,
                color = Color.White,
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 8.dp, end = 64.dp),
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            VideoAction(
                icon = if (video.isLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                label = video.likeCount.toString(),
                tint = if (video.isLiked) Color(0xFFFF4081) else Color.White,
                onClick = { onLike(video) },
            )
            VideoAction(
                icon = Icons.Filled.Comment,
                label = video.commentCount.toString(),
                onClick = { onComment(video.id) },
            )
            VideoAction(
                icon = if (video.isFavorite) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                label = "收藏",
                tint = if (video.isFavorite) Color(0xFFFFD54F) else Color.White,
                onClick = { onFavorite(video) },
            )
            VideoAction(
                icon = Icons.Filled.Share,
                label = "分享",
                onClick = { onShare(video) },
            )
        }
    }
}

@Composable
private fun VideoAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color = Color.White,
    onClick: () -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(onClick = onClick) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(30.dp))
        }
        Text(text = label, color = Color.White, fontSize = 12.sp)
    }
}
