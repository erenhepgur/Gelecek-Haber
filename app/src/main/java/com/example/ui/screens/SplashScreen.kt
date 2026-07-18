package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onNavigateToHome: () -> Unit) {
    var startAnimation by remember { mutableStateOf(false) }
    
    // Fade & scale animation for Logo
    val scale by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0.5f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "logo_scale"
    )
    
    val alpha by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = 1500),
        label = "logo_alpha"
    )

    // Infinite rotation for globe background
    val infiniteTransition = rememberInfiniteTransition(label = "globe_rotation_transition")
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 30000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "globe_angle"
    )

    LaunchedEffect(key1 = true) {
        startAnimation = true
        delay(2500) // Display splash screen for 2.5 seconds
        onNavigateToHome()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0A0A)), // Solid dark background for cinematic entry
        contentAlignment = Alignment.Center
    ) {
        // Rotating background globe (using generated high fidelity world news asset)
        Image(
            painter = painterResource(id = R.drawable.img_splash_globe_1784408035304),
            contentDescription = "Rotating Globe Background",
            modifier = Modifier
                .fillMaxSize(1.3f)
                .alpha(0.12f)
                .rotate(rotationAngle),
            contentScale = ContentScale.Fit
        )

        // Center Content
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            // Logo Icon Container
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .scale(scale)
                    .alpha(alpha)
                    .background(Color.Transparent),
                contentAlignment = Alignment.Center
            ) {
                // Outer glowing circle
                Image(
                    painter = painterResource(id = R.drawable.img_splash_globe_1784408035304),
                    contentDescription = "Gelecek Haber Logo Logo",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            
            Spacer(modifier = Modifier.height(28.dp))

            // Main Brand Title
            Text(
                text = "Gelecek Haber",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .alpha(alpha)
                    .scale(scale)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Brand Slogan
            Text(
                text = "Doğru Bilgi, Hızlı Haber.",
                color = Color(0xFFD60000), // Brand Accent Red
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(alpha)
            )
        }
    }
}
