package com.shortvideo.app.presentation.publish

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/** 发布页：选择视频、填写标题/话题、上传进度。 */
@Composable
fun PublishScreen(
    onPublished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: PublishViewModel = hiltViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val pickVideo = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
    ) { uri ->
        if (uri != null) viewModel.onEvent(PublishEvent.VideoSelected(uri.toString()))
    }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                PublishEffect.Published -> onPublished()
                is PublishEffect.ShowMessage -> Unit
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("发布视频", style = MaterialTheme.typography.titleLarge)

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                if (state.localPath == null) {
                    Text("尚未选择视频")
                    Button(onClick = { pickVideo.launch("video/*") }) {
                        Text("从相册选择")
                    }
                } else {
                    Text("已选择视频：${state.localPath}", maxLines = 2)
                    TextButton(onClick = { pickVideo.launch("video/*") }) { Text("重新选择") }
                }
                TextButton(onClick = {}) { Text("拍摄新视频") }
            }
        }

        OutlinedTextField(
            value = state.title,
            onValueChange = { viewModel.onEvent(PublishEvent.TitleChanged(it)) },
            label = { Text("作品标题") },
            modifier = Modifier.fillMaxWidth(),
            maxLines = 3,
        )

        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            OutlinedTextField(
                value = state.tagInput,
                onValueChange = { viewModel.onEvent(PublishEvent.TagInputChanged(it)) },
                label = { Text("添加话题") },
                modifier = Modifier.weight(1f),
                singleLine = true,
            )
            Button(onClick = { viewModel.onEvent(PublishEvent.AddTag) }) {
                Text("添加")
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            state.tags.forEach { tag ->
                AssistChip(
                    onClick = { viewModel.onEvent(PublishEvent.RemoveTag(tag)) },
                    label = { Text("#$tag") },
                )
            }
        }

        if (state.isPublishing) {
            LinearProgressIndicator(
                progress = { state.progress },
                modifier = Modifier.fillMaxWidth(),
            )
            Text("正在发布 ${(state.progress * 100).toInt()}%")
        }

        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        Button(
            onClick = { viewModel.onEvent(PublishEvent.Submit) },
            enabled = state.localPath != null && !state.isPublishing,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("发布")
        }
    }
}
