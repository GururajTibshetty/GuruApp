package com.guruapp.os.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.guruapp.os.R
import com.guruapp.os.ui.theme.DarkNavy
import com.guruapp.os.ui.theme.DeepBlack
import com.guruapp.os.ui.theme.GoldLight
import com.guruapp.os.ui.theme.GoldPrimary
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val scale = remember { Animatable(0.82f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        scale.animateTo(1f, animationSpec = tween(750, easing = FastOutSlowInEasing))
        alpha.animateTo(1f, animationSpec = tween(600))
        delay(900)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DeepBlack, DarkNavy, Color(0xFF1F170B), DeepBlack)
                )
            )
    ) {
        // Sunrise golden horizon & mountain silhouette matching reference splash screen
        Canvas(modifier = Modifier.fillMaxSize()) {
            val sunCenter = Offset(size.width * 0.5f, size.height * 0.56f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        GoldLight.copy(alpha = 0.55f),
                        GoldPrimary.copy(alpha = 0.22f),
                        Color.Transparent
                    ),
                    center = sunCenter,
                    radius = size.width * 0.65f
                ),
                radius = size.width * 0.65f,
                center = sunCenter
            )

            val mountainPath = Path().apply {
                moveTo(0f, size.height * 0.72f)
                lineTo(size.width * 0.22f, size.height * 0.61f)
                lineTo(size.width * 0.42f, size.height * 0.68f)
                lineTo(size.width * 0.68f, size.height * 0.58f)
                lineTo(size.width, size.height * 0.69f)
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            }
            drawPath(
                path = mountainPath,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF0E1525), DeepBlack)
                )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(64.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.scale(scale.value)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_guru_logo),
                    contentDescription = "Guru App Logo",
                    modifier = Modifier.size(116.dp)
                )
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "GURU APP",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 4.sp,
                    color = GoldLight
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "V2.0",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    color = GoldPrimary
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .alpha(alpha.value)
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    text = "Your Personal Operating System",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }
    }
}
