package io.allitov.rgr.converter

import io.allitov.rgr.automaton.Dfa
import io.allitov.rgr.automaton.Nfa
import io.allitov.rgr.util.CalculationLog

class NfaToDfaConverter(private val log: CalculationLog? = null) {

    private fun Set<State>.label(): State = sorted().joinToString(",", "{", "}")

    fun convertToDfa(nfa: Nfa): Dfa {
        log?.section("Преобразование НКА в ДКА (метод подмножеств)")
        val startSet = setOf(nfa.start)
        val names = mutableMapOf(startSet to startSet.label())
        val transitions = mutableMapOf<State, MutableMap<Char, State>>()
        val queue = ArrayDeque<Set<State>>().apply { addLast(startSet) }
        log?.step("начальное состояние ДКА: ${startSet.label()} — подмножество из начального состояния НКА ${nfa.start}")

        while (queue.isNotEmpty()) {
            val subset = queue.removeFirst()
            val label = names.getValue(subset)
            log?.step("состояние $label:")
            val row = mutableMapOf<Char, State>()
            for (symbol in nfa.alphabet) {
                val target = subset.flatMapTo(mutableSetOf()) { nfa.transitions[it]?.get(symbol).orEmpty() }
                if (target.isEmpty()) {
                    log?.step("δ($label, $symbol) = ∅")
                    continue
                }
                val known = names[target]
                if (known == null) {
                    val newLabel = target.label()
                    names[target] = newLabel
                    queue.addLast(target)
                    row[symbol] = newLabel
                    log?.step("δ($label, $symbol) = $newLabel → новое состояние")
                } else {
                    row[symbol] = known
                    log?.step("δ($label, $symbol) = $known (уже построено)")
                }
            }
            transitions[names.getValue(subset)] = row
        }

        val finish = names.entries
            .filter { (subset, _) -> subset.any { it in nfa.finish } }
            .map { it.value }
            .toSet()

        log?.step("результат: заключительные состояния ДКА — ${finish.sorted().joinToString("; ")} " +
            "(подмножества, содержащие заключительное состояние НКА)")

        return Dfa(
            states = names.values.toSet(),
            alphabet = nfa.alphabet,
            start = names.getValue(startSet),
            finish = finish,
            transitions = transitions
        )
    }
}

fun Nfa.convertToDfa(log: CalculationLog? = null): Dfa = NfaToDfaConverter(log).convertToDfa(this)