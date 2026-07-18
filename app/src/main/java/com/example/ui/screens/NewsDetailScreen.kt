package com.example.ui.screens

import android.content.Context
import android.speech.tts.TextToSpeech
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.NewsItem
import com.example.ui.viewmodel.AiState
import com.example.ui.viewmodel.NewsViewModel
import kotlinx.coroutines.delay
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsDetailScreen(
    newsId: String,
    viewModel: NewsViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToRelated: (String) -> Unit
) {
    val newsList by viewModel.newsList.collectAsState()
    val news = newsList.find { it.id == newsId }

    // AI States
    val aiSummaryState by viewModel.aiSummary.collectAsState()
    val aiBiasState by viewModel.aiBias.collectAsState()
    val aiFactCheckState by viewModel.aiFactCheck.collectAsState()
    val aiTranslationState by viewModel.aiTranslation.collectAsState()

    // Screen-specific state
    var isPlayingAudio by remember { mutableStateOf(false) }
    var activeAiTab by remember { mutableStateOf("") } // "summary", "bias", "fact", "trans"
    
    // Comments
    var showComments by remember { mutableStateOf(false) }
    val comments = remember {
        mutableStateListOf(
            Pair("Ahmet Koç", "Milli teknoloji hamlesinde mükemmel bir adım. Emeği geçen herkesi tebrik ederim!"),
            Pair("Selin Yılmaz", "Yerli yapay zeka modelinin veri güvenliğini Türkiye'de saklaması müthiş detay."),
            Pair("Murat Arslan", "Özellikle offline ödeme özelliği deprem anında hayat kurtarır.")
        )
    }
    var newCommentText by remember { mutableStateOf("") }

    // TTS Setup
    val context = LocalContext.current
    var tts: TextToSpeech? by remember { mutableStateOf(null) }
    
    DisposableEffect(key1 = true) {
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale("tr", "TR")
            }
        }
        onDispose {
            tts?.stop()
            tts?.shutdown()
            viewModel.clearAiStates()
        }
    }

    if (news == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(text = "Haber yüklenemedi.")
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = news.category, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.toggleFavorite(news) }) {
                        Icon(
                            imageVector = if (news.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Favori",
                            tint = if (news.isFavorite) Color(0xFFD60000) else Color.White
                        )
                    }
                    IconButton(onClick = { viewModel.toggleSaved(news) }) {
                        Icon(
                            imageVector = if (news.isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Kaydet",
                            tint = if (news.isSaved) Color(0xFFD60000) else Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0F172A) // Dark Navy
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // 1. Featured Header Image
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                ) {
                    AsyncImage(
                        model = news.imageUrl,
                        contentDescription = news.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    // Black gradient overlay for premium look
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f)),
                                    startY = 100f
                                )
                            )
                    )
                    
                    // Headline overlay
                    Text(
                        text = news.title,
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 28.sp,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    )
                }
            }

            // 2. Author Metadata & Info Bar
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFD60000).copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = news.author.firstOrNull()?.toString() ?: "Y",
                                color = Color(0xFFD60000),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(text = news.author, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text(text = news.source, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Timer, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color(0xFFD60000))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "${news.readingTime} dk okuma", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        }
                    }
                }
            }

            // 3. Audio Reader Option (Sesli Oku)
            item {
                Surface(
                    color = Color(0xFFD60000).copy(alpha = 0.08f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFD60000)),
                                contentAlignment = Alignment.Center
                            ) {
                                IconButton(onClick = {
                                    if (isPlayingAudio) {
                                        tts?.stop()
                                        isPlayingAudio = false
                                    } else {
                                        val toSpeak = "${news.title}. ${news.summary}. ${news.content}"
                                        tts?.speak(toSpeak, TextToSpeech.QUEUE_FLUSH, null, "news_tts")
                                        isPlayingAudio = true
                                    }
                                }) {
                                    Icon(
                                        imageVector = if (isPlayingAudio) Icons.Default.Stop else Icons.Default.PlayArrow,
                                        contentDescription = "Sesli Oku",
                                        tint = Color.White
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(text = "Haber Sesli Okuyucu", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(
                                    text = if (isPlayingAudio) "Yapay zeka seslendiriyor..." else "Haberi sesli dinlemek için oynatın.",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                        }

                        // Animated equalizer bars simulation if playing
                        if (isPlayingAudio) {
                            AudioEqualizerAnimation()
                        }
                    }
                }
            }

            // 4. YAPAY ZEKA ÖZELLİKLERİ (AI ASSISTANT GLASSMORPHISM TABBED CARD)
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .border(1.dp, Color(0xFFD60000).copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(bottom = 12.dp)
                        ) {
                            Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = Color(0xFFD60000))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Yapay Zeka Analiz Merkezi", fontWeight = FontWeight.Black, fontSize = 15.sp, color = Color(0xFFD60000))
                        }

                        // Action tab selectors
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            AiActionButton(
                                icon = Icons.Default.Summarize,
                                label = "Özet",
                                isSelected = activeAiTab == "summary",
                                onClick = {
                                    activeAiTab = "summary"
                                    viewModel.runAiSummary(news)
                                }
                            )
                            AiActionButton(
                                icon = Icons.Default.FactCheck,
                                label = "Teyit",
                                isSelected = activeAiTab == "fact",
                                onClick = {
                                    activeAiTab = "fact"
                                    viewModel.runAiFactCheck(news)
                                }
                            )
                            AiActionButton(
                                icon = Icons.Default.Analytics,
                                label = "Tarafsızlık",
                                isSelected = activeAiTab == "bias",
                                onClick = {
                                    activeAiTab = "bias"
                                    viewModel.runAiBiasAnalysis(news)
                                }
                            )
                            AiActionButton(
                                icon = Icons.Default.Translate,
                                label = "Çevir",
                                isSelected = activeAiTab == "trans",
                                onClick = {
                                    activeAiTab = "trans"
                                    viewModel.runAiTranslation(news)
                                }
                            )
                        }

                        // Response Holder Block
                        if (activeAiTab.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(16.dp))
                            val activeState = when (activeAiTab) {
                                "summary" -> aiSummaryState
                                "bias" -> aiBiasState
                                "fact" -> aiFactCheckState
                                "trans" -> aiTranslationState
                                else -> AiState.Initial
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                    .padding(14.dp)
                            ) {
                                when (activeState) {
                                    is AiState.Loading -> {
                                        Column(
                                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            CircularProgressIndicator(color = Color(0xFFD60000), modifier = Modifier.size(28.dp))
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(text = "Yapay Zeka analiz ediyor...", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                        }
                                    }
                                    is AiState.Success -> {
                                        Column {
                                            Text(
                                                text = when (activeAiTab) {
                                                    "summary" -> "✨ AI Akıllı Özet"
                                                    "bias" -> "📊 Haber Tarafsızlık Analizi"
                                                    "fact" -> "🛡️ Gerçeklik Kontrolü Raporu"
                                                    "trans" -> "🌐 English Translation"
                                                    else -> ""
                                                },
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = Color(0xFFD60000),
                                                modifier = Modifier.padding(bottom = 6.dp)
                                            )
                                            Text(
                                                text = activeState.result,
                                                fontSize = 13.sp,
                                                lineHeight = 19.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                    is AiState.Error -> {
                                        Text(text = activeState.message, color = Color.Red, fontSize = 13.sp)
                                    }
                                    is AiState.Initial -> {}
                                }
                            }
                        }
                    }
                }
            }

            // 5. News Body Content
            item {
                Text(
                    text = news.content,
                    fontSize = 15.sp,
                    lineHeight = 24.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            // 6. Comments Expansion Button
            item {
                Surface(
                    onClick = { showComments = !showComments },
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    shape = RoundedCornerShape(12.dp),
                    tonalElevation = 1.dp
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Comment, contentDescription = null, tint = Color(0xFFD60000))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Haber Yorumları (${comments.size})", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        Icon(
                            imageVector = if (showComments) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = null
                        )
                    }
                }
            }

            // 7. Comments List Area
            if (showComments) {
                items(comments) { comment ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(Color.Gray.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(imageVector = Icons.Default.Person, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = comment.first, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = comment.second, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
                        }
                    }
                }

                // Add comment input
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newCommentText,
                            onValueChange = { newCommentText = it },
                            placeholder = { Text("Yorumunuzu buraya yazın...", fontSize = 12.sp) },
                            modifier = Modifier.weight(1f),
                            textStyle = TextStyle(fontSize = 13.sp),
                            shape = RoundedCornerShape(20.dp),
                            maxLines = 2
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                if (newCommentText.trim().isNotEmpty()) {
                                    comments.add(Pair("Siz", newCommentText))
                                    newCommentText = ""
                                }
                            },
                            enabled = newCommentText.trim().isNotEmpty()
                        ) {
                            Icon(imageVector = Icons.Default.Send, contentDescription = "Gönder", tint = Color(0xFFD60000))
                        }
                    }
                }
            }

            // 8. Related News Header
            item {
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "Benzer Haberler",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            // 9. Related News Items Horizontal Stream
            val relatedItems = newsList.filter { it.id != newsId }.take(3)
            items(relatedItems) { related ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .clickable { onNavigateToRelated(related.id) },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        AsyncImage(
                            model = related.imageUrl,
                            contentDescription = related.title,
                            modifier = Modifier
                                .size(80.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = related.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = related.category, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD60000))
                        }
                    }
                }
            }
            
            item {
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun AiActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val containerColor = if (isSelected) Color(0xFFD60000) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
    val contentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(containerColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = contentColor, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = label, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium)
    }
}

@Composable
fun AudioEqualizerAnimation() {
    val infiniteTransition = rememberInfiniteTransition(label = "eq_bars")
    
    val height1 by infiniteTransition.animateFloat(
        initialValue = 4f,
        targetValue = 24f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bar1"
    )
    val height2 by infiniteTransition.animateFloat(
        initialValue = 12f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bar2"
    )
    val height3 by infiniteTransition.animateFloat(
        initialValue = 2f,
        targetValue = 20f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 500, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bar3"
    )

    Row(
        modifier = Modifier.height(24.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        Box(modifier = Modifier.width(3.dp).height(height1.dp).background(Color(0xFFD60000)))
        Box(modifier = Modifier.width(3.dp).height(height2.dp).background(Color(0xFFD60000)))
        Box(modifier = Modifier.width(3.dp).height(height3.dp).background(Color(0xFFD60000)))
    }
}
