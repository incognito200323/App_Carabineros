package com.example.app_carabineros.vistas

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.app_carabineros.model.DatosAcademicosIniciales
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaTrivias(
    onVolver: () -> Unit,
    onGuardarNota: (asignatura: String, evaluacion: String, nota: Double) -> Unit,
    onIrACalificaciones: () -> Unit
) {
    val preguntas = remember { DatosAcademicosIniciales.preguntasEsfocar }
    val context = LocalContext.current
    var indiceActual by remember { mutableIntStateOf(0) }
    var opcionSeleccionada by remember { mutableStateOf<Int?>(null) }
    var respuestasCorrectas by remember { mutableIntStateOf(0) }
    var triviaTerminada by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = FondoApp,
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = Color.White
                        )
                    }
                },
                title = {
                    Text(
                        "Exámenes y Trivias",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = VerdeEsfocar)
            )
        }
    ) { paddingValues ->
        if (triviaTerminada) {
            val notaFinal = DatosAcademicosIniciales.calcularNotaChilena(
                correctas = respuestasCorrectas,
                total = preguntas.size
            )
            val aprobado = notaFinal >= 4.0

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(if (aprobado) VerdeTarjeta else Color(0xFFFFEBEE)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = if (aprobado) VerdeEsfocar else Color(0xFFC62828),
                        modifier = Modifier.size(44.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = if (aprobado) "¡Evaluación Aprobada!" else "Evaluación Reprobada",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (aprobado) VerdeEsfocarOscuro else Color(0xFFC62828)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Nota obtenida: ${String.format(Locale.US, "%.1f", notaFinal)}",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = VerdeEsfocar
                )

                Text(
                    text = "Respondiste $respuestasCorrectas de ${preguntas.size} preguntas correctamente.\nLa nota ya fue agregada a Mis Calificaciones.",
                    fontSize = 14.sp,
                    color = Color.DarkGray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = onIrACalificaciones,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = VerdeEsfocar)
                ) {
                    Text("Ver Mis Calificaciones", color = Color.White, fontWeight = FontWeight.SemiBold)
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = {
                        indiceActual = 0
                        opcionSeleccionada = null
                        respuestasCorrectas = 0
                        triviaTerminada = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, VerdeEsfocar)
                ) {
                    Text("Reintentar Trivia", color = VerdeEsfocar, fontWeight = FontWeight.SemiBold)
                }
            }
        } else {
            val pregunta = preguntas[indiceActual]
            val progreso = (indiceActual + 1).toFloat() / preguntas.size.toFloat()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = pregunta.asignatura,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = VerdeEsfocar
                    )
                    Text(
                        text = "Pregunta ${indiceActual + 1} de ${preguntas.size}",
                        fontSize = 13.sp,
                        color = Color.DarkGray
                    )
                }

                LinearProgressIndicator(
                    progress = { progreso },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = VerdeEsfocar,
                    trackColor = VerdeTarjeta
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Text(
                        text = pregunta.enunciado,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = VerdeEsfocarOscuro,
                        modifier = Modifier.padding(18.dp)
                    )
                }

                pregunta.opciones.forEachIndexed { index, textoOpcion ->
                    val yaRespondio = opcionSeleccionada != null
                    val esSeleccionada = opcionSeleccionada == index
                    val esCorrecta = index == pregunta.indiceCorrecto

                    val fondoTarjeta = when {
                        !yaRespondio -> Color.White
                        esCorrecta -> Color(0xFFDFF3E4)
                        esSeleccionada && !esCorrecta -> Color(0xFFFFE5E5)
                        else -> Color.White
                    }

                    val colorBorde = when {
                        !yaRespondio -> VerdeTarjeta
                        esCorrecta -> Color(0xFF1B8A4B)
                        esSeleccionada && !esCorrecta -> Color(0xFFC62828)
                        else -> Color.LightGray
                    }

                    Card(
                        onClick = {
                            if (opcionSeleccionada == null) {
                                opcionSeleccionada = index
                                val acierto = index == pregunta.indiceCorrecto
                                if (acierto) {
                                    respuestasCorrectas++
                                }
                                vibrarRespuesta(context, acierto)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.5.dp, colorBorde),
                        colors = CardDefaults.cardColors(containerColor = fondoTarjeta)
                    ) {
                        Text(
                            text = textoOpcion,
                            fontSize = 15.sp,
                            fontWeight = if (esSeleccionada || (yaRespondio && esCorrecta)) FontWeight.Bold else FontWeight.Normal,
                            color = VerdeEsfocarOscuro,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Button(
                    onClick = {
                        if (indiceActual < preguntas.lastIndex) {
                            indiceActual++
                            opcionSeleccionada = null
                        } else {
                            val notaFinal = DatosAcademicosIniciales.calcularNotaChilena(
                                correctas = respuestasCorrectas,
                                total = preguntas.size
                            )
                            onGuardarNota("Evaluación General", "Trivia ESFOCAR", notaFinal)
                            triviaTerminada = true
                        }
                    },
                    enabled = opcionSeleccionada != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = VerdeEsfocar)
                ) {
                    Text(
                        text = if (indiceActual < preguntas.lastIndex) "Siguiente pregunta" else "Finalizar evaluación",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

private fun vibrarRespuesta(context: Context, esCorrecta: Boolean) {
    val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
        manager.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    }

    if (!vibrator.hasVibrator()) return

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val efecto = if (esCorrecta) {
            VibrationEffect.createOneShot(80, VibrationEffect.DEFAULT_AMPLITUDE)
        } else {
            VibrationEffect.createWaveform(longArrayOf(0, 120, 80, 120), -1)
        }
        vibrator.vibrate(efecto)
    } else {
        @Suppress("DEPRECATION")
        vibrator.vibrate(if (esCorrecta) 80L else 250L)
    }
}