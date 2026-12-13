package io.allitov.rgr.automaton

class Dfa(
    states: Set<State>,
    alphabet: Set<Char>,
    start: State,
    finish: Set<State>,
    val transitions: Map<State, Map<Char, State>>
) : FiniteAutomaton(states, alphabet, start, finish) {

    override fun accept(input: String): Boolean {
        var current = start
        for (symbol in input) {
            current = transitions[current]?.get(symbol) ?: return false
        }
        return current in finish
    }
}