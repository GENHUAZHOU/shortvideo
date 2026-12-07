package com.shortvideo.app.presentation.publish

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.VideoCall
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shortvideo.app.util.VideoFileHelper

/** 品牌强调色（与「我的」页面、底部导航一致）。 */
private val BrandRed = Color(0xFFFF2C55)

/** 深色卡片/输入底色。 */
private val SurfaceDark = Color(0xFF1C1C1E)

/** 次要背景底色。 */
private val SurfaceDarkSecondary = Color(0xFF2C2C2E)

/**
 * 发布视频页面 Component。
 *
 * 遵循 MVI (Model-View-Intent) 架构：
 * 1. UI 渲染：由 PublishUiState 驱动
 * 2. 用户交互：通过 PublishEvent 发送给 ViewModel
 * 3. 一次性副作用：响应 PublishEffect (提示 / 页面跳转)
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PublishScreen(
    onPublished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: PublishViewModel = hiltViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    // 1. 系统相册选择视频 Launcher
    val pickVideo = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
    ) { uri ->
        uri?.let { viewModel.onEvent(PublishEvent.VideoSelected(it.toString())) }
    }

    // 2. 拍摄视频 Launcher
    var cameraUri by remember { mutableStateOf<Uri?>(null) }
    val takeVideo = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            cameraUri?.let { uri ->
                viewModel.onEvent(PublishEvent.VideoSelected(uri.toString()))
            }
        }
    }

    val launchCamera: () -> Unit = {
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
        } catch (_: ActivityNotFoundException) {
            viewModel.onEvent(PublishEvent.ShowMessage("没有可用的相机应用"))
        }
    }

    // 监听 ViewModel 侧触发的一次性事件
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
        containerColor = Color.Black,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "发布作品",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Black,
                ),
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            PublishBottomBar(
                state = state,
                onSubmit = { viewModel.onEvent(PublishEvent.Submit) },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // 视频选择与预览区域
            VideoPickerCard(
                state = state,
                onPickVideo = { pickVideo.launch("video/*") },
                onTakeVideo = launchCamera,
            )

            // 作品标题与字数统计输入框
            OutlinedTextField(
                value = state.title,
                onValueChange = { viewModel.onEvent(PublishEvent.TitleChanged(it)) },
                label = { Text("添加作品标题 (建议 5-100 字)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                maxLines = 4,
                colors = darkFieldColors(),
                supportingText = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        Text(
                            text = "${state.title.length}/100",
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 12.sp,
                        )
                    }
                },
            )

            // 话题/标签管理卡片
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tag,
                            contentDescription = null,
                            tint = BrandRed,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "添加话题标签",
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = state.tagInput,
                            onValueChange = { viewModel.onEvent(PublishEvent.TagInputChanged(it)) },
                            placeholder = { Text("自定义话题...", fontSize = 13.sp) },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            colors = darkFieldColors(),
                        )
                        Button(
                            onClick = { viewModel.onEvent(PublishEvent.AddTag) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrandRed,
                                contentColor = Color.White,
                            ),
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text("添加")
                        }
                    }

                    // 常用推荐话题
                    if (state.presetTags.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "推荐话题",
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 12.sp,
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                state.presetTags.forEach { preset ->
                                    val isSelected = preset in state.tags
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { viewModel.onEvent(PublishEvent.ToggleTag(preset)) },
                                        label = { Text("#$preset") },
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = SurfaceDarkSecondary,
                                            labelColor = Color.White.copy(alpha = 0.8f),
                                            selectedContainerColor = BrandRed.copy(alpha = 0.25f),
                                            selectedLabelColor = BrandRed,
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = isSelected,
                                            borderColor = Color.Transparent,
                                            selectedBorderColor = BrandRed,
                                        ),
                                    )
                                }
                            }
                        }
                    }

                    // 已选标签 Chips
                    if (state.tags.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "已添加话题",
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 12.sp,
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                state.tags.forEach { tag ->
                                    AssistChip(
                                        onClick = { viewModel.onEvent(PublishEvent.RemoveTag(tag)) },
                                        label = { Text("#$tag", color = Color.White) },
                                        trailingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "移除话题",
                                                tint = Color.White.copy(alpha = 0.7f),
                                                modifier = Modifier.size(14.dp),
                                            )
                                        },
                                        colors = AssistChipDefaults.assistChipColors(
                                            containerColor = SurfaceDarkSecondary,
                                        ),
                                        border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.2f)),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 发布权限与设置
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                ) {
                    SettingRow(
                        icon = Icons.Default.Public,
                        title = "公开作品",
                        subtitle = "所有人可见，将展现给更多推荐观众",
                        checked = state.isPublic,
                        onCheckedChange = { viewModel.onEvent(PublishEvent.SetPublic(it)) },
                    )
                    SettingRow(
                        icon = Icons.AutoMirrored.Filled.Comment,
                        title = "允许他人评论",
                        subtitle = "其他人可以给该作品留言讨论",
                        checked = state.allowComments,
                        onCheckedChange = { viewModel.onEvent(PublishEvent.SetAllowComments(it)) },
                    )
                }
            }

            state.error?.let {
                Text(
                    text = it,
                    color = Color(0xFFFF5252),
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

/** 封面预览与选取面板。 */
@Composable
private fun VideoPickerCard(
    state: PublishUiState,
    onPickVideo: () -> Unit,
    onTakeVideo: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(SurfaceDark)
                .clickable { onPickVideo() },
            contentAlignment = Alignment.Center,
        ) {
            when {
                state.thumbnail != null -> {
                    Image(
                        bitmap = state.thumbnail.asImageBitmap(),
                        contentDescription = "视频封面预览",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(Color.Black.copy(alpha = 0.65f))
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "点击更换视频",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }

                state.isPreparing -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = BrandRed, strokeWidth = 3.dp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("正在生成视频封面...", color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
                    }
                }

                else -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .background(BrandRed.copy(alpha = 0.15f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.VideoCall,
                                contentDescription = null,
                                tint = BrandRed,
                                modifier = Modifier.size(36.dp),
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "添加视频",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                        )
                        Text(
                            text = "选择要发布的短视频文件或现场拍摄",
                            color = Color.White.copy(alpha = 0.5f),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = onPickVideo,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrandRed,
                    contentColor = Color.White,
                ),
                shape = RoundedCornerShape(10.dp),
            ) {
                Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("从相册选择")
            }
            OutlinedButton(
                onClick = onTakeVideo,
                modifier = Modifier.weight(1f),
                border = BorderStroke(1.dp, BrandRed),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                shape = RoundedCornerShape(10.dp),
            ) {
                Icon(Icons.Default.PhotoCamera, contentDescription = null, tint = BrandRed, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("拍摄视频")
            }
        }
    }
}

