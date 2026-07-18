package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.EarthquakeEvent
import com.example.ui.viewmodel.FinanceRate
import com.example.ui.viewmodel.NewsViewModel
import com.example.ui.viewmodel.WeatherForecast
import kotlinx.coroutines.delay

@Composable
fun LiveScreen(viewModel: NewsViewModel) {
    var activeTab by remember { mutableStateOf("TV") } // "TV", "DEPREM", "DÖVİZ", "HAVA"
    
    val financeRates by viewModel.financeRates.collectAsState()
    val earthquakes by viewModel.earthquakes.collectAsState()
    
    val selectedCity by viewModel.selectedCity.collectAsState()
    val weatherTemp by viewModel.weatherTemp.collectAsState()
    val weatherCondition by viewModel.weatherCondition.collectAsState()
    val hourlyWeather by viewModel.hourlyWeather.collectAsState()
    val weeklyWeather by viewModel.weeklyWeather.collectAsState()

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
                            imageVector = Icons.Default.Sensors,
                            contentDescription = null,
                            tint = Color(0xFFD60000),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Canlı Yayın & Bilgi",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onBackground,
                            letterSpacing = (-0.5).sp
                        )
                    }

                    // Navigation Sub-tabs for the Live Suite
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        LiveTabButton(label = "TV & Radyo", isSelected = activeTab == "TV", onClick = { activeTab = "TV" })
                        LiveTabButton(label = "Deprem", isSelected = activeTab == "DEPREM", onClick = { activeTab = "DEPREM" })
                        LiveTabButton(label = "Piyasa", isSelected = activeTab == "DÖVİZ", onClick = { activeTab = "DÖVİZ" })
                        LiveTabButton(label = "Hava Durumu", isSelected = activeTab == "HAVA", onClick = { activeTab = "HAVA" })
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
            when (activeTab) {
                "TV" -> LiveTvAndRadioSection()
                "DEPREM" -> LiveEarthquakeSection(earthquakes = earthquakes)
                "DÖVİZ" -> LiveFinanceSection(rates = financeRates)
                "HAVA" -> LiveWeatherSection(
                    city = selectedCity,
                    temp = weatherTemp,
                    cond = weatherCondition,
                    hourly = hourlyWeather,
                    weekly = weeklyWeather,
                    onCityChange = { viewModel.changeWeatherCity(it) }
                )
            }
        }
    }
}

