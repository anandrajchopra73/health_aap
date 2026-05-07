package com.healthora.app.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.healthora.app.model.CommunityPost
import com.healthora.app.ui.theme.HealthoraNavy
import com.healthora.app.ui.theme.HealthoraTeal
import com.healthora.app.viewmodel.DashboardViewModel

private val EMOJIS = listOf("😊","💙","🌟","💪","🧘","🎉","😰","❤️","🌿","✨")

@Composable
fun SecretChatScreen(viewModel: DashboardViewModel, onBack: () -> Unit) {
    val posts = viewModel.communityPosts
    var draft by remember { mutableStateOf("") }
    var selectedEmoji by remember { mutableStateOf("😊") }

    Box(modifier = Modifier.fillMaxSize()
        .background(Brush.verticalGradient(listOf(Color(0xFF001529), Color(0xFF0A2D47))))) {
        Column(modifier = Modifier.fillMaxSize()) {

            // Header
            Box(modifier = Modifier.fillMaxWidth()
                .background(Color(0xFF0D1F35)).padding(horizontal = 8.dp, vertical = 12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, null, tint = Color.White)
                    }
                    Column {
                        Text("💬 Anonymous Community", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("Safe space · All posts are anonymous", color = Color.White.copy(0.5f), fontSize = 12.sp)
                    }
                }
            }

            // Anonymity notice
            Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF2196F3).copy(0.15f))) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("🔒", fontSize = 18.sp)
                    Spacer(Modifier.width(10.dp))
                    Text("Your identity is completely hidden. Share freely and support each other.",
                        color = Color(0xFF90CAF9), fontSize = 12.sp)
                }
            }

            // Posts list
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(posts, key = { it.id }) { post ->
                    PostCard(post)
                }
            }

            // Compose area
            Column(modifier = Modifier.background(Color(0xFF0D1F35)).padding(12.dp)) {
                // Emoji picker
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    EMOJIS.forEach { e ->
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(if (selectedEmoji == e) HealthoraTeal.copy(0.3f) else Color.White.copy(0.07f))
                                .clickable { selectedEmoji = e },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(e, fontSize = 16.sp)
                        }
                    }
                }
                Spacer(Modifier.width(8.dp))
                Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = draft, onValueChange = { draft = it },
                        placeholder = { Text("Share your thoughts anonymously…", color = Color.White.copy(0.3f), fontSize = 13.sp) },
                        modifier = Modifier.weight(1f), shape = RoundedCornerShape(16.dp), maxLines = 3
                    )
                    Button(
                        onClick = {
                            if (draft.isNotBlank()) {
                                viewModel.addCommunityPost(draft, selectedEmoji)
                                draft = ""
                            }
                        },
                        enabled = draft.isNotBlank(), shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = HealthoraTeal, contentColor = HealthoraNavy),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp)
                    ) { Text("Post", fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

@Composable
private fun PostCard(post: CommunityPost) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (post.isOwn) HealthoraTeal.copy(0.15f) else Color.White.copy(0.07f))) {
        Column(Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(36.dp).clip(CircleShape)
                        .background(Color.White.copy(0.1f)), contentAlignment = Alignment.Center) {
                        Text(post.emoji, fontSize = 16.sp)
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(if (post.isOwn) "You (Anonymous)" else "Anonymous Patient",
                            color = if (post.isOwn) HealthoraTeal else Color.White.copy(0.7f),
                            fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text(post.timeAgo, color = Color.White.copy(0.35f), fontSize = 11.sp)
                    }
                }
                if (post.isOwn) {
                    Box(modifier = Modifier.clip(RoundedCornerShape(8.dp))
                        .background(HealthoraTeal.copy(0.2f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)) {
                        Text("You", color = HealthoraTeal, fontSize = 10.sp)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(post.text, color = Color.White.copy(0.9f), fontSize = 14.sp, lineHeight = 20.sp)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("❤️ ${post.likes}", color = Color.White.copy(0.5f), fontSize = 12.sp)
                Text("💬 ${post.replies}", color = Color.White.copy(0.5f), fontSize = 12.sp)
            }
        }
    }
}
