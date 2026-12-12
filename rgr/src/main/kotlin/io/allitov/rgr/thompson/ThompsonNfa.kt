package io.allitov.rgr.thompson

class State(val id: Int) {
    val transitions = mutableListOf<Transition>()
    val epsilon = mutableListOf<State>()

    fun addSymbol(symbol: Char, to: State) = transitions.add(Transition(symbol, to))

    fun addEpsilon(to: State) = epsilon.add(to)

    override fun toString() = "q$id"
}

class Transition(val symbol: Char, to: State)

class ThompsonNfa(val start: State, val final: State)