package com.sirisdevelopment.motormind.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sirisdevelopment.motormind.engine.EngineConfig
import com.sirisdevelopment.motormind.engine.LlmEngine
import com.sirisdevelopment.motormind.engine.openEngine
import com.sirisdevelopment.motormind.engine.replyText
import com.sirisdevelopment.motormind.finance.CreditBand
import com.sirisdevelopment.motormind.finance.defaultAprTable
import com.sirisdevelopment.motormind.finance.fixed
import com.sirisdevelopment.motormind.finance.monthlyPayment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.time.TimeSource

/** What the screen knows about the model. */
private sealed interface ModelState {
    data object Loading : ModelState
    data class Ready(val engine: LlmEngine, val loadSeconds: Double) : ModelState
    data class Failed(val reason: String) : ModelState
}

/**
 * The first KMP screen: the model loads, the person asks, the model answers,
 * and a payment card shows a figure computed by the shared finance code
 * (never by the model, ADR 0002).
 */
@Composable
fun MotormindScreen(modelPath: String, cacheDir: String?) {
    var model by remember { mutableStateOf<ModelState>(ModelState.Loading) }
    var question by remember { mutableStateOf("I'm just looking. What should I think about first?") }
    var reply by remember { mutableStateOf<String?>(null) }
    var replySeconds by remember { mutableStateOf<Double?>(null) }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(modelPath) {
        val clock = TimeSource.Monotonic.markNow()
        model = try {
            val engine = withContext(Dispatchers.Default) {
                openEngine(EngineConfig(modelPath = modelPath, maxTokens = 2048, cacheDir = cacheDir, systemInstruction = SYSTEM))
            }
            ModelState.Ready(engine, clock.elapsedNow().inWholeMilliseconds / 1000.0)
        } catch (e: Exception) {
            ModelState.Failed(e.message ?: "the model did not load")
        }
    }

    MaterialTheme {
        Surface(Modifier.fillMaxSize()) {
            Column(
                Modifier.fillMaxSize().padding(20.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Spacer(Modifier.height(24.dp))
                Text("Motormind", style = MaterialTheme.typography.headlineMedium)
                Text(
                    when (val m = model) {
                        ModelState.Loading -> "Loading Gemma on this device…"
                        is ModelState.Ready -> "Gemma ready on this device in ${fixed(m.loadSeconds, 1)} s, Kotlin Multiplatform"
                        is ModelState.Failed -> "The model did not load: ${m.reason}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                )
                PaymentCard()
                OutlinedTextField(question, { question = it }, Modifier.fillMaxWidth(), label = { Text("Ask Motormind") })
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        enabled = model is ModelState.Ready && !busy && question.isNotBlank(),
                        onClick = {
                            val engine = (model as ModelState.Ready).engine
                            busy = true
                            scope.launch {
                                val clock = TimeSource.Monotonic.markNow()
                                reply = try {
                                    replyText(withContext(Dispatchers.Default) { engine.send(question) })
                                } catch (e: Exception) {
                                    "Something went wrong: ${e.message}"
                                }
                                replySeconds = clock.elapsedNow().inWholeMilliseconds / 1000.0
                                busy = false
                            }
                        },
                    ) { Text(if (busy) "Thinking…" else "Send") }
                }
                reply?.let {
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text(it)
                            replySeconds?.let { s -> Text("${fixed(s, 1)} s", style = MaterialTheme.typography.labelSmall) }
                        }
                    }
                }
            }
        }
    }
}

/** A payment computed by the shared core, the way a tool result is shown. */
@Composable
private fun PaymentCard() {
    val price = 25000.0
    val months = 60
    val band = CreditBand.GOOD
    val apr = defaultAprTable.aprFor(band, isNew = false)
    val payment = monthlyPayment(price, apr, months)
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("Estimate from the shared Kotlin core", style = MaterialTheme.typography.labelMedium)
            Text("\$${fixed(payment, 2)} a month", style = MaterialTheme.typography.headlineSmall)
            Text(
                "\$${fixed(price, 0)} used, ${band.label.lowercase()} credit (${fixed(apr * 100, 2)}% APR, illustrative), $months months. Estimates only.",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

/** Short on purpose: the full persona and rules come with the core contracts (step 3). */
private const val SYSTEM =
    "You are Motormind, an on-device assistant that helps people explore vehicles. " +
        "Give information, not advice. Answer in two or three short sentences. Never state a price or payment."
