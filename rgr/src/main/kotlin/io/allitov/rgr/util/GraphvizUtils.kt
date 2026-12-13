package io.allitov.rgr.util

import guru.nidi.graphviz.attribute.Label
import guru.nidi.graphviz.attribute.Rank
import guru.nidi.graphviz.attribute.Shape
import guru.nidi.graphviz.engine.Format
import guru.nidi.graphviz.graph
import guru.nidi.graphviz.model.MutableGraph
import guru.nidi.graphviz.toGraphviz
import io.allitov.rgr.automaton.Dfa
import io.allitov.rgr.automaton.EPSILON
import io.allitov.rgr.automaton.FiniteAutomaton
import io.allitov.rgr.automaton.Nfa
import io.allitov.rgr.automaton.State
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.isDirectory

object GraphvizUtils {

    private const val START_MARKER = "__start"

    fun renderEpsilonNfa(nfa: Nfa, name: String = "epsilon-nfa", format: Format = Format.PNG): Path =
        render(nfa, nfa.transitions, name, format)

    fun renderNfa(nfa: Nfa, name: String = "nfa", format: Format = Format.PNG): Path =
        render(nfa, nfa.transitions.mapValues { (_, row) -> row.filterKeys { it != EPSILON } }, name, format)

    fun renderDfa(dfa: Dfa, name: String = "dfa", format: Format = Format.PNG): Path =
        render(dfa, dfa.transitions.mapValues { (_, row) -> row.mapValues { (_, target) -> setOf(target) } }, name, format)

    private fun render(
        automaton: FiniteAutomaton,
        transitions: Map<State, Map<Char, Set<State>>>,
        name: String,
        format: Format
    ): Path {
        val file = outputDir.resolve("$name.${format.fileExtension}").toFile()
        buildGraph(automaton, transitions, name).toGraphviz().render(format).toFile(file)
        return file.toPath()
    }

    private fun buildGraph(
        automaton: FiniteAutomaton,
        transitions: Map<State, Map<Char, Set<State>>>,
        name: String
    ): MutableGraph = graph(name = name, directed = true) {
        graph[Rank.dir(Rank.RankDir.LEFT_TO_RIGHT)]
        START_MARKER[Shape.POINT, Label.of("")]
        for (state in automaton.states.sorted()) {
            state[if (state in automaton.finish) Shape.DOUBLE_CIRCLE else Shape.CIRCLE, Label.of(state)]
        }
        START_MARKER - automaton.start
        for ((edge, labels) in edgeLabels(transitions)) {
            (edge.first - edge.second)[Label.of(labels)]
        }
    }

    private fun edgeLabels(transitions: Map<State, Map<Char, Set<State>>>): Map<Pair<State, State>, String> {
        val labels = mutableMapOf<Pair<State, State>, MutableSet<String>>()
        for ((from, row) in transitions) {
            for ((symbol, targets) in row) {
                for (target in targets) {
                    labels.getOrPut(from to target) { mutableSetOf() } += "$symbol"
                }
            }
        }
        return labels.mapValues { (_, symbols) ->
            symbols.sortedWith(compareBy { it == "$EPSILON" }).joinToString(", ")
        }
    }

    private val outputDir: Path by lazy {
        val cwd = Path.of(System.getProperty("user.dir")).toAbsolutePath()
        val projectDir = generateSequence(cwd) { it.parent }
            .firstOrNull { it.resolve("rgr").isDirectory() }
            ?: cwd
        projectDir.resolve("rgr").resolve("src/main/resources").createDirectories()
    }
}
