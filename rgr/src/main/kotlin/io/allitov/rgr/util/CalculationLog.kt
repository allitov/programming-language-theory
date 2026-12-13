package io.allitov.rgr.util

import io.allitov.rgr.automaton.State

class CalculationLog {

    private val lines = mutableListOf<String>()
    private var sections = 0

    fun section(title: String) {
        if (lines.isNotEmpty()) lines += ""
        lines += "${++sections}. $title"
    }

    fun step(description: String) {
        lines += "    $description"
    }

    fun clear() {
        lines.clear()
        sections = 0
    }

    val text: String get() = lines.joinToString("\n")

    override fun toString(): String = text

    companion object {

        fun formatStates(states: Collection<State>): String =
            states.sortedWith(compareBy({ it.length }, { it })).joinToString(",", "{", "}")
    }
}
