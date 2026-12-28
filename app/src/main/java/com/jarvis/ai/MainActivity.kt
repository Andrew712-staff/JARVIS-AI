
package com.jarvis.ai

import android.Manifest
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

// Связь с сервером JARVIS
private fun askJarvis(
    question: String,
    onResult: (String) -> Unit
) {
    Thread {
        var connection: HttpURLConnection? = null

        val result = try {
            val url = URL(
                "https://jarvis-ai.garazhteam.workers.dev"
            )

            connection = url.openConnection() as HttpURLConnection

            connection.requestMethod = "POST"
            connection.setRequestProperty(
                "Content-Type",
                "application/json"
            )
            connection.connectTimeout = 15000
            connection.readTimeout = 30000
            connection.doOutput = true

            val json = org.json.JSONObject()
            json.put("message", question)

            connection.outputStream.use {
                it.write(json.toString().toByteArray(Charsets.UTF_8))
            }

            val responseCode = connection.responseCode

            val responseStream = if (responseCode in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream
            }

            val response = responseStream
                ?.bufferedReader()
                ?.use { it.readText() }
                ?: ""

            if (responseCode !in 200..299) {
                "Ошибка сервера ($responseCode): $response"
            } else {
                org.json.JSONObject(response)
                    .optString("answer", "Сервер не прислал ответ")
            }
        } catch (e: Exception) {
            "Ошибка соединения: ${e.message ?: "неизвестная ошибка"}"
        } finally {
            connection?.disconnect()
        }

        Handler(Looper.getMainLooper()).post {
            onResult(result)
        }
    }.start()
}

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

    val context = androidx.compose.ui.platform.LocalContext.current

    var message by remember {
        mutableStateOf("Система готова к запуску")
    }

    var recognizer by remember {
        mutableStateOf<SpeechRecognizer?>(null)
    }

    var speechEngine by remember {
        mutableStateOf<TextToSpeech?>(null)
    }

    val permissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->

            if (granted) {

                val intent = Intent(
                    RecognizerIntent.ACTION_RECOGNIZE_SPEECH
                ).apply {

                    putExtra(
                        RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                    )

                    putExtra(
                        RecognizerIntent.EXTRA_LANGUAGE,
                        "ru-RU"
                    )

                    putExtra(
                        RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE,
                        "ru-RU"
                    )
                }

                message = "Слушаю тебя..."
                recognizer?.startListening(intent)

            } else {
                message = "Для работы нужен доступ к микрофону"
            }
        }

    DisposableEffect(context) {

        if (SpeechRecognizer.isRecognitionAvailable(context)) {

            val speech = SpeechRecognizer.createSpeechRecognizer(context)
            recognizer = speech

            speech.setRecognitionListener(object : RecognitionListener {

                override fun onReadyForSpeech(params: Bundle?) {
                    message = "Говори, я слушаю..."
                }

                override fun onBeginningOfSpeech() {
                    message = "Распознаю речь..."
                }

                override fun onRmsChanged(rmsdB: Float) {}

                override fun onBufferReceived(buffer: ByteArray?) {}

                override fun onEndOfSpeech() {
                    message = "Обрабатываю..."
                }

                override fun onError(error: Int) {
                    message = "Не удалось распознать речь. Попробуй ещё раз."
                }

                override fun onResults(results: Bundle?) {

                    val matches = results?.getStringArrayList(
                        SpeechRecognizer.RESULTS_RECOGNITION
                    )

                    val spokenText = matches?.firstOrNull()

                    if (!spokenText.isNullOrBlank()) {

                        message = "Думаю..."

                        askJarvis(spokenText) { answer ->

                            message = answer

                            speechEngine?.speak(
                                answer,
                                TextToSpeech.QUEUE_FLUSH,
                                null,
                                "JARVIS"
                            )
                        }

                    } else {
                        message = "Я не расслышал. Повтори."
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {}

                override fun onEvent(
                    eventType: Int,
                    params: Bundle?
                ) {}
            })

        } else {
            message = "Сервис распознавания речи недоступен"
        }

        val tts = TextToSpeech(context) { status ->

            if (status == TextToSpeech.SUCCESS) {
                speechEngine?.language = Locale("ru", "RU")
            }
        }

        speechEngine = tts

        onDispose {

            recognizer?.destroy()
            recognizer = null

            speechEngine?.stop()
            speechEngine?.shutdown()
            speechEngine = null
        }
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

        Column(horizontalAlignment = Alignment.CenterHorizontally) {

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

        Column(horizontalAlignment = Alignment.CenterHorizontally) {

            Canvas(modifier = Modifier.size(270.dp)) {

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

        Column(horizontalAlignment = Alignment.CenterHorizontally) {

            Button(
                onClick = {
                    permissionLauncher.launch(
                        Manifest.permission.RECORD_AUDIO
                    )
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
