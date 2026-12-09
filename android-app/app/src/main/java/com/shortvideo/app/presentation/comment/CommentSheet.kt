package com.shortvideo.app.presentation.comment

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import com.shortvideo.app.domain.model.Comment
import com.shortvideo.app.presentation.common.LoadingContent

/** 评论抽屉：评论列表 + 输入框，通过 videoId 加载。 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentSheet(
    videoId: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: CommentViewModel = hiltViewModel(key = videoId)
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(videoId) {
        if (videoId.isNotBlank()) {
            viewModel.onEvent(CommentEvent.Init(videoId))
        }
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 520.dp)
                .padding(horizontal = 16.dp),
        ) {
            Text("评论 ${state.comments.size}", style = MaterialTheme.typography.titleMedium)

            if (state.isLoading) {
                LoadingContent(Modifier.heightIn(min = 200.dp))
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(state.comments, key = { it.id }) { comment -> CommentItem(comment) }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = state.input,
                    onValueChange = { viewModel.onEvent(CommentEvent.InputChanged(it)) },
                    placeholder = { Text("说点什么...") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                )
                Button(
                    onClick = { viewModel.onEvent(CommentEvent.Submit) },
                    modifier = Modifier.padding(start = 8.dp),
                ) {
                    Text("发送")
                }
            }
        }
    }
}

@Composable
private fun CommentItem(comment: Comment) {
    Row(verticalAlignment = Alignment.Top) {
        AsyncImage(
            model = comment.author.avatarUrl,
            contentDescription = "评论者头像",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape),
        )
        Column(modifier = Modifier.padding(start = 8.dp)) {
            Text(comment.author.nickname, style = MaterialTheme.typography.labelLarge)
            Text(comment.content, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
