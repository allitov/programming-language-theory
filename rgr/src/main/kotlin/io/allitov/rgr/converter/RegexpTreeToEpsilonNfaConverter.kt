package io.allitov.rgr.converter

import io.allitov.rgr.automaton.EPSILON
import io.allitov.rgr.automaton.Nfa
import io.allitov.rgr.regexp.RegexpTree

typealias State = String

typealias Fragment = Pair<State, State>
val Fragment.start: State get() = first
val Fragment.finish: State get() = second

class RegexpTreeToEpsilonNfaConverter {

    private val table = TransitionTable()
    private var currentStateId = 0

    private fun createState(): State = "q${currentStateId++}"

    fun convertToEpsilonNfa(tree: RegexpTree): Nfa {
        val fragment = build(tree)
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
        return start to finish
    }

    private fun processConcat(left: RegexpTree, right: RegexpTree): Fragment {
        val lFrag = build(left)
        val rFrag = build(right)
        table.addEpsilon(lFrag.finish, rFrag.start)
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
        return start to finish
    }

    private fun processSymbol(symbol: RegexpTree.Symbol): Fragment {
        val start = createState()
        val finish = createState()
        table.addSymbol(start, symbol.value, finish)
        return start to finish
    }

    private fun processEmpty(): Fragment {
        val start = createState()
        val finish = createState()
        table.addEpsilon(start, finish)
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

fun RegexpTree.toEpsilonNfa(): Nfa = RegexpTreeToEpsilonNfaConverter().convertToEpsilonNfa(this)
