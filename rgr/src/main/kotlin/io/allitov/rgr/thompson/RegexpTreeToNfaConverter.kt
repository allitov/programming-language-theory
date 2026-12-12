package io.allitov.rgr.thompson

import io.allitov.rgr.automaton.EPSILON
import io.allitov.rgr.automaton.Nfa
import io.allitov.rgr.regexp.RegexpTree

typealias State = String

class RegexpTreeToNfaConverter {
    private val transitions = mutableMapOf<State, MutableMap<Char, MutableSet<State>>>()
    private var currentStateId = 0;

    private fun createState(): State = "q${currentStateId++}"

    private fun addSymbol(from: State, symbol: Char, to: State) {
        transitions.getOrPut(from) { mutableMapOf() }
            .getOrPut(symbol) { mutableSetOf() } += to
    }

    private fun addEpsilon(from: State, to: State) = addSymbol(from, EPSILON, to)

    fun convertToNfa(tree: RegexpTree): Nfa {
        val start = build(tree)
        val states = mutableSetOf(start.first)
        for ((source, row) in transitions) {
            states += source
            row.values.forEach { targets -> states += targets }
        }
        val alphabet = transitions.values.flatMapTo(mutableSetOf()) { it.keys } - EPSILON
        return Nfa(
            states = states,
            alphabet = alphabet,
            start = start.first,
            finish = setOf(start.second),
            transitions = transitions
        )
    }

    private fun build(node: RegexpTree): Pair<State, State> = when (node) {
        is RegexpTree.Alt -> processAlt(node.left, node.right)
        is RegexpTree.Concat -> processConcat(node.left, node.right)
        is RegexpTree.Star -> processStar(node.inner)
        is RegexpTree.Symbol -> processSymbol(node)
        is RegexpTree.Empty -> processEmpty()
    }

    private fun processAlt(left: RegexpTree, right: RegexpTree): Pair<State, State> {
        val a = build(left)
        val b = build(right)
        val start = createState();
        val final = createState()
        addEpsilon(start, a.first); addEpsilon(start, b.first)
        addEpsilon(a.second, final); addEpsilon(b.second, final)
        return start to final
    }

    private fun processConcat(left: RegexpTree, right: RegexpTree): Pair<State, State> {
        val a = build(left)
        val b = build(right)
        addEpsilon(a.second, b.first)
        return a.first to b.second
    }

    private fun processStar(inner: RegexpTree): Pair<State, State> {
        val a = build(inner)
        val start = createState()
        val final = createState()
        addEpsilon(start, a.first); addEpsilon(a.second, final)
        addEpsilon(start, final)
        addEpsilon(a.second, a.first)
        return start to final
    }

    private fun processSymbol(symbol: RegexpTree.Symbol): Pair<State, State> {
        val start = createState()
        val final = createState()
        addSymbol(start, symbol.value, final)
        return start to final
    }

    private fun processEmpty(): Pair<State, State> {
        val start = createState()
        val final = createState()
        addEpsilon(start, final)
        return start to final
    }
}

fun RegexpTree.toEpsilonNfa(): Nfa = RegexpTreeToNfaConverter().convertToNfa(this)
