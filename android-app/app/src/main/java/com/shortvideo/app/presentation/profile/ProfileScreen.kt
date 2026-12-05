package com.shortvideo.app.presentation.profile

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.shortvideo.app.domain.model.Video
import com.shortvideo.app.presentation.common.ErrorContent
import com.shortvideo.app.presentation.common.LoadingContent

/** 个人主页：资料、作品/喜欢/关注 Tab、创作者中心入口。 */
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

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AsyncImage(
                model = state.user?.avatarUrl.orEmpty(),
                contentDescription = "头像",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape),
            )
            Column(modifier = Modifier.padding(start = 16.dp).weight(1f)) {
                Text(
                    text = state.user?.nickname ?: "未登录",
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(state.user?.bio.orEmpty(), maxLines = 2)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            ProfileStat("关注", state.user?.followingCount ?: 0)
            ProfileStat("粉丝", state.user?.followersCount ?: 0)
            ProfileStat("获赞", state.user?.worksCount ?: 0)
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(onClick = { viewModel.onEvent(ProfileEvent.OpenCreatorCenter) }) {
                Text("创作者中心")
            }
            if (state.user != null) {
                TextButton(onClick = { viewModel.onEvent(ProfileEvent.Logout) }) {
                    Text("退出登录")
                }
            } else {
                TextButton(onClick = { viewModel.onEvent(ProfileEvent.OpenLogin) }) {
                    Text("登录 / 注册")
                }
            }
        }

        TabRow(selectedTabIndex = state.tab.ordinal) {
            listOf(ProfileTab.WORKS, ProfileTab.LIKED, ProfileTab.FOLLOWING)
                .forEachIndexed { index, tab ->
                    Tab(
                        selected = state.tab == tab,
                        onClick = { viewModel.onEvent(ProfileEvent.SelectTab(tab)) },
                        text = {
                            Text(
                                when (tab) {
                                    ProfileTab.WORKS -> "作品"
                                    ProfileTab.LIKED -> "喜欢"
                                    ProfileTab.FOLLOWING -> "关注"
                                },
                            )
                        },
                    )
                }
        }

        when {
            state.isLoading -> LoadingContent()
            state.error != null -> ErrorContent(
                message = state.error.orEmpty(),
                onRetry = { viewModel.onEvent(ProfileEvent.Refresh) },
            )

            state.videos.isEmpty() -> Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) { Text("暂无内容") }

            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(state.videos, key = { it.id }) { video -> WorkItem(video) }
            }
        }
    }
}

@Composable
private fun ProfileStat(label: String, value: Long) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value.toString(), style = MaterialTheme.typography.titleLarge)
        Text(label, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun WorkItem(video: Video) {
    Card(modifier = Modifier.fillMaxWidth().clickable { }) {
        Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = video.coverUrl,
                contentDescription = video.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(width = 96.dp, height = 64.dp)
                    .clip(MaterialTheme.shapes.small),
            )
            Column(modifier = Modifier.padding(start = 12.dp)) {
                Text(video.title, maxLines = 2)
                Text("${video.likeCount} 赞")
            }
        }
    }
}
