package io.allitov.rgr.ui

import io.allitov.rgr.automaton.Dfa
import io.allitov.rgr.automaton.EPSILON
import io.allitov.rgr.automaton.FiniteAutomaton
import io.allitov.rgr.automaton.Nfa
import io.allitov.rgr.automaton.State

object AutomatonFormatter {

    private const val EMPTY_CELL = "∅"
    private const val TABLE_HEADER = "состояние \\ вход"
    private val stateOrder = compareBy<State>({ it.length }, { it })

    fun formatEpsilonNfa(nfa: Nfa): String =
        format("ε-НКА (алгоритм Томпсона)", nfa, nfa.transitions, withEpsilon = true)

    fun formatNfa(nfa: Nfa): String =
        format(
            "НКА (после устранения ε-переходов и недостижимых состояний)",
            nfa,
            nfa.transitions.mapValues { (_, row) -> row.filterKeys { it != EPSILON } },
            withEpsilon = false
        )

    fun formatDfa(dfa: Dfa): String =
        format(
            "ДКА (метод подмножеств)",
            dfa,
            dfa.transitions.mapValues { (_, row) -> row.mapValues { (_, target) -> setOf(target) } },
            withEpsilon = false
        )

    private fun format(
        kind: String,
        automaton: FiniteAutomaton,
        transitions: Map<State, Map<Char, Set<State>>>,
        withEpsilon: Boolean
    ): String {
        val columns = automaton.alphabet.sorted() + if (withEpsilon) listOf(EPSILON) else emptyList()
        val states = states(automaton.states)
        return buildString {
            append("$kind: M = (${braces(states)}, ${braces(columns.map { "$it" })}, δ, ${automaton.start}, ")
            appendLine("${braces(states(automaton.finish))})")
            appendLine()
            appendLine(table(states, columns, transitions))
            appendLine()
        }
    }

    private fun table(rows: List<State>, columns: List<Char>, transitions: Map<State, Map<Char, Set<State>>>): String {
        val header = listOf(TABLE_HEADER) + columns.map { "$it" }
        val body = rows.map { state -> listOf(state) + columns.map { symbol -> cell(transitions[state]?.get(symbol)) } }
        val width = (header + body.flatten()).maxOf { it.length }
        val lines = mutableListOf(
            header.joinToString(" | ") { it.padEnd(width) },
            List(header.size) { "-".repeat(width) }.joinToString("-+-")
        )
        lines += body.map { it.joinToString(" | ") { cell -> cell.padEnd(width) } }
        return lines.joinToString("\n")
    }

    private fun cell(targets: Set<State>?): String =
        if (targets.isNullOrEmpty()) EMPTY_CELL else braces(states(targets))

    private fun states(states: Set<State>): List<State> = states.sortedWith(stateOrder)

    private fun braces(items: List<String>): String = items.joinToString(",", "{", "}")
}
