package com.example.app_carabineros.model

import kotlin.math.roundToInt

data class PreguntaTrivia(
    val id: Int,
    val asignatura: String,
    val enunciado: String,
    val opciones: List<String>,
    val indiceCorrecto: Int
)

data class Calificacion(
    val id: Int? = null,
    val rutUsuario: String = "",
    val asignatura: String,
    val evaluacion: String,
    val nota: Double,
    val fecha: String
)

object DatosAcademicosIniciales {

    val preguntasEsfocar = listOf(
        PreguntaTrivia(
            id = 1,
            asignatura = "Doctrina Institucional",
            enunciado = "¿Cuál es el lema institucional de Carabineros de Chile?",
            opciones = listOf(
                "Orden y Patria",
                "Honor y Lealtad",
                "Servicio y Disciplina",
                "Seguridad y Justicia"
            ),
            indiceCorrecto = 0
        ),
        PreguntaTrivia(
            id = 2,
            asignatura = "Procedimientos Policiales",
            enunciado = "¿Cuál es el plazo máximo general de detención por flagrancia antes de poner al detenido a disposición del tribunal?",
            opciones = listOf(
                "12 horas",
                "24 horas",
                "48 horas",
                "72 horas"
            ),
            indiceCorrecto = 1
        ),
        PreguntaTrivia(
            id = 3,
            asignatura = "Derecho Procesal Penal",
            enunciado = "¿Qué organismo dirige en forma exclusiva la investigación de los hechos constitutivos de delito en Chile?",
            opciones = listOf(
                "Poder Judicial",
                "Defensoría Penal Pública",
                "Ministerio Público (Fiscalía)",
                "Ministerio del Interior"
            ),
            indiceCorrecto = 2
        ),
        PreguntaTrivia(
            id = 4,
            asignatura = "Tránsito y Seguridad Vial",
            enunciado = "¿Cuál es el límite máximo de velocidad en zona urbana para vehículos livianos según la Ley de Tránsito en Chile?",
            opciones = listOf(
                "40 km/h",
                "50 km/h",
                "60 km/h",
                "70 km/h"
            ),
            indiceCorrecto = 1
        ),
        PreguntaTrivia(
            id = 5,
            asignatura = "Derechos Humanos",
            enunciado = "¿Qué principio rige el uso de la fuerza policial ante una agresión?",
            opciones = listOf(
                "Solo rapidez operativa",
                "Legalidad, necesidad y proporcionalidad",
                "Uso inmediato de fuerza letal",
                "Discrecionalidad absoluta"
            ),
            indiceCorrecto = 1
        )
    )

    fun calcularNotaChilena(correctas: Int, total: Int): Double {
        if (total <= 0) return 1.0
        val puntaje = correctas.toDouble()
        val maximo = total.toDouble()
        val corte = maximo * 0.6

        val notaCruda = if (puntaje < corte) {
            1.0 + 3.0 * (puntaje / corte)
        } else {
            4.0 + 3.0 * ((puntaje - corte) / (maximo - corte))
        }
        return (notaCruda * 10.0).roundToInt() / 10.0
    }
}