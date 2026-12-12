package io.allitov.rgr.automaton

class Nfa(
    states: Set<State>,
    alphabet: Set<Char>,
    start: State,
    finish: Set<State>,
    val transitions: Map<State, Map<Char, Set<State>>>
) : FiniteAutomaton(states, alphabet, start, finish) {

    override fun accept(input: String): Boolean {
        var current: Set<State> = epsilonClosure(setOf(start))
        for (symbol in input) {
            current = current.flatMapTo(mutableSetOf()) { transitions[it]?.get(symbol).orEmpty() }
            if (current.isEmpty()) return false
            current = epsilonClosure(current)
        }
        return current.any { it in finish }
    }

    private fun epsilonClosure(states: Set<State>): Set<State> {
        val closure = states.toMutableSet()
        val queue = ArrayDeque(states)
        while (queue.isNotEmpty()) {
            for (target in transitions[queue.removeFirst()]?.get(EPSILON).orEmpty()) {
                if (closure.add(target)) queue.addLast(target)
            }
        }
        return closure
    }

}