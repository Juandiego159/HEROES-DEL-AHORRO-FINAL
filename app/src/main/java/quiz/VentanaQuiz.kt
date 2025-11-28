package com.example.heroesdelahorro.ventanas.quiz

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.heroesdelahorro.memoria.datastore.UserPrefs
import kotlinx.coroutines.launch

private const val REWARD = 20
private const val PENALTY = 20
private const val DEBT_LIMIT = 150

data class QuizQuestion(
    val text: String,
    val options: List<String>,
    val correct: Int // índice correcto en options
)

private fun sampleQuestions(): List<QuizQuestion> = listOf(
    QuizQuestion("¿Cuál es el metal cuyo símbolo químico es Au?", listOf("Plata", "Oro", "Cobre", "Aluminio"), 1),
    QuizQuestion("¿En qué continente está Egipto?", listOf("Asia", "África", "Europa", "Oceanía"), 1),
    QuizQuestion("Autor de 'Cien años de soledad'", listOf("Vargas Llosa", "Cortázar", "García Márquez", "Borges"), 2),
    QuizQuestion("¿Planeta más grande del Sistema Solar?", listOf("Saturno", "Júpiter", "Neptuno", "Urano"), 1),
    QuizQuestion("Capital de Canadá", listOf("Toronto", "Vancouver", "Ottawa", "Montreal"), 2),
    QuizQuestion("Número de lados de un heptágono", listOf("6", "7", "8", "9"), 1),
    QuizQuestion("¿Quién pintó la Mona Lisa?", listOf("Miguel Ángel", "Da Vinci", "Velázquez", "Picasso"), 1),
    QuizQuestion("Río más largo del mundo", listOf("Nilo", "Amazonas", "Yangtsé", "Misisipi"), 1),
    QuizQuestion("Lengua oficial de Brasil", listOf("Español", "Portugués", "Francés", "Italiano"), 1),
    QuizQuestion("¿Qué gas abunda más en el aire que respiramos?", listOf("Oxígeno", "Nitrógeno", "CO₂", "Helio"), 1)
)

@Composable
fun VentanaQuiz(nav: NavController) {
    val ctx = LocalContext.current
    val prefs = remember { UserPrefs(ctx) }
    val scope = rememberCoroutineScope()

    val coins by prefs.coinsFlow.collectAsState(initial = 0)
    val debt  by prefs.debtFlow.collectAsState(initial = 0)
    val lives by prefs.livesFlow.collectAsState(initial = 0)
    val coinsDisplay = coins - debt

    val preguntas = remember { sampleQuestions().shuffled() }
    var idx by remember { mutableStateOf(0) }
    var selected by remember { mutableStateOf<Int?>(null) }
    var answered by remember { mutableStateOf(false) }
    var aciertos by remember { mutableStateOf(0) }
    var neto by remember { mutableStateOf(0) } // balance de esta sesión

    val q = preguntas[idx]

    fun confirmar() {
        if (answered || selected == null) return
        answered = true
        val correcta = (selected == q.correct)
        scope.launch {
            if (correcta) {
                prefs.abonarPagandoDeudaPrimero(REWARD) // suma y primero paga deuda
                neto += REWARD
                aciertos++
            } else {
                prefs.trySpendWithDebt(PENALTY, DEBT_LIMIT) // resta; si falta, usa crédito
                neto -= PENALTY
            }
        }
    }

    fun siguiente() {
        if (idx < preguntas.lastIndex) {
            idx++; selected = null; answered = false
        } else {
            nav.popBackStack() // termina y vuelve
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Quiz (10 preguntas)", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("💰 ${coinsDisplay}  ❤️ $lives")
        }

        LinearProgressIndicator(
            progress = (idx + 1) / 10f,
            modifier = Modifier.fillMaxWidth().height(8.dp)
        )
        Text("Pregunta ${idx + 1} de 10")

        // Pregunta + opciones
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp)) {
                Text(q.text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(12.dp))
                q.options.forEachIndexed { i, opt ->
                    val selectedThis = selected == i
                    val correcto = answered && i == q.correct
                    val incorrectoSel = answered && selectedThis && i != q.correct
                    val bg = when {
                        correcto -> Color(0xFFD9F99D)     // verde suave
                        incorrectoSel -> Color(0xFFFCA5A5) // rojo suave
                        selectedThis -> Color(0xFFE5E7EB)
                        else -> Color(0xFFF8FAFC)
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .background(bg, RoundedCornerShape(12.dp))
                            .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(12.dp))
                            .clickable(enabled = !answered) { selected = i }
                            .padding(12.dp)
                    ) { Text(opt) }
                }
            }
        }

        // Botones
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = ::confirmar, enabled = !answered && selected != null) { Text("Confirmar") }
            OutlinedButton(onClick = ::siguiente, enabled = answered) {
                Text(if (idx == 9) "Terminar" else "Siguiente")
            }
            Spacer(Modifier.weight(1f))
            Text("✔ $aciertos  ·  Δ ${if (neto >= 0) "+$neto" else "$neto"}")
        }

        Text(
            "Reglas: acierto +$REWARD, fallo −$PENALTY. Si no hay saldo, se usa crédito (límite $DEBT_LIMIT).",
            color = Color(0xFF475569)
        )
    }
}
