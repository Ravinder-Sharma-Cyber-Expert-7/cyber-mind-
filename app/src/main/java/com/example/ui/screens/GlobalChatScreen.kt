package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.ai.AiBotPersona
import com.example.ai.AiModelOption
import com.example.data.GlobalChatMessage
import com.example.data.UserProfile
import com.example.ui.components.CyberAvatar
import com.example.ui.components.CyberBadge
import com.example.ui.components.rememberDecodedBitmap
import kotlinx.coroutines.launch
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberSurfaceElevated
import com.example.ui.theme.MatrixGreen
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.VipGold
import com.example.utils.CyberUtils
import java.io.File

@Composable
fun GlobalStudentChatSection(
    profile: UserProfile,
    messages: List<GlobalChatMessage>,
    aiReplying: Boolean,
    languageCode: String,
    isAdmin: Boolean,
    onSendText: (String, Boolean, AiBotPersona, AiModelOption, () -> Unit) -> Unit,
    onSendAttachment: (type: String, caption: String, name: String, mime: String, base64: String) -> Unit,
    onDeleteMessage: (String) -> Unit,
    onJumpToLiveCall: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var input by remember { mutableStateOf("") }
    var askAiEnabled by remember { mutableStateOf(false) }
    var selectedBot by remember { mutableStateOf(AiBotPersona.RADHA_CYBER_AI) }
    var selectedModel by remember { mutableStateOf(AiModelOption.GEMINI_4_HYDROGEN) }

    // Voice recorder & playback state
    var isRecording by remember { mutableStateOf(false) }
    var recorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var voiceFile by remember { mutableStateOf<File?>(null) }
    var playingMsgId by remember { mutableStateOf<String?>(null) }
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }

    fun stopPlayback() {
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
        playingMsgId = null
    }

    fun startVoiceRecording() {
        try {
            val outDir = File(context.cacheDir, "voice_notes").apply { mkdirs() }
            val outFile = File(outDir, "rec_${System.currentTimeMillis()}.m4a")
            val mr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            mr.setAudioSource(MediaRecorder.AudioSource.MIC)
            mr.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            mr.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            mr.setAudioEncodingBitRate(32000)
            mr.setAudioSamplingRate(16000)
            mr.setOutputFile(outFile.absolutePath)
            mr.prepare()
            mr.start()
            voiceFile = outFile
            recorder = mr
            isRecording = true
            onShowMessage("Recording voice note... tap Stop to send.")
        } catch (e: Exception) {
            isRecording = false
            onShowMessage("Unable to record audio: ${e.localizedMessage ?: "Mic busy"}")
        }
    }

    fun stopAndSendVoiceRecording() {
        try {
            recorder?.stop()
            recorder?.release()
        } catch (_: Exception) {
        }
        recorder = null
        isRecording = false
        val recorded = voiceFile ?: return
        scope.launch {
            CyberUtils.encodeFileToBase64Async(recorded)
                .onSuccess { b64 ->
                    onSendAttachment("VOICE", "Voice Study Note", recorded.name, "audio/mp4", b64)
                }
                .onFailure { err ->
                    onShowMessage(err.localizedMessage ?: "Voice note too large.")
                }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                recorder?.release()
            } catch (_: Exception) {
            }
            stopPlayback()
        }
    }

    val micPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startVoiceRecording() else onShowMessage("Microphone permission needed for voice notes.")
    }

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val b64 = CyberUtils.compressFeedImageToBase64Async(context, uri)
                if (b64 != null) {
                    onSendAttachment("IMAGE", input.trim(), "study_photo.jpg", "image/jpeg", b64)
                    input = ""
                } else {
                    onShowMessage("Could not process photo.")
                }
            }
        }
    }

    val filePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                CyberUtils.readDocumentUriToBase64Async(context, uri)
                    .onSuccess { payload ->
                        onSendAttachment("PDF", input.trim(), payload.fileName, payload.mimeType, payload.base64)
                        input = ""
                    }
                    .onFailure { err ->
                        onShowMessage(err.localizedMessage ?: "Unable to attach file.")
                    }
            }
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
    ) {
        // AI Bot Controls + Live Call Shortcut Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CyberSurface)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = askAiEnabled,
                onClick = { askAiEnabled = !askAiEnabled },
                label = { Text(if (askAiEnabled) "AI Auto-Reply: ON" else "Ask AI Bot", style = MaterialTheme.typography.labelSmall) },
                leadingIcon = { Icon(Icons.Filled.SmartToy, contentDescription = null, modifier = Modifier.size(16.dp)) },
                modifier = Modifier.testTag("global_chat_ai_toggle"),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MatrixGreen.copy(alpha = 0.24f),
                    selectedLabelColor = MatrixGreen
                )
            )
            FilterChip(
                selected = selectedBot == AiBotPersona.RADHA_CYBER_AI,
                onClick = { selectedBot = AiBotPersona.RADHA_CYBER_AI },
                label = { Text("Radha AI", style = MaterialTheme.typography.labelSmall) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = NeonCyan.copy(alpha = 0.2f),
                    selectedLabelColor = NeonCyan
                )
            )
            FilterChip(
                selected = selectedBot == AiBotPersona.MAYRA_DEV_AI,
                onClick = { selectedBot = AiBotPersona.MAYRA_DEV_AI },
                label = { Text("Mayra AI", style = MaterialTheme.typography.labelSmall) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = NeonCyan.copy(alpha = 0.2f),
                    selectedLabelColor = NeonCyan
                )
            )
            FilterChip(
                selected = selectedModel == AiModelOption.CHATGPT_4O_MINI,
                onClick = {
                    selectedModel = if (selectedModel.isOpenAi) {
                        AiModelOption.GEMINI_4_HYDROGEN
                    } else {
                        AiModelOption.CHATGPT_4O_MINI
                    }
                },
                label = { Text(if (selectedModel.isOpenAi) "ChatGPT" else "Gemini 4", style = MaterialTheme.typography.labelSmall) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = VipGold.copy(alpha = 0.2f),
                    selectedLabelColor = VipGold
                )
            )
            FilterChip(
                selected = false,
                onClick = onJumpToLiveCall,
                label = { Text("Live Call", style = MaterialTheme.typography.labelSmall, color = MatrixGreen) },
                leadingIcon = { Icon(Icons.Filled.Call, contentDescription = null, tint = MatrixGreen, modifier = Modifier.size(16.dp)) }
            )
        }

        // Messages List
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Global Cyber Mind Study Room is live! Say hi, share study photos/PDFs/voice notes, or tag @ai / @radha / @mayra for instant AI answers.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            items(messages, key = { it.id }) { msg ->
                val isMine = !msg.aiBot && msg.senderId == profile.userId
                val bubbleAlign = if (isMine) Alignment.End else Alignment.Start
                val bubbleBg = when {
                    msg.aiBot -> MatrixGreen.copy(alpha = 0.14f)
                    isMine -> NeonCyan.copy(alpha = 0.18f)
                    else -> CyberSurfaceElevated
                }
                val bubbleBorder = when {
                    msg.aiBot -> MatrixGreen.copy(alpha = 0.6f)
                    isMine -> NeonCyan.copy(alpha = 0.55f)
                    else -> CyberBorder
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = bubbleAlign
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(bottom = 3.dp)
                    ) {
                        if (!isMine) {
                            CyberAvatar(
                                name = msg.senderName,
                                avatarBase64 = msg.senderAvatarBase64,
                                size = 24.dp,
                                borderColor = if (msg.aiBot) MatrixGreen else NeonCyan
                            )
                        }
                        Text(
                            text = msg.senderName,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (msg.aiBot) MatrixGreen else NeonCyan,
                            fontWeight = FontWeight.Bold
                        )
                        if (msg.senderRollNumber.isNotBlank()) {
                            Text(
                                text = msg.senderRollNumber,
                                fontFamily = MonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (msg.aiBot && msg.botModelLabel.isNotBlank()) {
                            CyberBadge(text = msg.botModelLabel, color = VipGold)
                        }
                        if (isMine || isAdmin || msg.triggeredByUid == profile.userId) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = "Delete Message",
                                tint = AlertCrimson.copy(alpha = 0.75f),
                                modifier = Modifier
                                    .size(16.dp)
                                    .clickable { onDeleteMessage(msg.id) }
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(bubbleBg)
                            .border(1.dp, bubbleBorder, RoundedCornerShape(16.dp))
                            .padding(11.dp)
                    ) {
                        // Photo attachment
                        if (msg.messageType == "IMAGE" && msg.attachmentBase64.isNotBlank()) {
                            val bmp = rememberDecodedBitmap(msg.attachmentBase64)
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = msg.attachmentName,
                                    modifier = Modifier
                                        .fillMaxWidth(0.82f)
                                        .height(190.dp)
                                        .clip(RoundedCornerShape(12.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(Modifier.height(6.dp))
                            }
                        }

                        // PDF / Document attachment
                        if (msg.messageType == "PDF" && msg.attachmentBase64.isNotBlank()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(ObsidianVoid.copy(alpha = 0.75f))
                                    .border(1.dp, VipGold.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                                    .clickable {
                                        CyberUtils.openBase64File(
                                            context = context,
                                            fileName = msg.attachmentName.ifBlank { "study_file.pdf" },
                                            mimeType = msg.attachmentMime.ifBlank { "application/pdf" },
                                            base64 = msg.attachmentBase64
                                        ).onFailure { onShowMessage("Could not open attached file.") }
                                    }
                                    .padding(10.dp)
                            ) {
                                Icon(Icons.Filled.PictureAsPdf, contentDescription = "Open PDF", tint = VipGold)
                                Column {
                                    Text(
                                        text = msg.attachmentName.ifBlank { "Shared Document" },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = VipGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Tap to open / download",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                        }

                        // Voice Note attachment
                        if (msg.messageType == "VOICE" && msg.attachmentBase64.isNotBlank()) {
                            val isPlaying = playingMsgId == msg.id
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ObsidianVoid.copy(alpha = 0.75f))
                                    .border(1.dp, NeonCyan.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                    .clickable {
                                        if (isPlaying) {
                                            stopPlayback()
                                        } else {
                                            stopPlayback()
                                            val f = CyberUtils.writeBase64ToVoiceFile(context, msg.id, msg.attachmentBase64)
                                            if (f != null) {
                                                try {
                                                    val mp = MediaPlayer().apply {
                                                        setDataSource(f.absolutePath)
                                                        prepare()
                                                        setOnCompletionListener { stopPlayback() }
                                                        start()
                                                    }
                                                    mediaPlayer = mp
                                                    playingMsgId = msg.id
                                                } catch (_: Exception) {
                                                    onShowMessage("Could not play voice note.")
                                                }
                                            }
                                        }
                                    }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                    contentDescription = if (isPlaying) "Stop Voice Note" else "Play Voice Note",
                                    tint = NeonCyan
                                )
                                Icon(Icons.Filled.GraphicEq, contentDescription = null, tint = MatrixGreen, modifier = Modifier.size(18.dp))
                                Text(
                                    text = if (isPlaying) "Playing Voice Note..." else "Play Voice Note",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NeonCyan
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                        }

                        if (msg.text.isNotBlank()) {
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            if (aiReplying) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(6.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = MatrixGreen)
                        Text(
                            text = "${selectedBot.displayName} is replying to Global Chat...",
                            style = MaterialTheme.typography.labelSmall,
                            color = MatrixGreen
                        )
                    }
                }
            }
        }

        // Rich Media + Text Composer
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(CyberSurface)
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.testTag("global_chat_photo_button")
                ) {
                    Icon(Icons.Filled.Image, contentDescription = "Share Photo", tint = NeonCyan)
                }
                IconButton(
                    onClick = { filePicker.launch(arrayOf("application/pdf", "*/*")) },
                    modifier = Modifier.testTag("global_chat_file_button")
                ) {
                    Icon(Icons.Filled.AttachFile, contentDescription = "Share PDF/File", tint = VipGold)
                }
                IconButton(
                    onClick = {
                        if (isRecording) {
                            stopAndSendVoiceRecording()
                        } else {
                            val hasMic = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasMic) startVoiceRecording() else micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (isRecording) AlertCrimson.copy(alpha = 0.25f) else ObsidianVoid.copy(alpha = 0f))
                        .testTag("global_chat_voice_button")
                ) {
                    Icon(
                        imageVector = if (isRecording) Icons.Filled.Stop else Icons.Filled.Mic,
                        contentDescription = if (isRecording) "Stop & Send Voice" else "Record Voice Note",
                        tint = if (isRecording) AlertCrimson else MatrixGreen
                    )
                }

                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it.take(1500) },
                    placeholder = {
                        Text(
                            text = if (askAiEnabled) "Ask ${selectedBot.displayName}..." else "Message all students or @ai...",
                            style = MaterialTheme.typography.bodySmall
                        )
                    },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("global_chat_input")
                )

                Spacer(Modifier.width(4.dp))
                IconButton(
                    onClick = {
                        if (input.isNotBlank()) {
                            onSendText(input, askAiEnabled, selectedBot, selectedModel) {
                                input = ""
                            }
                        }
                    },
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(NeonCyan)
                        .testTag("global_chat_send_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = ObsidianVoid)
                }
            }
        }
    }
}