/** 单个设置选项组件。 */
@Composable
private fun SettingRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.8f),
            modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = subtitle,
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 11.sp,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = BrandRed,
                uncheckedThumbColor = Color.White.copy(alpha = 0.6f),
                uncheckedTrackColor = SurfaceDarkSecondary,
            ),
        )
    }
}

/** 底部固定发布操作条：上传中时展现精确进度条。 */
@Composable
private fun PublishBottomBar(
    state: PublishUiState,
    onSubmit: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        if (state.isPublishing) {
            LinearProgressIndicator(
                progress = { state.progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = BrandRed,
                trackColor = Color.White.copy(alpha = 0.15f),
            )
            Text(
                text = "正在上传与发布 ${(state.progress * 100).toInt()}%",
                color = Color.White.copy(alpha = 0.7f),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 6.dp),
            )
            Spacer(modifier = Modifier.height(6.dp))
        }

        Button(
            onClick = onSubmit,
            enabled = state.localPath != null && !state.isPreparing && !state.isPublishing,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(24.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = BrandRed,
                contentColor = Color.White,
                disabledContainerColor = Color.White.copy(alpha = 0.15f),
                disabledContentColor = Color.White.copy(alpha = 0.4f),
            ),
        ) {
            Text(
                text = when {
                    state.isPublishing -> "发布中..."
                    state.isPreparing -> "准备中..."
                    state.localPath == null -> "请选择视频"
                    else -> "确认发布"
                },
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

/** 深色输入框通用 Color 配置。 */
@Composable
private fun darkFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    cursorColor = BrandRed,
    focusedBorderColor = BrandRed,
    unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
    focusedLabelColor = BrandRed,
    unfocusedLabelColor = Color.White.copy(alpha = 0.6f),
    focusedPlaceholderColor = Color.White.copy(alpha = 0.4f),
    unfocusedPlaceholderColor = Color.White.copy(alpha = 0.4f),
)
