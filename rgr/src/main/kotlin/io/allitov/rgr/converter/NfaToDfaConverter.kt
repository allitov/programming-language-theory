package io.allitov.rgr.converter

import io.allitov.rgr.automaton.Dfa
import io.allitov.rgr.automaton.Nfa

class NfaToDfaConverter {

    private fun Set<State>.label(): State = sorted().joinToString(",", "{", "}")

    fun convertToDfa(nfa: Nfa): Dfa {
        val startSet = setOf(nfa.start)
        val names = mutableMapOf(startSet to startSet.label())
        val transitions = mutableMapOf<State, MutableMap<Char, State>>()
        val queue = ArrayDeque<Set<State>>().apply { addLast(startSet) }

        while (queue.isNotEmpty()) {
            val subset = queue.removeFirst()
            val row = mutableMapOf<Char, State>()
            for (symbol in nfa.alphabet) {
                val target = subset.flatMapTo(mutableSetOf()) { nfa.transitions[it]?.get(symbol).orEmpty() }
                if (target.isEmpty()) continue
                val known = names[target]
                if (known == null) {
                    val label = target.label()
                    names[target] = label
                    queue.addLast(target)
                    row[symbol] = label
                } else {
                    row[symbol] = known
                }
            }
            transitions[names.getValue(subset)] = row
        }

        val finish = names.entries
            .filter { (subset, _) -> subset.any { it in nfa.finish } }
            .map { it.value }
            .toSet()

        return Dfa(
            states = names.values.toSet(),
            alphabet = nfa.alphabet,
            start = names.getValue(startSet),
            finish = finish,
            transitions = transitions
        )
    }
}

fun Nfa.convertToDfa(): Dfa = NfaToDfaConverter().convertToDfa(this)