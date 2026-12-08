package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.CommunityPost
import com.example.data.CyberMindRepository
import com.example.data.DmMessage
import com.example.data.DmThread
import com.example.data.PostComment
import com.example.data.PublicProfile
import com.example.data.UserProfile
import com.example.ui.components.CyberAvatar
import com.example.ui.components.CyberBadge
import com.example.ui.components.CyberGlassCard
import com.example.ui.components.rememberDecodedBitmap
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberSurfaceElevated
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.MatrixGreen
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.VipGold
import com.example.utils.CyberUtils
import kotlinx.coroutines.flow.Flow

/**
 * Full Instagram-Style Student Profile Screen:
 * Shows avatar, live online status, @handle, Roll Number, Day Level, Bio, Skills,
 * live Posts | Followers | Following counts, Follow/Following button, 1-to-1 Message button,
 * and every Study Post published by that student with Likes & Comments.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudentPublicProfileScreen(
    targetProfile: PublicProfile,
    currentProfile: UserProfile,
    allPublicProfiles: List<PublicProfile>,
    allPosts: List<CommunityPost>,
    observeComments: (String) -> Flow<List<PostComment>>,
    onToggleFollow: (PublicProfile) -> Unit,
    onOpenDm: (PublicProfile) -> Unit,
    onOpenOtherStudent: (PublicProfile) -> Unit,
    onToggleLike: (CommunityPost) -> Unit,
    onAddComment: (postId: String, text: String, onDone: () -> Unit) -> Unit,
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current

    val targetUid = targetProfile.userId.ifBlank { targetProfile.id }
    val liveTarget = remember(allPublicProfiles, targetProfile, targetUid) {
        allPublicProfiles.firstOrNull { it.userId == targetUid || it.id == targetUid } ?: targetProfile
    }
    val isOwnProfile = targetUid == currentProfile.userId
    val isFollowing = remember(currentProfile.followingIds, liveTarget.followerIds, targetUid) {
        targetUid in currentProfile.followingIds || currentProfile.userId in liveTarget.followerIds
    }
    val studentPosts = remember(allPosts, targetUid) {
        allPosts.filter { it.authorId == targetUid }
    }
    val effectiveHandle = remember(liveTarget.username, liveTarget.name, targetUid) {
        liveTarget.username.ifBlank { CyberUtils.buildDefaultUsername(liveTarget.name, targetUid) }
    }
    val effectiveRoll = remember(liveTarget.rollNumber, targetUid) {
        liveTarget.rollNumber.ifBlank { CyberUtils.generateRollNumber(targetUid) }
    }
    val rankTitle = remember(liveTarget.dayLevel) {
        CyberUtils.levelRankTitle(liveTarget.dayLevel.coerceAtLeast(1))
    }

    var followListMode by remember { mutableStateOf<String?>(null) } // "followers" or "following"
    var activeCommentPost by remember { mutableStateOf<CommunityPost?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .safeDrawingPadding()
    ) {
        // Top Instagram Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CyberSurface)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("student_profile_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = NeonCyan
                    )
                }
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = "@$effectiveHandle",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(
                            imageVector = Icons.Filled.Verified,
                            contentDescription = "Verified Student",
                            tint = NeonCyan,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = if (liveTarget.onlineNow) "● Online Now" else "Roll: $effectiveRoll",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (liveTarget.onlineNow) MatrixGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontFamily = MonoFontFamily
                    )
                }
            }
            CyberBadge(text = "LV ${liveTarget.dayLevel.coerceAtLeast(1)}", color = VipGold)
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Instagram Profile Header Card
            item {
                CyberGlassCard(glowTint = if (liveTarget.onlineNow) MatrixGreen else NeonCyan) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(modifier = Modifier.size(86.dp), contentAlignment = Alignment.Center) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .border(
                                        width = 3.dp,
                                        brush = Brush.sweepGradient(listOf(NeonCyan, VipGold, ElectricViolet, NeonCyan)),
                                        shape = CircleShape
                                    )
                                    .padding(4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CyberAvatar(
                                    name = liveTarget.name,
                                    avatarBase64 = liveTarget.avatarBase64,
                                    size = 76.dp,
                                    borderColor = ObsidianVoid
                                )
                            }
                            if (liveTarget.onlineNow) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(MatrixGreen)
                                        .border(3.dp, ObsidianVoid, CircleShape)
                                )
                            }
                        }

                        // Posts | Followers | Following
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            ProfileCounterColumn(
                                value = studentPosts.size.toString(),
                                label = "Posts",
                                accent = NeonCyan,
                                onClick = {}
                            )
                            ProfileCounterColumn(
                                value = liveTarget.followerIds.size.toString(),
                                label = "Followers",
                                accent = VipGold,
                                onClick = { followListMode = "followers" }
                            )
                            ProfileCounterColumn(
                                value = liveTarget.followingIds.size.toString(),
                                label = "Following",
                                accent = MatrixGreen,
                                onClick = { followListMode = "following" }
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Text(
                        text = liveTarget.name.ifBlank { "Cyber Mind Student" },
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.clickable {
                            CyberUtils.copyToClipboard(context, "Student Roll Number", effectiveRoll)
                            onShowMessage("Copied Roll Number: $effectiveRoll")
                        }
                    ) {
                        Text(
                            text = "$rankTitle • $effectiveRoll",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonCyan,
                            fontFamily = MonoFontFamily
                        )
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = "Copy Roll Number",
                            tint = NeonCyan,
                            modifier = Modifier.size(13.dp)
                        )
                    }

                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CyberBadge("LV ${liveTarget.dayLevel.coerceAtLeast(1)}", VipGold)
                        CyberBadge("${liveTarget.streakDays}d Streak", NeonCyan)
                        CyberBadge("${liveTarget.xpPoints} XP", MatrixGreen)
                    }

                    if (liveTarget.bio.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = liveTarget.bio,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    if (liveTarget.websiteUrl.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.clickable {
                                CyberUtils.openExternalUrl(context, liveTarget.websiteUrl)
                            }
                        ) {
                            Icon(Icons.Filled.Link, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(15.dp))
                            Text(
                                text = liveTarget.websiteUrl,
                                style = MaterialTheme.typography.labelMedium,
                                color = NeonCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (liveTarget.skills.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            liveTarget.skills.forEach { skill ->
                                CyberBadge(skill, ElectricViolet)
                            }
                        }
                    }

                    if (!isOwnProfile) {
                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (isFollowing) {
                                OutlinedButton(
                                    onClick = { onToggleFollow(liveTarget) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(46.dp)
                                        .testTag("student_profile_follow_button"),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Filled.Check, contentDescription = null, tint = MatrixGreen, modifier = Modifier.size(17.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Following", color = MatrixGreen, fontWeight = FontWeight.Bold)
                                }
                            } else {
                                Button(
                                    onClick = { onToggleFollow(liveTarget) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(46.dp)
                                        .testTag("student_profile_follow_button"),
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = ObsidianVoid),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(17.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Follow", fontWeight = FontWeight.Bold)
                                }
                            }

                            Button(
                                onClick = { onOpenDm(liveTarget) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .testTag("student_profile_message_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = VipGold, contentColor = ObsidianVoid),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.MailOutline, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Message", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Student's Posts Header
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.PhotoLibrary, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(18.dp))
                    Text(
                        text = "STUDY POSTS (${studentPosts.size})",
                        style = MaterialTheme.typography.titleSmall,
                        color = NeonCyan,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (studentPosts.isEmpty()) {
                item {
                    CyberGlassCard {
                        Text(
                            text = "${liveTarget.name.ifBlank { "This student" }} hasn't shared any study posts yet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(studentPosts, key = { it.id }) { post ->
                    val isLiked = currentProfile.userId in post.likedByUserIds
                    CyberGlassCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CyberAvatar(
                                    name = liveTarget.name,
                                    avatarBase64 = liveTarget.avatarBase64.ifBlank { post.authorAvatarBase64 },
                                    size = 34.dp,
                                    borderColor = NeonCyan
                                )
                                Column {
                                    Text(
                                        text = liveTarget.name.ifBlank { post.authorName },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = effectiveRoll,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontFamily = MonoFontFamily
                                    )
                                }
                            }
                            CyberBadge(post.topicTag.ifBlank { "Cyber" }, VipGold)
                        }

                        if (post.imageBase64.isNotBlank()) {
                            Spacer(Modifier.height(10.dp))
                            val bmp = rememberDecodedBitmap(post.imageBase64)
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = "Post photo",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(220.dp)
                                        .clip(RoundedCornerShape(14.dp)),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = post.content,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(Modifier.height(10.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onToggleLike(post) }
                                    .padding(vertical = 4.dp, horizontal = 4.dp)
                            ) {
                                Icon(
                                    imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                    contentDescription = "Like Post",
                                    tint = if (isLiked) AlertCrimson else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "${post.likedByUserIds.size} Likes",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isLiked) AlertCrimson else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { activeCommentPost = post }
                                    .padding(vertical = 4.dp, horizontal = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ChatBubbleOutline,
                                    contentDescription = "Comments",
                                    tint = NeonCyan,
                                    modifier = Modifier.size(19.dp)
                                )
                                Text(
                                    text = "Comments",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NeonCyan
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Followers / Following Modal
    if (followListMode != null) {
        val ids = if (followListMode == "followers") liveTarget.followerIds else liveTarget.followingIds
        FollowListDialog(
            title = if (followListMode == "followers") "Followers (${ids.size})" else "Following (${ids.size})",
            userIds = ids,
            allPublicProfiles = allPublicProfiles,
            onSelectProfile = { member ->
                followListMode = null
                onOpenOtherStudent(member)
            },
            onDismiss = { followListMode = null }
        )
    }

    // Comments Modal on Profile Posts
    if (activeCommentPost != null) {
        val post = activeCommentPost!!
        val commentsFlow = remember(post.id) { observeComments(post.id) }
        val comments by commentsFlow.collectAsStateWithLifecycle(initialValue = emptyList())
        var commentDraft by remember(post.id) { mutableStateOf("") }

        Dialog(onDismissRequest = { activeCommentPost = null }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CyberSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, NeonCyan.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Comments (${comments.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = NeonCyan,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(10.dp))
                    if (comments.isEmpty()) {
                        Text(
                            text = "No comments yet. Be the first to comment!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(comments, key = { it.id }) { c ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(ObsidianVoid.copy(alpha = 0.7f))
                                        .padding(10.dp)
                                ) {
                                    Text(
                                        text = "${c.authorName} • ${c.authorRollNumber}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = VipGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = c.text,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = commentDraft,
                            onValueChange = { commentDraft = it.take(400) },
                            placeholder = { Text("Write a comment...") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = {
                                if (commentDraft.isNotBlank()) {
                                    onAddComment(post.id, commentDraft) { commentDraft = "" }
                                }
                            },
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(NeonCyan)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Post Comment", tint = ObsidianVoid)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileCounterColumn(
    value: String,
    label: String,
    accent: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = accent,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun FollowListDialog(
    title: String,
    userIds: List<String>,
    allPublicProfiles: List<PublicProfile>,
    onSelectProfile: (PublicProfile) -> Unit,
    onDismiss: () -> Unit
) {
    val resolvedProfiles = remember(userIds, allPublicProfiles) {
        val byId = allPublicProfiles.associateBy { it.userId.ifBlank { it.id } }
        userIds.mapNotNull { uid -> byId[uid] }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = CyberSurface,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, NeonCyan.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = NeonCyan,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(10.dp))
                if (resolvedProfiles.isEmpty()) {
                    Text(
                        text = if (userIds.isEmpty()) "Nobody here yet." else "Syncing student profiles from cloud...",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(resolvedProfiles, key = { it.userId.ifBlank { it.id } }) { member ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ObsidianVoid.copy(alpha = 0.7f))
                                    .border(1.dp, CyberBorder, RoundedCornerShape(12.dp))
                                    .clickable { onSelectProfile(member) }
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CyberAvatar(
                                    name = member.name,
                                    avatarBase64 = member.avatarBase64,
                                    size = 38.dp,
                                    borderColor = if (member.onlineNow) MatrixGreen else NeonCyan
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = member.name,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "@${member.username.ifBlank { CyberUtils.buildDefaultUsername(member.name, member.userId) }} • ${member.rollNumber}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NeonCyan,
                                        fontFamily = MonoFontFamily,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                CyberBadge("LV ${member.dayLevel.coerceAtLeast(1)}", VipGold)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                OutlinedButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                    Text("Close")
                }
            }
        }
    }
}

/**
 * Instagram-Style 1-to-1 Direct Messages Inbox:
 * Shows active private DM threads AND lets students search by Roll Number / @username / Name
 * to immediately message any classmate privately.
 */
