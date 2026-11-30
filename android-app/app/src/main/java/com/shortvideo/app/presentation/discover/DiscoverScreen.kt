package com.shortvideo.app.presentation.discover

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.shortvideo.app.domain.model.Video
import com.shortvideo.app.presentation.common.ErrorContent
import com.shortvideo.app.presentation.common.LoadingContent

/** 搜索与发现：搜索框、热门话题、结果列表。 */
@Composable
fun DiscoverScreen(modifier: Modifier = Modifier) {
    val viewModel: DiscoverViewModel = hiltViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = state.query,
                onValueChange = { viewModel.onEvent(DiscoverEvent.QueryChanged(it)) },
                placeholder = { Text("搜索视频、话题或用户") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "搜索") },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = { viewModel.onEvent(DiscoverEvent.Search) }) {
                Text("搜索")
            }
        }

        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("美食", "旅行", "音乐", "运动").forEach { topic ->
                AssistChip(
                    onClick = {
                        viewModel.onEvent(DiscoverEvent.QueryChanged(topic))
                        viewModel.onEvent(DiscoverEvent.Search)
                    },
                    label = { Text(topic) },
                )
            }
        }

        when {
            state.isSearching -> LoadingContent()
            state.error != null -> ErrorContent(
                message = state.error.orEmpty(),
                onRetry = { viewModel.onEvent(DiscoverEvent.Search) },
            )

            state.results.isEmpty() -> Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("输入关键词，发现精彩内容")
            }

            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(state.results, key = { it.id }) { video -> SearchResultItem(video) }
            }
        }
    }
}

@Composable
private fun SearchResultItem(video: Video) {
    Card(modifier = Modifier.fillMaxWidth().clickable { }) {
        Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = video.coverUrl,
                contentDescription = video.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(120.dp)
                    .height(72.dp),
            )
            Column(modifier = Modifier.padding(start = 12.dp)) {
                Text(video.title, maxLines = 2)
                Text("@${video.author.nickname}")
            }
        }
    }
}
