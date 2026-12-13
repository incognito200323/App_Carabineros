package com.example.app_carabineros.navegacion

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.example.app_carabineros.data.DocumentoRepository
import com.example.app_carabineros.data.UsuarioRepository
import com.example.app_carabineros.model.Calificacion
import com.example.app_carabineros.model.Usuario
import com.example.app_carabineros.network.RetrofitClient
import com.example.app_carabineros.vistas.PantallaBienvenida
import com.example.app_carabineros.vistas.PantallaCalificaciones
import com.example.app_carabineros.vistas.PantallaDocumentos
import com.example.app_carabineros.vistas.PantallaLogin
import com.example.app_carabineros.vistas.PantallaPrincipal
import com.example.app_carabineros.vistas.PantallaRegistro
import com.example.app_carabineros.vistas.PantallaTrivias
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class Pantalla {
    BIENVENIDA,
    LOGIN,
    REGISTRO,
    PRINCIPAL,
    DOCUMENTOS,
    TRIVIAS,
    CALIFICACIONES
}

@Composable
fun AppNavigation(
    usuarioRepository: UsuarioRepository,
    documentoRepository: DocumentoRepository
) {
    var pantallaActual by remember { mutableStateOf(Pantalla.BIENVENIDA) }
    var usuarioActivo by remember { mutableStateOf<Usuario?>(null) }
    val calificaciones = remember { mutableStateListOf<Calificacion>() }
    val scope = rememberCoroutineScope()

    // Carga las calificaciones desde Render cada vez que cambia el usuario logueado
    LaunchedEffect(usuarioActivo?.rut) {
        val rut = usuarioActivo?.rut
        calificaciones.clear()
        if (rut != null) {
            try {
                val respuesta = withContext(Dispatchers.IO) {
                    RetrofitClient.api.obtenerCalificaciones(rut)
                }
                if (respuesta.isSuccessful) {
                    respuesta.body()?.let { listaRemota ->
                        calificaciones.addAll(listaRemota)
                    }
                }
            } catch (_: Exception) {
                // Si falla la red, la lista queda vacía sin cerrar la app
            }
        }
    }

    when (pantallaActual) {
        Pantalla.BIENVENIDA -> PantallaBienvenida(
            onIrALogin = { pantallaActual = Pantalla.LOGIN },
            onIrARegistro = { pantallaActual = Pantalla.REGISTRO }
        )

        Pantalla.LOGIN -> PantallaLogin(
            usuarioRepository = usuarioRepository,
            onVolver = { pantallaActual = Pantalla.BIENVENIDA },
            onIrARegistro = { pantallaActual = Pantalla.REGISTRO },
            onLoginExitoso = { usuario ->
                usuarioActivo = usuario
                pantallaActual = Pantalla.PRINCIPAL
            }
        )

        Pantalla.REGISTRO -> PantallaRegistro(
            usuarioRepository = usuarioRepository,
            onVolverALogin = { pantallaActual = Pantalla.LOGIN },
            onRegistroExitoso = { pantallaActual = Pantalla.LOGIN }
        )

        Pantalla.PRINCIPAL -> {
            val activo = usuarioActivo
            if (activo != null) {
                PantallaPrincipal(
                    usuario = activo,
                    onCerrarSesion = {
                        usuarioActivo = null
                        calificaciones.clear()
                        pantallaActual = Pantalla.LOGIN
                    },
                    onAbrirDocumentos = {
                        pantallaActual = Pantalla.DOCUMENTOS
                    },
                    onAbrirTrivias = {
                        pantallaActual = Pantalla.TRIVIAS
                    },
                    onAbrirCalificaciones = {
                        pantallaActual = Pantalla.CALIFICACIONES
                    }
                )
            } else {
                pantallaActual = Pantalla.LOGIN
            }
        }

        Pantalla.DOCUMENTOS -> PantallaDocumentos(
            documentoRepository = documentoRepository,
            onVolver = { pantallaActual = Pantalla.PRINCIPAL }
        )

        Pantalla.TRIVIAS -> PantallaTrivias(
            onVolver = { pantallaActual = Pantalla.PRINCIPAL },
            onGuardarNota = { asignatura, evaluacion, nota ->
                val rut = usuarioActivo?.rut ?: return@PantallaTrivias
                val fechaHoy = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
                val nueva = Calificacion(
                    id = 0,
                    rutUsuario = rut,
                    asignatura = asignatura,
                    evaluacion = evaluacion,
                    nota = nota,
                    fecha = fechaHoy
                )

                scope.launch {
                    try {
                        val respuesta = withContext(Dispatchers.IO) {
                            RetrofitClient.api.guardarCalificacion(nueva)
                        }
                        val guardada = if (respuesta.isSuccessful) respuesta.body() else null
                        if (guardada != null) {
                            calificaciones.add(0, guardada)
                        } else {
                            val idLocal = (calificaciones.maxOfOrNull { it.id } ?: 0) + 1
                            calificaciones.add(0, nueva.copy(id = idLocal))
                        }
                    } catch (_: Exception) {
                        val idLocal = (calificaciones.maxOfOrNull { it.id } ?: 0) + 1
                        calificaciones.add(0, nueva.copy(id = idLocal))
                    }
                }
            },
            onIrACalificaciones = {
                pantallaActual = Pantalla.CALIFICACIONES
            }
        )

        Pantalla.CALIFICACIONES -> PantallaCalificaciones(
            calificaciones = calificaciones,
            onVolver = { pantallaActual = Pantalla.PRINCIPAL }
        )
    }
}