package com.yug.mathdrills

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

@Composable
fun ResultsScreen(op: Op, answers: List<Answer>, isBest: Boolean, onAgain: () -> Unit, onHome: () -> Unit, onProgress: () -> Unit) {
    val correct = answers.count { it.correct }
    val pct = if (answers.isEmpty()) 0 else Math.round(100f * correct / answers.size)
    val avgSec = if (answers.isEmpty()) 0.0 else answers.map { it.ms }.average() / 1000.0
    val missed = answers.filter { !it.correct }

    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Time's up!", fontSize = 36.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        if (isBest) Text("🏆 New personal best!", fontSize = 24.sp, color = Color(0xFFFF8F00), fontWeight = FontWeight.Bold)
        Text("${op.label}: $correct correct out of ${answers.size}", fontSize = 24.sp)
        Text("$pct% correct", fontSize = 24.sp)
        Text(String.format(Locale.US, "%.1f seconds per question", avgSec), fontSize = 20.sp)
        if (missed.isNotEmpty()) {
            Text("Practice these:", fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
            LazyColumn(Modifier.weight(1f)) {
                items(missed) { a ->
                    Row { Text("${a.fact.text} = ${a.fact.answer}", fontSize = 22.sp, modifier = Modifier.weight(1f))
                        Text("you said ${a.given}", fontSize = 18.sp, color = Color.Gray) }
                }
            }
        } else {
            Text(if (answers.isEmpty()) "No answers this time." else "No mistakes!", fontSize = 22.sp, modifier = Modifier.weight(1f))
        }
        Button(onClick = onAgain, modifier = Modifier.fillMaxWidth().height(60.dp)) { Text("Go again", fontSize = 22.sp) }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = onHome, modifier = Modifier.weight(1f).height(52.dp)) { Text("Home") }
            OutlinedButton(onClick = onProgress, modifier = Modifier.weight(1f).height(52.dp)) { Text("Progress") }
        }
    }
}
