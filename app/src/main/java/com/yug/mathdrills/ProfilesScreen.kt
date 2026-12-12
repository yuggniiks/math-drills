package com.yug.mathdrills

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ProfilesScreen(db: Db, onPick: (User) -> Unit) {
    var users by remember { mutableStateOf(db.users()) }
    var adding by remember { mutableStateOf(users.isEmpty()) }
    var toDelete by remember { mutableStateOf<User?>(null) }

    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text("Math Drills", fontSize = 36.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text("Who's playing?", fontSize = 22.sp)
        Spacer(Modifier.height(16.dp))
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(users, key = { it.id }) { u ->
                Card(onClick = { onPick(u) }, modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(horizontal = 20.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(u.name, fontSize = 26.sp, modifier = Modifier.weight(1f))
                        TextButton(onClick = { toDelete = u }) { Text("Delete") }
                    }
                }
            }
        }
        Button(onClick = { adding = true }, modifier = Modifier.fillMaxWidth().height(60.dp)) {
            Text("+ New player", fontSize = 22.sp)
        }
    }

    if (adding) {
        var name by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { adding = false },
            title = { Text("New player") },
            text = { OutlinedTextField(value = name, onValueChange = { name = it.take(20) }, label = { Text("Name") }, singleLine = true) },
            confirmButton = {
                TextButton(enabled = name.isNotBlank(), onClick = {
                    db.addUser(name); users = db.users(); adding = false
                }) { Text("Add") }
            },
            dismissButton = { TextButton(onClick = { adding = false }) { Text("Cancel") } },
        )
    }

    toDelete?.let { u ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Delete ${u.name}?") },
            text = { Text("This removes the player and all of their scores.") },
            confirmButton = {
                TextButton(onClick = { db.deleteUser(u.id); users = db.users(); toDelete = null }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Cancel") } },
        )
    }
}

@Composable
fun HomeScreen(user: User, onDrill: (Op) -> Unit, onProgress: () -> Unit, onSwitchUser: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Hi, ${user.name}!", fontSize = 30.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            TextButton(onClick = onSwitchUser) { Text("Switch player") }
        }
        Text("Pick a 1-minute challenge:", fontSize = 20.sp)
        val colors = listOf(0xFF43A047, 0xFFE53935, 0xFF8E24AA)
        Op.entries.forEachIndexed { i, op ->
            Button(
                onClick = { onDrill(op) },
                modifier = Modifier.fillMaxWidth().height(90.dp),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = androidx.compose.ui.graphics.Color(colors[i])),
            ) { Text("${op.symbol}  ${op.label}", fontSize = 28.sp) }
        }
        Spacer(Modifier.weight(1f))
        Button(onClick = onProgress, modifier = Modifier.fillMaxWidth().height(60.dp)) { Text("My progress", fontSize = 22.sp) }
    }
}
