package io.allitov.rgr.converter

import io.allitov.rgr.automaton.EPSILON
import io.allitov.rgr.automaton.Nfa

class EpsilonNfaToNfaConverter {

    fun convertToNfa(nfa: Nfa): Nfa {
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
        return Nfa(
            states = nfa.states,
            alphabet = nfa.alphabet,
            start = nfa.start,
            finish = finish,
            transitions = transitions
        )
    }
}

fun Nfa.convertToNfa(): Nfa = EpsilonNfaToNfaConverter().convertToNfa(this)