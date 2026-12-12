package io.allitov.rgr.automaton

typealias State = String

const val EPSILON: Char = 'ε'

abstract class FiniteAutomaton(
    val states: Set<State>,
    val alphabet: Set<Char>,
    val start: State,
    val finish: Set<State>
) : Automaton {

    init {
        require(states.isNotEmpty()) { "At least one state must be defined." }
        require(start in states) { "Start state '$start' must be in '$states'." }
        require(finish.all { it in states }) { "Finish states '$finish' must be in '$states'." }
    }

}