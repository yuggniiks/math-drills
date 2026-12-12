package com.yug.mathdrills

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class User(val id: Long, val name: String)

data class Answer(val fact: Fact, val given: Int, val correct: Boolean, val ms: Long)

data class Session(
    val id: Long, val op: Op, val startedAt: Long, val durationMs: Long,
    val attempted: Int, val correct: Int,
) {
    val percent: Int get() = if (attempted == 0) 0 else Math.round(100f * correct / attempted)
}

data class FactStat(val fact: Fact, val tries: Int, val misses: Int, val avgMs: Long)

class Db(context: Context) : SQLiteOpenHelper(context, "mathdrills.db", null, 1) {

    override fun onConfigure(db: SQLiteDatabase) { db.setForeignKeyConstraintsEnabled(true) }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE users(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, created_at INTEGER NOT NULL)")
        db.execSQL(
            "CREATE TABLE sessions(id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE, op TEXT NOT NULL, " +
                "started_at INTEGER NOT NULL, duration_ms INTEGER NOT NULL, attempted INTEGER NOT NULL, correct INTEGER NOT NULL)"
        )
        db.execSQL(
            "CREATE TABLE answers(id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "session_id INTEGER NOT NULL REFERENCES sessions(id) ON DELETE CASCADE, user_id INTEGER NOT NULL, " +
                "op TEXT NOT NULL, a INTEGER NOT NULL, b INTEGER NOT NULL, given INTEGER NOT NULL, " +
                "correct INTEGER NOT NULL, ms INTEGER NOT NULL)"
        )
        db.execSQL("CREATE INDEX idx_answers_user ON answers(user_id, op)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}

    fun users(): List<User> = readableDatabase.rawQuery("SELECT id, name FROM users ORDER BY name COLLATE NOCASE", null).use { c ->
        buildList { while (c.moveToNext()) add(User(c.getLong(0), c.getString(1))) }
    }

    fun addUser(name: String): Long = writableDatabase.insert("users", null, ContentValues().apply {
        put("name", name.trim()); put("created_at", System.currentTimeMillis())
    })

    fun deleteUser(id: Long) { writableDatabase.delete("users", "id=?", arrayOf(id.toString())) }

    fun saveSession(userId: Long, op: Op, startedAt: Long, durationMs: Long, answers: List<Answer>): Long {
        val db = writableDatabase
        db.beginTransaction()
        try {
            val sid = db.insert("sessions", null, ContentValues().apply {
                put("user_id", userId); put("op", op.name); put("started_at", startedAt)
                put("duration_ms", durationMs); put("attempted", answers.size)
                put("correct", answers.count { it.correct })
            })
            for (a in answers) db.insert("answers", null, ContentValues().apply {
                put("session_id", sid); put("user_id", userId); put("op", op.name)
                put("a", a.fact.a); put("b", a.fact.b); put("given", a.given)
                put("correct", if (a.correct) 1 else 0); put("ms", a.ms)
            })
            db.setTransactionSuccessful()
            return sid
        } finally { db.endTransaction() }
    }

    fun sessions(userId: Long, op: Op): List<Session> = readableDatabase.rawQuery(
        "SELECT id, op, started_at, duration_ms, attempted, correct FROM sessions WHERE user_id=? AND op=? ORDER BY started_at DESC",
        arrayOf(userId.toString(), op.name)
    ).use { c ->
        buildList {
            while (c.moveToNext()) add(Session(c.getLong(0), Op.valueOf(c.getString(1)), c.getLong(2), c.getLong(3), c.getInt(4), c.getInt(5)))
        }
    }

    /** Per-fact accuracy and speed across all of a user's sessions for one module. */
    fun factStats(userId: Long, op: Op): List<FactStat> = readableDatabase.rawQuery(
        "SELECT a, b, COUNT(*), SUM(1-correct), AVG(ms) FROM answers WHERE user_id=? AND op=? GROUP BY a, b",
        arrayOf(userId.toString(), op.name)
    ).use { c ->
        buildList {
            while (c.moveToNext()) add(FactStat(Fact(c.getInt(0), c.getInt(1), op), c.getInt(2), c.getInt(3), c.getLong(4)))
        }
    }
}
