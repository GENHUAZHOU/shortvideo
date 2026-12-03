package com.shortvideo.app.presentation.publish

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shortvideo.app.util.VideoFileHelper

/** 发布页：选择/拍摄视频、填写标题与话题、展示真实上传进度。 */
@Composable
fun PublishScreen(
    onPublished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: PublishViewModel = hiltViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    val pickVideo = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
    ) { uri ->
        if (uri != null) viewModel.onEvent(PublishEvent.VideoSelected(uri.toString()))
    }

    var cameraUri by remember { mutableStateOf<Uri?>(null) }
    val takeVideo = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            cameraUri?.let { uri -> viewModel.onEvent(PublishEvent.VideoSelected(uri.toString())) }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                PublishEffect.Published -> onPublished()
                is PublishEffect.ShowMessage -> snackbarHostState.showSnackbar(effect.text)
            }
        }
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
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
                    TextButton(
                        onClick = {
                            val uri = VideoFileHelper.createCameraUri(context)
                            cameraUri = uri
                            val intent = Intent(MediaStore.ACTION_VIDEO_CAPTURE).apply {
                                putExtra(MediaStore.EXTRA_OUTPUT, uri)
                                addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                clipData = ClipData.newUri(context.contentResolver, "video", uri)
                            }
                            try {
                                takeVideo.launch(intent)
                            } catch (e: ActivityNotFoundException) {
                                viewModel.onEvent(PublishEvent.ShowMessage("没有可用的相机应用"))
                            }
                        },
                    ) { Text("拍摄新视频") }
                }
            }

            OutlinedTextField(
                value = state.title,
                onValueChange = { viewModel.onEvent(PublishEvent.TitleChanged(it)) },
                label = { Text("作品标题") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3,
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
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

            if (state.isPreparing) {
                Text("正在准备视频...")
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
                enabled = state.localPath != null && !state.isPreparing && !state.isPublishing,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("发布")
            }
        }
    }
}
