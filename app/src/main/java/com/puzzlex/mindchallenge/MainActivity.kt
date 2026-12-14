package com.puzzlex.mindchallenge

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class Game(val title: String, val subtitle: String, val icon: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppwriteSessionManager.initialize(applicationContext)
        setContent {
            PuzzleXTheme {
                var appwriteStatus by remember { mutableStateOf("Connecting to Appwrite…") }
                LaunchedEffect(Unit) {
                    appwriteStatus = try {
                        AppwriteSessionManager.restoreOrCreateDeviceSession()
                        "Connected to Appwrite"
                    } catch (error: Exception) {
                        "Appwrite connection failed"
                    }
                }
                PuzzleXHome(appwriteStatus)
            }
        }
    }
}

@Composable
private fun PuzzleXTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Color(0xFF8B7CFF),
            secondary = Color(0xFF55D6BE),
            background = Color(0xFF10111A),
            surface = Color(0xFF1A1C29)
        ),
        content = content
    )
}

@Composable
private fun PuzzleXHome(appwriteStatus: String) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val games = listOf(
        Game("Arrow Puzzle", "Find the right path", "➜"),
        Game("Picture Quiz", "Test your visual knowledge", "▧"),
        Game("Number Challenge", "Train your number skills", "№"),
        Game("Memory Test", "Remember more every day", "◈"),
        Game("Daily Brain Challenge", "A fresh challenge every day", "✦")
    )

    Scaffold(
        containerColor = Color(0xFF10111A),
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF1A1C29)) {
                NavigationBarItem(selectedTab == 0, { selectedTab = 0 }, icon = { Icon(Icons.Default.PlayArrow, null) }, label = { Text("Play") })
                NavigationBarItem(selectedTab == 1, { selectedTab = 1 }, icon = { Icon(Icons.Default.EmojiEvents, null) }, label = { Text("Ranks") })
                NavigationBarItem(selectedTab == 2, { selectedTab = 2 }, icon = { Icon(Icons.Default.Person, null) }, label = { Text("Profile") })
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().background(Color(0xFF10111A)).padding(padding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text("PuzzleX", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                Text("PLAY. THINK. CONQUER.", color = Color(0xFFAAA6C8), fontSize = 12.sp, letterSpacing = 2.sp)
                Spacer(Modifier.height(8.dp))
                Text(appwriteStatus, color = if (appwriteStatus == "Connected to Appwrite") Color(0xFF55D6BE) else Color(0xFFFFB86B), fontSize = 12.sp)
                Spacer(Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard("COINS", "0", Modifier.weight(1f))
                    StatCard("STREAK", "0 days", Modifier.weight(1f))
                }
                Spacer(Modifier.height(12.dp))
                Text(if (selectedTab == 0) "Choose your challenge" else listOf("Choose your challenge", "Weekly leaderboard", "Player profile")[selectedTab], color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            }
            if (selectedTab == 0) {
                items(games) { game ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1C29))
                    ) {
                        Row(Modifier.padding(18.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text(game.icon, fontSize = 28.sp, color = Color(0xFF8B7CFF))
                            Column(Modifier.weight(1f)) {
                                Text(game.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                Text(game.subtitle, color = Color(0xFFAAA6C8), fontSize = 13.sp)
                            }
                            Icon(Icons.Default.Extension, contentDescription = null, tint = Color(0xFF55D6BE))
                        }
                    }
                }
            } else {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1C29))) {
                        Text(
                            if (selectedTab == 1) "Weekly rankings will appear here after the secure game-result service is deployed."
                            else "Your username, achievements and game history will appear here after account setup.",
                            modifier = Modifier.padding(20.dp), color = Color(0xFFCECCE0)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF24263A))) {
        Column(Modifier.padding(16.dp)) {
            Text(label, color = Color(0xFFAAA6C8), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text(value, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
    }
}
