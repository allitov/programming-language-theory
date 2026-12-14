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

    fun removeUnreachableStates(nfa: Nfa): Nfa {
        log?.section("Минимизация НКА: удаление недостижимых состояний")
        val reachable = mutableSetOf(nfa.start)
        val queue = ArrayDeque<State>().apply { addLast(nfa.start) }
        while (queue.isNotEmpty()) {
            val state = queue.removeFirst()
            for (targets in nfa.transitions[state]?.values.orEmpty()) {
                for (target in targets) {
                    if (reachable.add(target)) queue.addLast(target)
                }
            }
        }
        val finish = nfa.finish.filterTo(mutableSetOf()) { it in reachable }
        log?.let { logger ->
            logger.step("достижимые состояния: ${CalculationLog.formatStates(reachable)}")
            val removed = nfa.states - reachable
            logger.step(
                if (removed.isEmpty()) "недостижимые состояния отсутствуют"
                else "удалены недостижимые состояния: ${CalculationLog.formatStates(removed)}"
            )
            logger.step("результат: НКА из ${reachable.size} состояний, заключительные ${CalculationLog.formatStates(finish)}")
        }
        return Nfa(
            states = reachable,
            alphabet = nfa.alphabet,
            start = nfa.start,
            finish = finish,
            transitions = nfa.transitions.filterKeys { it in reachable }
        )
    }
}

fun Nfa.convertToNfa(log: CalculationLog? = null): Nfa = EpsilonNfaToNfaConverter(log).convertToNfa(this)

fun Nfa.removeUnreachableStates(log: CalculationLog? = null): Nfa = EpsilonNfaToNfaConverter(log).removeUnreachableStates(this)