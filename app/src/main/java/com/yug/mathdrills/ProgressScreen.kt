package com.yug.mathdrills

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProgressScreen(db: Db, user: User, op: Op, onOp: (Op) -> Unit, onBack: () -> Unit) {
    val sessions = remember(user, op) { db.sessions(user.id, op) }
    val stats = remember(user, op) { db.factStats(user.id, op).associateBy { it.fact } }
    val fmt = remember { SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()) }

    Column(Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("${user.name}'s progress", fontSize = 26.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            TextButton(onClick = onBack) { Text("Back") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Op.entries.forEach { o -> FilterChip(selected = o == op, onClick = { onOp(o) }, label = { Text(o.label) }) }
        }

        if (sessions.isEmpty()) {
            Text("No ${op.label.lowercase()} drills yet.", fontSize = 20.sp)
            return@Column
        }

        val best = sessions.maxOf { it.correct }
        val recent = sessions.take(5)
        val recentPct = Math.round(recent.sumOf { it.correct } * 100f / recent.sumOf { it.attempted }.coerceAtLeast(1))
        Text("Drills: ${sessions.size}   Best: $best correct   Last 5: $recentPct% right", fontSize = 18.sp)

        Text("Correct per minute (oldest → newest)", fontWeight = FontWeight.Bold)
        val chart = sessions.take(20).reversed()
        Row(Modifier.fillMaxWidth().height(120.dp), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.Bottom) {
            chart.forEach { s ->
                Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.Bottom, horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${s.correct}", fontSize = 10.sp)
                    Box(Modifier.fillMaxWidth().fillMaxHeight((s.correct.toFloat() / best.coerceAtLeast(1)).coerceIn(0.02f, 0.85f)).background(Color(0xFF3D5AFE)))
                }
            }
        }

        Text("Fact map", fontWeight = FontWeight.Bold)
        Text("Green = solid, yellow = slow or some misses, red = often missed, grey = not seen yet", fontSize = 12.sp, color = Color.Gray)
        FactGrid(op, stats)

        Text("Recent drills", fontWeight = FontWeight.Bold)
        sessions.take(15).forEach { s ->
            Row { Text(fmt.format(Date(s.startedAt)), modifier = Modifier.weight(1f))
                Text("${s.correct}/${s.attempted}  (${s.percent}%)") }
        }
    }
}

/** Rows = first number, columns = second number. For subtraction rows/cols are the number taken away / the answer. */
@Composable
private fun FactGrid(op: Op, stats: Map<Fact, FactStat>) {
    val cell = 26.dp
    Column {
        Row {
            Box(Modifier.size(cell), contentAlignment = Alignment.Center) { Text(op.symbol, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
            for (y in 0..MAX_NUM) Box(Modifier.size(cell), contentAlignment = Alignment.Center) { Text("$y", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
        }
        for (x in 0..MAX_NUM) Row {
            Box(Modifier.size(cell), contentAlignment = Alignment.Center) { Text("$x", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            for (y in 0..MAX_NUM) {
                val f = if (op == Op.SUB) Fact(x + y, x, op) else Fact(x, y, op)
                val st = stats[f]
                val color = when {
                    st == null -> Color(0xFFE0E0E0)
                    st.misses * 1f / st.tries >= 0.3f -> Color(0xFFEF5350)
                    st.misses > 0 || st.avgMs > 3000 -> Color(0xFFFFCA28)
                    else -> Color(0xFF66BB6A)
                }
                Box(Modifier.size(cell).padding(1.dp).background(color))
            }
        }
    }
}
