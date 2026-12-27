package com.jarvis.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            JarvisScreen()
        }
    }
}

@Composable
fun JarvisScreen() {
    var message by remember {
        mutableStateOf("Система готова к запуску")
    }

    val transition = rememberInfiniteTransition(label = "orb")

    val pulse by transition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050B16))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(30.dp))

            Text(
                text = "J.A.R.V.I.S.",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF42CFFF),
                letterSpacing = 5.sp
            )

            Text(
                text = "PERSONAL AI ASSISTANT",
                fontSize = 11.sp,
                color = Color(0xFF6689AA),
                letterSpacing = 3.sp
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Canvas(
                modifier = Modifier.size(270.dp)
            ) {
                val center = this.center
                val radius = size.minDimension / 2

                drawCircle(
                    color = Color(0xFF087CFF).copy(alpha = 0.12f),
                    radius = radius * pulse
                )

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF51DFFF),
                            Color(0xFF087CFF),
                            Color.Transparent
                        ),
                        center = center,
                        radius = radius * 0.85f
                    ),
                    radius = radius * 0.8f
                )

                drawCircle(
                    color = Color(0xFF8CEBFF),
                    radius = radius * 0.28f,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(
                        width = 3.dp.toPx()
                    )
                )

                drawCircle(
                    color = Color.White.copy(alpha = 0.8f),
                    radius = radius * 0.08f
                )
            }

            Spacer(modifier = Modifier.height(25.dp))

            Text(
                text = "ONLINE",
                color = Color(0xFF42E8C4),
                fontSize = 14.sp,
                letterSpacing = 4.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = message,
                color = Color(0xFFB8D4E8),
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = {
                    message = "Голосовой модуль ожидает подключения"
                },
                modifier = Modifier.size(76.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF087CFF)
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Mic,
                    contentDescription = "Микрофон",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "TAP TO ACTIVATE",
                color = Color(0xFF6689AA),
                fontSize = 11.sp,
                letterSpacing = 2.sp
            )

            Spacer(modifier = Modifier.height(25.dp))

            Text(
                text = "JARVIS AI  •  VERSION 1.0",
                color = Color(0xFF42566D),
                fontSize = 10.sp
            )
        }
    }
}
