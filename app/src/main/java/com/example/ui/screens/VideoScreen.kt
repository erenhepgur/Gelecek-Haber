package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

data class VideoShort(val id: String, val title: String, val author: String, val views: String, val likes: String, val thumbUrl: String)
data class PodcastEpisode(val id: String, val title: String, val duration: String, val date: String, val host: String, val listens: String)

@Composable
fun VideoScreen() {
    var activeSubMode by remember { mutableStateOf("SHORTS") } // "SHORTS", "PODCASTS"

    val shorts = remember {
        listOf(
            VideoShort("s1", "Yapay Zekada Gelecek-X Modeli Lansmanı Hızlı Özet", "Bilim & Teknoloji", "42B", "3.4B", "https://images.unsplash.com/photo-1677442136019-21780efad99a?q=80&w=1000"),
            VideoShort("s2", "KAAN Ses Hızını Aştığı O Tarihi Saniyeler!", "Milli Savunma", "120B", "12B", "https://images.unsplash.com/photo-1544620347-c4fd4a3d5957?q=80&w=1000"),
            VideoShort("s3", "Mars'ta Sıvı Su Keşfi Ne Anlama Geliyor?", "Uzay Araştırmaları", "85B", "6.2B", "https://images.unsplash.com/photo-1614728894747-a83421e2b9c9?q=80&w=1000"),
            VideoShort("s4", "Dijital Türk Lirası ile Offline Ödeme Nasıl Olacak?", "Finans Haberleri", "28B", "1.8B", "https://images.unsplash.com/photo-1621761191319-c6fb62004040?q=80&w=1000")
        )
    }

    val podcasts = remember {
        listOf(
            PodcastEpisode("p1", "Gelecek-X Türkçe Dil Modeli Derin Analiz", "18:24 dk", "Bugün", "Yusuf Kaan", "4.2B Dinlenme"),
            PodcastEpisode("p2", "Süper Kuantum Bilgisayarlar ve Oda Sıcaklığı Devrimi", "22:10 dk", "Dün", "Doç. Dr. Selen Ak", "8.9B Dinlenme"),
            PodcastEpisode("p3", "Kripto Paralarda Boğa Koşusu ve Makroekonomik Veriler", "35:40 dk", "3 gün önce", "Hakan Kaya", "12B Dinlenme"),
            PodcastEpisode("p4", "5G Entegrasyonu ve Türkiye'deki Akıllı Şehir Planları", "14:15 dk", "1 hafta önce", "Cemil Yıldız", "2.1B Dinlenme")
        )
    }

    var playingPodcastId by remember { mutableStateOf("") }
    var isPodcastPlaying by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            Surface(color = MaterialTheme.colorScheme.background, tonalElevation = 0.dp) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayCircle,
                            contentDescription = null,
                            tint = Color(0xFFD60000),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "GH Multimedya",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onBackground,
                            letterSpacing = (-0.5).sp
                        )
                    }

                    // Multimedia sub navigation
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { activeSubMode = "SHORTS" },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (activeSubMode == "SHORTS") Color(0xFFD60000) else {
                                    if (MaterialTheme.colorScheme.background == Color(0xFF0A0A0A))
                                        Color(0xFF1E293B).copy(alpha = 0.5f)
                                    else
                                        Color(0xFFF1F5F9)
                                },
                                contentColor = if (activeSubMode == "SHORTS") Color.White else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                            ),
                            shape = RoundedCornerShape(20.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Icon(imageVector = Icons.Default.FlashOn, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Haber Shorts", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { activeSubMode = "PODCASTS" },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (activeSubMode == "PODCASTS") Color(0xFFD60000) else {
                                    if (MaterialTheme.colorScheme.background == Color(0xFF0A0A0A))
                                        Color(0xFF1E293B).copy(alpha = 0.5f)
                                    else
                                        Color(0xFFF1F5F9)
                                },
                                contentColor = if (activeSubMode == "PODCASTS") Color.White else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                            ),
                            shape = RoundedCornerShape(20.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Haber Podcastleri", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            if (activeSubMode == "SHORTS") {
                // Horizontal scrolling dikey shorts, or double vertical column. Let's do a stunning vertical masonry/list for native app look!
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(shorts) { short ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(380.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.Black),
                            contentAlignment = Alignment.BottomStart
                        ) {
                            // Background Image
                            AsyncImage(
                                model = short.thumbUrl,
                                contentDescription = short.title,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            
                            // Dark bottom-up gradient
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.9f)),
                                            startY = 200f
                                        )
                                    )
                            )

                            // Quick Play Icon Overlay in center
                            IconButton(
                                onClick = { /* Simulator click */ },
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.4f))
                                    .align(Alignment.Center)
                            ) {
                                Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Dikey İzle", tint = Color.White, modifier = Modifier.size(40.dp))
                            }

                            // Interactive side stats panel
                            Column(
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .padding(end = 16.dp, bottom = 48.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(imageVector = Icons.Default.Favorite, contentDescription = "Beğen", tint = Color.White)
                                    Text(text = short.likes, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(imageVector = Icons.Default.Comment, contentDescription = "Yorumlar", tint = Color.White)
                                    Text(text = "124", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(imageVector = Icons.Default.Share, contentDescription = "Paylaş", tint = Color.White)
                                    Text(text = "Gönder", color = Color.White, fontSize = 11.sp)
                                }
                            }

                            // Info text bottom-left
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth(0.8f)
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFFD60000))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(text = "SHORTS", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Black)
                                }
                                Text(
                                    text = short.title,
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 20.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "@${short.author} • ${short.views} İzlenme",
                                    color = Color.White.copy(alpha = 0.7f),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            } else {
                // Podcasts List View
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        if (playingPodcastId.isNotEmpty()) {
                            val activePod = podcasts.find { it.id == playingPodcastId }
                            activePod?.let { pod ->
                                Surface(
                                    color = Color(0xFFD60000).copy(alpha = 0.08f),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, Color(0xFFD60000).copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                                        .padding(bottom = 8.dp)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(imageVector = Icons.Default.GraphicEq, contentDescription = null, tint = Color(0xFFD60000))
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(text = "Şu An Oynatılıyor", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFFD60000))
                                            }
                                            IconButton(onClick = { playingPodcastId = "" }) {
                                                Icon(imageVector = Icons.Default.Close, contentDescription = "Kapat", modifier = Modifier.size(18.dp))
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text(text = pod.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        Text(text = "Konuk/Sunucu: ${pod.host}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                        
                                        Spacer(modifier = Modifier.height(16.dp))
                                        
                                        // Slider control mock
                                        Slider(
                                            value = 0.35f,
                                            onValueChange = {},
                                            colors = SliderDefaults.colors(
                                                thumbColor = Color(0xFFD60000),
                                                activeTrackColor = Color(0xFFD60000)
                                            )
                                        )
                                        
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(text = "06:12", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                                            
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                IconButton(onClick = {}) {
                                                    Icon(imageVector = Icons.Default.Replay10, contentDescription = "-10sn")
                                                }
                                                IconButton(
                                                    onClick = { isPodcastPlaying = !isPodcastPlaying },
                                                    modifier = Modifier
                                                        .size(48.dp)
                                                        .clip(CircleShape)
                                                        .background(Color(0xFFD60000))
                                                ) {
                                                    Icon(
                                                        imageVector = if (isPodcastPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                                        contentDescription = "Oynat",
                                                        tint = Color.White
                                                    )
                                                }
                                                IconButton(onClick = {}) {
                                                    Icon(imageVector = Icons.Default.Forward30, contentDescription = "+30sn")
                                                }
                                            }
                                            
                                            Text(text = pod.duration, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }

                    items(podcasts) { pod ->
                        val isCurrent = pod.id == playingPodcastId

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    playingPodcastId = pod.id
                                    isPodcastPlaying = true
                                },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isCurrent) Color(0xFFD60000).copy(alpha = 0.05f) else MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isCurrent) Color(0xFFD60000) else Color(0xFF0F172A)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isCurrent && isPodcastPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = "Oynat",
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(16.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = pod.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Sunucu: ${pod.host} • ${pod.duration}",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                    )
                                }

                                Text(
                                    text = pod.date,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
