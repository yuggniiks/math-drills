package com.yug.mathdrills

import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

sealed interface Screen {
    data object Profiles : Screen
    data class Home(val user: User) : Screen
    data class Drill(val user: User, val op: Op) : Screen
    data class Results(val user: User, val op: Op, val answers: List<Answer>, val isBest: Boolean) : Screen
    data class Progress(val user: User, val op: Op) : Screen
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Phones stay portrait; tablets (smallest width 600dp+) use landscape.
        requestedOrientation = if (resources.configuration.smallestScreenWidthDp >= 600)
            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE else ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        val db = Db(applicationContext)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Color(0xFF3D5AFE),
                    secondary = Color(0xFFFF9100),
                    background = Color(0xFFF7F8FF),
                    surface = Color(0xFFF7F8FF),
                )
            ) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    Box(Modifier.safeDrawingPadding()) { App(db) }
                }
            }
        }
    }
}

@Composable
fun App(db: Db) {
    var screen by remember { mutableStateOf<Screen>(Screen.Profiles) }
    val s = screen

    BackHandler(enabled = s !is Screen.Profiles) {
        screen = when (s) {
            is Screen.Home -> Screen.Profiles
            is Screen.Drill -> Screen.Home(s.user)
            is Screen.Results -> Screen.Home(s.user)
            is Screen.Progress -> Screen.Home(s.user)
            Screen.Profiles -> Screen.Profiles
        }
    }

    when (s) {
        Screen.Profiles -> ProfilesScreen(db, onPick = { screen = Screen.Home(it) })
        is Screen.Home -> HomeScreen(
            user = s.user,
            onDrill = { screen = Screen.Drill(s.user, it) },
            onProgress = { screen = Screen.Progress(s.user, Op.ADD) },
            onSwitchUser = { screen = Screen.Profiles },
        )
        is Screen.Drill -> DrillScreen(
            op = s.op,
            onQuit = { screen = Screen.Home(s.user) },
            onFinished = { startedAt, durationMs, answers ->
                val prevBest = db.sessions(s.user.id, s.op).maxOfOrNull { it.correct } ?: -1
                db.saveSession(s.user.id, s.op, startedAt, durationMs, answers)
                val score = answers.count { it.correct }
                screen = Screen.Results(s.user, s.op, answers, isBest = score > prevBest && score > 0)
            },
        )
        is Screen.Results -> ResultsScreen(
            op = s.op, answers = s.answers, isBest = s.isBest,
            onAgain = { screen = Screen.Drill(s.user, s.op) },
            onHome = { screen = Screen.Home(s.user) },
            onProgress = { screen = Screen.Progress(s.user, s.op) },
        )
        is Screen.Progress -> ProgressScreen(
            db = db, user = s.user, op = s.op,
            onOp = { screen = Screen.Progress(s.user, it) },
            onBack = { screen = Screen.Home(s.user) },
        )
    }
}
