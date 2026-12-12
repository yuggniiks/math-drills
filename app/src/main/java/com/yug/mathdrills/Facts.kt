package com.yug.mathdrills

/** Highest number used in facts. GUESS: 0–10 suits kids just learning; change here. */
const val MAX_NUM = 10

enum class Op(val label: String, val symbol: String) {
    ADD("Addition", "+"),
    SUB("Subtraction", "−"),
    MUL("Multiplication", "×");
}

data class Fact(val a: Int, val b: Int, val op: Op) {
    val answer: Int
        get() = when (op) {
            Op.ADD -> a + b
            Op.SUB -> a - b
            Op.MUL -> a * b
        }
    val text: String get() = "$a ${op.symbol} $b"
}

object Facts {
    /**
     * Every combination for the module.
     * Add / Multiply: 0..MAX with 0..MAX (121 facts each).
     * Subtract: the reverse of the addition facts, e.g. 13 − 5, so answers are 0..MAX and never negative.
     */
    fun all(op: Op): List<Fact> = buildList {
        for (x in 0..MAX_NUM) for (y in 0..MAX_NUM) {
            add(if (op == Op.SUB) Fact(x + y, x, op) else Fact(x, y, op))
        }
    }
}

/** Shuffled deck of every fact; reshuffles when used up and avoids repeating the same fact back to back. */
class Deck(op: Op) {
    private val facts = Facts.all(op)
    private var queue = ArrayDeque<Fact>()
    private var last: Fact? = null

    fun next(): Fact {
        if (queue.isEmpty()) {
            val s = facts.shuffled().toMutableList()
            if (s.first() == last && s.size > 1) s.add(s.removeAt(0))
            queue = ArrayDeque(s)
        }
        return queue.removeFirst().also { last = it }
    }
}
