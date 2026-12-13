package io.allitov.rgr.converter

import io.allitov.rgr.automaton.EPSILON
import io.allitov.rgr.automaton.Nfa
import io.allitov.rgr.regexp.RegexpTree
import io.allitov.rgr.util.CalculationLog

typealias State = String

typealias Fragment = Pair<State, State>
val Fragment.start: State get() = first
val Fragment.finish: State get() = second

private fun Fragment.describe(): String = "[$start → $finish]"

private fun states(vararg states: State): String = states.sorted().joinToString(",", "{", "}")

class RegexpTreeToEpsilonNfaConverter(private val log: CalculationLog? = null) {

    private val table = TransitionTable()
    private var currentStateId = 0

    private fun createState(): State = "q${currentStateId++}"

    fun convertToEpsilonNfa(tree: RegexpTree): Nfa {
        log?.section("Построение ε-НКА из регулярного выражения (алгоритм Томпсона)")
        val fragment = build(tree)
        log?.step("результат: ε-НКА готов (вход ${fragment.start}, выход ${fragment.finish})")
        return Nfa(
            states = setOf(fragment.start) + table.states,
            alphabet = table.alphabet,
            start = fragment.start,
            finish = setOf(fragment.finish),
            transitions = table.toMap()
        )
    }

    private fun build(node: RegexpTree): Fragment = when (node) {
        is RegexpTree.Alt -> processAlt(node.left, node.right)
        is RegexpTree.Concat -> processConcat(node.left, node.right)
        is RegexpTree.Star -> processStar(node.inner)
        is RegexpTree.Symbol -> processSymbol(node)
        is RegexpTree.Empty -> processEmpty()
    }

    private fun processAlt(left: RegexpTree, right: RegexpTree): Fragment {
        val lFrag = build(left)
        val rFrag = build(right)
        val start = createState()
        val finish = createState()
        table.addEpsilon(start, lFrag.start)
        table.addEpsilon(start, rFrag.start)
        table.addEpsilon(lFrag.finish, finish)
        table.addEpsilon(rFrag.finish, finish)
        log?.step("объединение ${lFrag.describe()} + ${rFrag.describe()}: δ($start, ε) = ${states(lFrag.start, rFrag.start)}, " +
            "δ(${lFrag.finish}, ε) = {$finish}, δ(${rFrag.finish}, ε) = {$finish} → фрагмент ${(start to finish).describe()}")
        return start to finish
    }

    private fun processConcat(left: RegexpTree, right: RegexpTree): Fragment {
        val lFrag = build(left)
        val rFrag = build(right)
        table.addEpsilon(lFrag.finish, rFrag.start)
        log?.step("конкатенация ${lFrag.describe()} + ${rFrag.describe()}: δ(${lFrag.finish}, ε) = {${rFrag.start}} " +
            "→ фрагмент ${(lFrag.start to rFrag.finish).describe()}")
        return lFrag.start to rFrag.finish
    }

    private fun processStar(inner: RegexpTree): Fragment {
        val frag = build(inner)
        val start = createState()
        val finish = createState()
        table.addEpsilon(start, frag.start)
        table.addEpsilon(frag.finish, finish)
        table.addEpsilon(start, finish)
        table.addEpsilon(frag.finish, frag.start)
        log?.step("итерация ${frag.describe()}: δ($start, ε) = ${states(frag.start, finish)}, " +
            "δ(${frag.finish}, ε) = ${states(finish, frag.start)} → фрагмент ${(start to finish).describe()}")
        return start to finish
    }

    private fun processSymbol(symbol: RegexpTree.Symbol): Fragment {
        val start = createState()
        val finish = createState()
        table.addSymbol(start, symbol.value, finish)
        log?.step("символ '${symbol.value}': δ($start, ${symbol.value}) = {$finish} → фрагмент ${(start to finish).describe()}")
        return start to finish
    }

    private fun processEmpty(): Fragment {
        val start = createState()
        val finish = createState()
        table.addEpsilon(start, finish)
        log?.step("λ: δ($start, ε) = {$finish} → фрагмент ${(start to finish).describe()}")
        return start to finish
    }

    private class TransitionTable {

        private val table = mutableMapOf<State, MutableMap<Char, MutableSet<State>>>()

        fun addSymbol(from: State, symbol: Char, to: State) {
            table.getOrPut(from) { mutableMapOf() }
                .getOrPut(symbol) { mutableSetOf() } += to
        }

        fun addEpsilon(from: State, to: State) = addSymbol(from, EPSILON, to)

        val states: Set<State> get() = table.keys + table.values.flatMap { row -> row.values.flatten() }

        val alphabet: Set<Char> get() = table.values.flatMapTo(mutableSetOf()) { it.keys } - EPSILON

        fun toMap(): Map<State, Map<Char, Set<State>>> = table.mapValues { (_, row) -> row.mapValues { (_, targets) -> targets.toSet() } }
    }
}

fun RegexpTree.toEpsilonNfa(log: CalculationLog? = null): Nfa = RegexpTreeToEpsilonNfaConverter(log).convertToEpsilonNfa(this)
