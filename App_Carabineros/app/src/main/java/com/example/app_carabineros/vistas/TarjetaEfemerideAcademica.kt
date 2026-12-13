package com.example.app_carabineros.vistas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.app_carabineros.network.EfemerideRetrofitClient
import com.example.app_carabineros.network.WikipediaSummaryResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun TarjetaEfemerideAcademica() {
    val temas = remember {
        listOf(
            "Carabineros de Chile",
            "Derecho penal",
            "Constitución de Chile"
        )
    }
    var indiceTema by remember { mutableIntStateOf(0) }
    var resumen by remember { mutableStateOf<WikipediaSummaryResponse?>(null) }
    var cargando by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    fun cargarTema(idx: Int) {
        scope.launch {
            cargando = true
            error = null
            try {
                val temaActual = temas[idx % temas.size]
                val respuesta = withContext(Dispatchers.IO) {
                    EfemerideRetrofitClient.api.obtenerResumenTema(temaActual)
                }
                if (respuesta.isSuccessful) {
                    resumen = respuesta.body()
                } else {
                    error = "No se pudo cargar la consulta formativa"
                }
            } catch (_: Exception) {
                error = "Sin conexión para consultar referencia académica"
            } finally {
                cargando = false
            }
        }
    }

    LaunchedEffect(indiceTema) {
        cargarTema(indiceTema)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.MenuBook,
                        contentDescription = null,
                        tint = VerdeEsfocar,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Cápsula de Consulta Académica",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = VerdeEsfocarOscuro
                        )
                        Text(
                            text = "Referencia externa · Wikipedia API",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                }

                IconButton(onClick = { indiceTema = (indiceTema + 1) % temas.size }) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Cambiar tema formativo",
                        tint = VerdeEsfocar
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            when {
                cargando -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = VerdeEsfocar,
                            strokeWidth = 2.5.dp
                        )
                    }
                }

                error != null -> {
                    Text(
                        text = error!!,
                        fontSize = 13.sp,
                        color = Color(0xFFC62828),
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                }

                resumen != null -> {
                    Text(
                        text = resumen?.title ?: "Tema formativo",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = VerdeEsfocar
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = resumen?.extract ?: "",
                        fontSize = 13.sp,
                        color = VerdeEsfocarOscuro,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}