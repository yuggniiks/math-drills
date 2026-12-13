package com.yug.mathdrills

import android.os.SystemClock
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

const val DRILL_MS = 60_000L
private val Green = Color(0xFF2E7D32)
private val Red = Color(0xFFC62828)

@Composable
fun DrillScreen(op: Op, onQuit: () -> Unit, onFinished: (startedAt: Long, durationMs: Long, answers: List<Answer>) -> Unit) {
    var countdown by remember { mutableIntStateOf(3) }
    var started by remember { mutableStateOf(false) }

    if (!started) {
        Column(Modifier.fillMaxSize().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text(op.label, fontSize = 34.sp, fontWeight = FontWeight.Bold)
            Text("Answer as many as you can in 1 minute!", fontSize = 20.sp)
            Spacer(Modifier.height(30.dp))
            Text("$countdown", fontSize = 120.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(30.dp))
            TextButton(onClick = onQuit) { Text("Back") }
        }
        LaunchedEffect(Unit) {
            while (countdown > 0) { delay(1000); countdown-- }
            started = true
        }
        return
    }

    val deck = remember { Deck(op) }
    var fact by remember { mutableStateOf(deck.next()) }
    var input by remember { mutableStateOf("") }
    val answers = remember { mutableStateListOf<Answer>() }
    val startWall = remember { System.currentTimeMillis() }
    val start = remember { SystemClock.elapsedRealtime() }
    var shownAt by remember { mutableLongStateOf(start) }
    var remaining by remember { mutableLongStateOf(DRILL_MS) }
    var feedback by remember { mutableStateOf<Pair<String, Boolean>?>(null) }
    var done by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            remaining = (DRILL_MS - (SystemClock.elapsedRealtime() - start)).coerceAtLeast(0)
            if (remaining == 0L) break
            delay(50)
        }
        done = true
        onFinished(startWall, DRILL_MS, answers.toList())
    }

    fun submit() {
        if (input.isEmpty() || done) return
        val now = SystemClock.elapsedRealtime()
        val given = input.toInt()
        val ok = given == fact.answer
        answers += Answer(fact, given, ok, now - shownAt)
        feedback = if (ok) "Correct!" to true else "${fact.text} = ${fact.answer}" to false
        fact = deck.next()
        input = ""
        shownAt = now
    }

    Column(Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onQuit) { Text("Quit") }
            Spacer(Modifier.weight(1f))
            Text("✓ ${answers.count { it.correct }}", fontSize = 22.sp, color = Green, fontWeight = FontWeight.Bold)
            Spacer(Modifier.padding(8.dp))
            Text("${(remaining + 999) / 1000}s", fontSize = 26.sp, fontWeight = FontWeight.Bold,
                color = if (remaining < 10_000) Red else MaterialTheme.colorScheme.onBackground)
        }
        LinearProgressIndicator(progress = { remaining.toFloat() / DRILL_MS }, modifier = Modifier.fillMaxWidth().height(8.dp))

        val question: @Composable () -> Unit = {
            Text(fact.text, fontSize = 72.sp, fontWeight = FontWeight.Bold)
            Box(
                Modifier.padding(top = 8.dp).background(Color.White, RoundedCornerShape(12.dp)).padding(horizontal = 40.dp, vertical = 4.dp),
            ) { Text(input.ifEmpty { "?" }, fontSize = 60.sp, color = if (input.isEmpty()) Color.LightGray else Color.Black) }
            Text(feedback?.first ?: " ", fontSize = 22.sp, color = if (feedback?.second == true) Green else Red, modifier = Modifier.padding(top = 8.dp))
        }
        val keypad: @Composable (Modifier) -> Unit = { m ->
            Keypad(
                modifier = m,
                onDigit = { d -> if (input.length < 3) input = (input + d).trimStart('0').ifEmpty { "0" } },
                onBack = { input = input.dropLast(1) },
                onGo = { submit() },
            )
        }

        if (isLandscape()) {
            // Tablet: question on the left, keypad on the right.
            Row(Modifier.fillMaxWidth().weight(1f).padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) { question() }
                keypad(Modifier.weight(1f).widthIn(max = 480.dp))
            }
        } else {
            Spacer(Modifier.weight(1f))
            question()
            Spacer(Modifier.weight(1f))
            keypad(Modifier)
        }
    }
}

@Composable
private fun Keypad(modifier: Modifier, onDigit: (Char) -> Unit, onBack: () -> Unit, onGo: () -> Unit) {
    val rows = listOf("123", "456", "789")
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { r ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                r.forEach { c -> Key(c.toString(), Modifier.weight(1f)) { onDigit(c) } }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Key("⌫", Modifier.weight(1f), color = Color(0xFF757575)) { onBack() }
            Key("0", Modifier.weight(1f)) { onDigit('0') }
            Key("Go", Modifier.weight(1f), color = Green) { onGo() }
        }
    }
}

@Composable
private fun Key(label: String, modifier: Modifier, color: Color = MaterialTheme.colorScheme.primary, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.height(72.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color),
    ) { Text(label, fontSize = 32.sp) }
}

@Composable
fun isLandscape(): Boolean = LocalConfiguration.current.let { it.screenWidthDp > it.screenHeightDp }