@Composable
fun DirectMessagesInboxSection(
    currentProfile: UserProfile,
    dmThreads: List<DmThread>,
    publicProfiles: List<PublicProfile>,
    onOpenDm: (PublicProfile) -> Unit,
    onOpenStudentProfile: (PublicProfile) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val myUid = currentProfile.userId
    val profilesById = remember(publicProfiles) {
        publicProfiles.associateBy { it.userId.ifBlank { it.id } }
    }

    val filteredPeers = remember(publicProfiles, searchQuery, myUid) {
        val q = searchQuery.trim().lowercase().removePrefix("@")
        val peers = publicProfiles.filter { (it.userId.ifBlank { it.id }) != myUid }
        if (q.isEmpty()) peers.take(8)
        else peers.filter {
            it.name.lowercase().contains(q) ||
                it.rollNumber.lowercase().contains(q) ||
                it.username.lowercase().contains(q)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it.take(60) },
                placeholder = { Text("Search Roll No, @username, or Name to DM...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = NeonCyan) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dm_inbox_search_input")
            )
        }

        if (dmThreads.isNotEmpty() && searchQuery.isBlank()) {
            item {
                Text(
                    text = "PRIVATE CHATS (${dmThreads.size})",
                    style = MaterialTheme.typography.labelMedium,
                    color = VipGold,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold
                )
            }
            items(dmThreads, key = { it.threadId.ifBlank { it.id } }) { thread ->
                val otherIsB = thread.userAId == myUid
                val otherUid = if (otherIsB) thread.userBId else thread.userAId
                val otherName = if (otherIsB) thread.userBName else thread.userAName
                val otherRoll = if (otherIsB) thread.userBRoll else thread.userARoll
                val otherAvatar = if (otherIsB) thread.userBAvatar else thread.userAAvatar
                val resolvedTarget = profilesById[otherUid] ?: PublicProfile(
                    id = otherUid,
                    userId = otherUid,
                    name = otherName.ifBlank { "Student" },
                    rollNumber = otherRoll,
                    avatarBase64 = otherAvatar
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(CyberSurfaceElevated)
                        .border(1.dp, NeonCyan.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                        .clickable { onOpenDm(resolvedTarget) }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box {
                        CyberAvatar(
                            name = resolvedTarget.name,
                            avatarBase64 = resolvedTarget.avatarBase64,
                            size = 46.dp,
                            borderColor = if (resolvedTarget.onlineNow) MatrixGreen else NeonCyan
                        )
                        if (resolvedTarget.onlineNow) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(MatrixGreen)
                                    .border(2.dp, ObsidianVoid, CircleShape)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = resolvedTarget.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = resolvedTarget.rollNumber,
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonCyan,
                                fontFamily = MonoFontFamily
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (thread.lastSenderId == myUid) "You: ${thread.lastMessageText}" else thread.lastMessageText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = if (searchQuery.isBlank()) "MESSAGE A CLASSMATE" else "MATCHING STUDENTS (${filteredPeers.size})",
                style = MaterialTheme.typography.labelMedium,
                color = NeonCyan,
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold
            )
        }

        if (filteredPeers.isEmpty()) {
            item {
                CyberGlassCard {
                    Text(
                        text = if (searchQuery.isBlank()) {
                            "Other enrolled students will appear here automatically as they join Cyber Mind."
                        } else {
                            "No student matched \"$searchQuery\". Try their Roll Number (e.g. CM-...) or Name."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(filteredPeers, key = { it.userId.ifBlank { it.id } }) { peer ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(CyberSurface)
                        .border(1.dp, CyberBorder, RoundedCornerShape(14.dp))
                        .clickable { onOpenStudentProfile(peer) }
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CyberAvatar(
                        name = peer.name,
                        avatarBase64 = peer.avatarBase64,
                        size = 42.dp,
                        borderColor = if (peer.onlineNow) MatrixGreen else NeonCyan
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = peer.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${peer.rollNumber} • @${peer.username.ifBlank { CyberUtils.buildDefaultUsername(peer.name, peer.userId) }}",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonCyan,
                            fontFamily = MonoFontFamily,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Button(
                        onClick = { onOpenDm(peer) },
                        colors = ButtonDefaults.buttonColors(containerColor = VipGold, contentColor = ObsidianVoid),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("DM", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

/**
 * Full-Screen Private 1-to-1 Direct Message Chat Screen.
 */
@Composable
fun DirectMessageChatScreen(
    currentProfile: UserProfile,
    targetProfile: PublicProfile,
    observeDmMessages: (String) -> Flow<List<DmMessage>>,
    onSendMessage: (PublicProfile, String, () -> Unit) -> Unit,
    onOpenTargetProfile: (PublicProfile) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val targetUid = targetProfile.userId.ifBlank { targetProfile.id }
    val threadId = remember(currentProfile.userId, targetUid) {
        CyberMindRepository.buildDmThreadId(currentProfile.userId, targetUid)
    }
    val messagesFlow = remember(threadId) { observeDmMessages(threadId) }
    val messages by messagesFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val listState = rememberLazyListState()
    var input by remember { mutableStateOf("") }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .safeDrawingPadding()
            .imePadding()
    ) {
        // DM Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CyberSurface)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("dm_chat_back_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NeonCyan)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onOpenTargetProfile(targetProfile) }
                    .padding(4.dp)
            ) {
                CyberAvatar(
                    name = targetProfile.name,
                    avatarBase64 = targetProfile.avatarBase64,
                    size = 40.dp,
                    borderColor = if (targetProfile.onlineNow) MatrixGreen else NeonCyan
                )
                Column {
                    Text(
                        text = targetProfile.name.ifBlank { "Student" },
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (targetProfile.onlineNow) {
                            "● Online • ${targetProfile.rollNumber}"
                        } else {
                            "Private 1-to-1 • ${targetProfile.rollNumber}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (targetProfile.onlineNow) MatrixGreen else NeonCyan,
                        fontFamily = MonoFontFamily
                    )
                }
            }
            CyberBadge("DM", VipGold)
        }

        // Messages
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(14.dp),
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
                            text = "Start a private 1-to-1 conversation with ${targetProfile.name.ifBlank { "this student" }}. Messages sync live across devices!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            items(messages, key = { it.id }) { msg ->
                val isMine = msg.senderId == currentProfile.userId
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = if (isMine) Alignment.End else Alignment.Start
                ) {
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isMine) NeonCyan.copy(alpha = 0.18f) else CyberSurfaceElevated)
                            .border(
                                1.dp,
                                if (isMine) NeonCyan.copy(alpha = 0.55f) else CyberBorder,
                                RoundedCornerShape(16.dp)
                            )
                            .padding(horizontal = 13.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = msg.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // Composer
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CyberSurface)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it.take(2000) },
                placeholder = { Text("Message ${targetProfile.name.ifBlank { "student" }}...") },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("dm_chat_input")
            )
            IconButton(
                onClick = {
                    if (input.isNotBlank()) {
                        onSendMessage(targetProfile, input) { input = "" }
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(NeonCyan)
                    .testTag("dm_chat_send_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send DM", tint = ObsidianVoid)
            }
        }
    }
}