@Composable
fun LiveTabButton(label: String, isSelected: Boolean, onClick: () -> Unit) {
    val containerColor = if (isSelected) Color(0xFFD60000) else Color.Transparent
    val contentColor = if (isSelected) {
        Color.White
    } else {
        MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(containerColor)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            color = contentColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun LiveTvAndRadioSection() {
    var isTvPlaying by remember { mutableStateOf(true) }
    var isRadioPlaying by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Interactive TV Player Box
        item {
            Text(
                text = "Haber TV Canlı Yayın",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Black)
                    .border(2.dp, Color(0xFFD60000).copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (isTvPlaying) {
                    // Running TV player overlay simulation
                    Box(modifier = Modifier.fillMaxSize()) {
                        // Ambient blue glow simulation
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(Color(0xFF0F172A).copy(alpha = 0.8f), Color.Black),
                                        radius = 300f
                                    )
                                )
                        )
                        
                        // Rec tag top-left
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .padding(12.dp)
                                .align(Alignment.TopStart)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color.Red)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color.White))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "CANLI", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }

                        // Stream resolution/FPS overlay
                        Text(
                            text = "HD 1080p | 60 FPS | Canlı Haber",
                            color = Color.White.copy(alpha = 0.6f),
                            fontSize = 10.sp,
                            modifier = Modifier
                                .padding(12.dp)
                                .align(Alignment.TopEnd)
                        )

                        // Playback controller button in center
                        IconButton(
                            onClick = { isTvPlaying = false },
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.5f))
                                .border(1.dp, Color.White, CircleShape)
                                .align(Alignment.Center)
                        ) {
                            Icon(imageVector = Icons.Default.Pause, contentDescription = "Durdur", tint = Color.White, modifier = Modifier.size(32.dp))
                        }

                        // Interactive scrolling ticker overlay at bottom
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFD60000).copy(alpha = 0.9f))
                                .align(Alignment.BottomCenter)
                                .padding(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Gelecek Haber TV:",
                                fontWeight = FontWeight.Black,
                                fontSize = 11.sp,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            )
                            Text(
                                text = "Milli yapay zeka entegrasyonu başarıyla tamamlandı. Yerli modeller devrede.",
                                maxLines = 1,
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }
                } else {
                    // Play layout
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(
                            onClick = { isTvPlaying = true },
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFD60000))
                        ) {
                            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Oynat", tint = Color.White, modifier = Modifier.size(32.dp))
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = "Yayın Durduruldu", color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
                    }
                }
            }
        }

        // 2. Canlı Radyo Player Card
        item {
            Text(
                text = "Canlı Haber Radyosu",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(12.dp),
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF0F172A)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(imageVector = Icons.Default.Radio, contentDescription = null, tint = Color(0xFFD60000), modifier = Modifier.size(24.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(text = "Gelecek Haber FM", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(text = "98.4 MHz | Kesintisiz Doğru Bilgi", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                            }
                        }

                        IconButton(
                            onClick = { isRadioPlaying = !isRadioPlaying },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (isRadioPlaying) Color(0xFFD60000) else MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Icon(
                                imageVector = if (isRadioPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Radyo Oynat",
                                tint = if (isRadioPlaying) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    if (isRadioPlaying) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Canlı yayın dinleniyor, ses verileri akışta...",
                            fontSize = 11.sp,
                            color = Color(0xFFD60000),
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        // Equalizer layout simulation
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(20.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            repeat(8) {
                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 2.dp)
                                        .width(6.dp)
                                        .height(16.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFD60000).copy(alpha = 0.7f))
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LiveEarthquakeSection(earthquakes: List<EarthquakeEvent>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Son Depremler (AFAD & Kandilli)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.Red.copy(alpha = 0.1f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(text = "CANLI FEED", color = Color.Red, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        items(earthquakes, key = { it.id }) { eq ->
            val isHighMagnitude = eq.magnitude >= 4.0
            val colorIndicator = if (isHighMagnitude) Color(0xFFD60000) else if (eq.magnitude >= 3.0) Color(0xFFF59E0B) else Color.Gray

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Magnitude circle
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(colorIndicator.copy(alpha = 0.12f))
                            .border(1.5.dp, colorIndicator, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = eq.magnitude.toString(),
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = colorIndicator
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = eq.location,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Derinlik: ${eq.depth} km",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                            Text(
                                text = eq.time,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                        }
                    }

                    // Agency Source Label
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = eq.provider,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LiveFinanceSection(rates: List<FinanceRate>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Borsa, Döviz ve Kripto Piyasaları",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Text(
                    text = "5sn gecikmeli veri",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                )
            }
        }

        items(rates, key = { it.code }) { rate ->
            val trendColor = if (rate.isUp) Color(0xFF16A34A) else Color(0xFFD60000)
            val iconTrend = if (rate.isUp) Icons.Default.TrendingUp else Icons.Default.TrendingDown

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = rate.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = rate.code,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = rate.value,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    // Trend indicators
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(trendColor.copy(alpha = 0.1f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(imageVector = iconTrend, contentDescription = null, tint = trendColor, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${if (rate.isUp) "+" else ""}${String.format("%.2f", rate.change)}%",
                            color = trendColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LiveWeatherSection(
    city: String,
    temp: String,
    cond: String,
    hourly: List<WeatherForecast>,
    weekly: List<WeatherForecast>,
    onCityChange: (String) -> Unit
) {
    var showCityDialog by remember { mutableStateOf(false) }
    val cities = listOf("İstanbul", "Ankara", "İzmir", "Antalya")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Current City Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)) // Custom Navy Dark Card
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.LocationOn, contentDescription = null, tint = Color(0xFFD60000))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = city, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White)
                        }
                        
                        Button(
                            onClick = { showCityDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.15f))
                        ) {
                            Text(text = "Şehir Değiştir", color = Color.White, fontSize = 11.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = temp, fontSize = 48.sp, fontWeight = FontWeight.Black, color = Color.White)
                            Text(text = cond, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = Color.White.copy(alpha = 0.7f))
                        }
                        
                        // Large weather icon simulation
                        Text(
                            text = if (cond.contains("Bulutlu")) "🌤" else "☀",
                            fontSize = 64.sp,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // 2. Hourly scrolling forecast
        item {
            Text(text = "Saatlik Tahmin", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                hourly.forEach { forecast ->
                    Card(
                        modifier = Modifier.width(80.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = forecast.hourOrDay, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(text = forecast.icon, fontSize = 24.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(text = forecast.temp, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }
                }
            }
        }

        // 3. Weekly list forecast
        item {
            Text(text = "7 Günlük Tahmin", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }

        items(weekly) { forecast ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = forecast.hourOrDay, fontWeight = FontWeight.Bold, modifier = Modifier.width(100.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = forecast.icon, fontSize = 18.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = forecast.condition, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                }
                Text(text = forecast.temp, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
            }
        }
    }

    if (showCityDialog) {
        AlertDialog(
            onDismissRequest = { showCityDialog = false },
            title = { Text("Şehir Seçiniz") },
            text = {
                Column {
                    cities.forEach { current ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onCityChange(current)
                                    showCityDialog = false
                                }
                                .padding(vertical = 12.dp, horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(imageVector = Icons.Default.LocationCity, contentDescription = null, tint = Color(0xFFD60000))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(text = current, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            },
            confirmButton = {}
        )
    }
}
