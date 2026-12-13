package io.allitov.rgr.converter

import io.allitov.rgr.automaton.EPSILON
import io.allitov.rgr.automaton.Nfa
import io.allitov.rgr.util.CalculationLog

class EpsilonNfaToNfaConverter(private val log: CalculationLog? = null) {

    fun convertToNfa(nfa: Nfa): Nfa {
        log?.section("Устранение ε-переходов: построение НКА")
        val closures = nfa.states.associateWith { nfa.epsilonClosure(setOf(it)) }
        val transitions = mutableMapOf<State, MutableMap<Char, MutableSet<State>>>()
        for ((state, closure) in closures) {
            for (source in closure) {
                for ((symbol, targets) in nfa.transitions[source].orEmpty()) {
                    if (symbol == EPSILON) continue
                    transitions.getOrPut(state) { mutableMapOf() }
                        .getOrPut(symbol) { mutableSetOf() }
                        .addAll(targets)
                }
            }
        }
        val finish = nfa.states.filterTo(mutableSetOf()) { state ->
            closures.getValue(state).any { it in nfa.finish }
        }
        log?.let { logger ->
            for (state in nfa.states.sortedWith(compareBy({ it.length }, { it }))) {
                val closure = closures.getValue(state)
                logger.step("ε-замыкание($state) = ${CalculationLog.formatStates(closure)}")
                for (symbol in nfa.alphabet.sorted()) {
                    val sources = closure.filter { source -> nfa.transitions[source]?.get(symbol).orEmpty().isNotEmpty() }
                    val targets = transitions[state]?.get(symbol).orEmpty()
                    logger.step(
                        "δ'($state, $symbol) = " +
                            if (sources.isEmpty()) "∅"
                            else sources.joinToString(" ∪ ") { source -> "δ($source, $symbol)" } +
                                " = ${CalculationLog.formatStates(targets)}"
                    )
                }
            }
            logger.step("результат: заключительные состояния ${CalculationLog.formatStates(finish)} — " +
                "состояния, чьё ε-замыкание пересекается с заключительными состояниями ε-НКА")
        }
        return Nfa(
            states = nfa.states,
            alphabet = nfa.alphabet,
            start = nfa.start,
            finish = finish,
            transitions = transitions
        )
    }
}

fun Nfa.convertToNfa(log: CalculationLog? = null): Nfa = EpsilonNfaToNfaConverter(log).convertToNfa(this)