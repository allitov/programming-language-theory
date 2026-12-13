package io.allitov.rgr.converter

import io.allitov.rgr.automaton.EPSILON
import io.allitov.rgr.automaton.Nfa
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class EpsilonNfaToNfaConverterStructureTest {

    @Test
    fun `epsilon transitions are removed from result`() {
        val source = epsilonNfa(
            start = "q2",
            finish = setOf("q3"),
            transitions = mapOf(
                "q2" to mapOf(EPSILON to setOf("q0", "q3")),
                "q1" to mapOf(EPSILON to setOf("q3", "q0")),
                "q0" to mapOf('a' to setOf("q1")),
            )
        )
        val nfa = source.convertToNfa()

        for (row in nfa.transitions.values) {
            assertThat(row.keys).doesNotContain(EPSILON)
        }
        for (state in nfa.states) {
            assertThat(nfa.epsilonClosure(setOf(state))).containsExactly(state)
        }
    }

    @Test
    fun `star fragment converts to direct symbol edges and extended finish`() {
        val source = epsilonNfa(
            start = "q2",
            finish = setOf("q3"),
            transitions = mapOf(
                "q2" to mapOf(EPSILON to setOf("q0", "q3")),
                "q1" to mapOf(EPSILON to setOf("q3", "q0")),
                "q0" to mapOf('a' to setOf("q1")),
            )
        )
        val nfa = source.convertToNfa()

        assertThat(nfa.transitions).isEqualTo(
            mapOf(
                "q0" to mapOf('a' to setOf("q1")),
                "q1" to mapOf('a' to setOf("q1")),
                "q2" to mapOf('a' to setOf("q1")),
            )
        )
        assertThat(nfa.finish).containsExactlyInAnyOrder("q1", "q2", "q3")
        assertThat(nfa.start).isEqualTo("q2")
    }

    @Test
    fun `symbol edges are inherited through epsilon transition`() {
        val source = epsilonNfa(
            start = "q0",
            finish = setOf("q2"),
            transitions = mapOf(
                "q0" to mapOf(EPSILON to setOf("q1")),
                "q1" to mapOf('a' to setOf("q2")),
            )
        )
        val nfa = source.convertToNfa()

        assertThat(nfa.sym("q0", 'a')).containsExactly("q2")
        assertThat(nfa.eps("q0")).isEmpty()
        assertThat(nfa.finish).containsExactly("q2")
    }

    @Test
    fun `symbol edges are inherited through epsilon chains`() {
        val source = epsilonNfa(
            start = "q0",
            finish = setOf("q3"),
            transitions = mapOf(
                "q0" to mapOf(EPSILON to setOf("q1")),
                "q1" to mapOf(EPSILON to setOf("q2")),
                "q2" to mapOf('a' to setOf("q3")),
            )
        )
        val nfa = source.convertToNfa()

        assertThat(nfa.sym("q0", 'a')).containsExactly("q3")
        assertThat(nfa.sym("q1", 'a')).containsExactly("q3")
        assertThat(nfa.finish).containsExactly("q3")
    }

    @Test
    fun `targets from several closure states are merged`() {
        val source = epsilonNfa(
            start = "q0",
            finish = setOf("q3", "q4"),
            transitions = mapOf(
                "q0" to mapOf(EPSILON to setOf("q1", "q2")),
                "q1" to mapOf('a' to setOf("q3")),
                "q2" to mapOf('a' to setOf("q4")),
            )
        )
        val nfa = source.convertToNfa()

        assertThat(nfa.sym("q0", 'a')).containsExactlyInAnyOrder("q3", "q4")
        assertThat(nfa.finish).containsExactlyInAnyOrder("q3", "q4")
    }

    @Test
    fun `states alphabet and start are preserved`() {
        val source = Nfa(
            states = setOf("q0", "q1", "q2", "q9"),
            alphabet = setOf('a'),
            start = "q0",
            finish = setOf("q2"),
            transitions = mapOf("q0" to mapOf(EPSILON to setOf("q1"), 'a' to setOf("q1"))),
        )
        val nfa = source.convertToNfa()

        assertThat(nfa.states).containsExactlyInAnyOrder("q0", "q1", "q2", "q9")
        assertThat(nfa.alphabet).containsExactly('a')
        assertThat(nfa.start).isEqualTo("q0")
    }

    @Test
    fun `epsilon-only nfa converts to empty transitions with start finishing`() {
        val source = epsilonNfa(
            start = "q0",
            finish = setOf("q1"),
            transitions = mapOf("q0" to mapOf(EPSILON to setOf("q1")))
        )
        val nfa = source.convertToNfa()

        assertThat(nfa.transitions).isEmpty()
        assertThat(nfa.alphabet).isEmpty()
        assertThat(nfa.finish).containsExactlyInAnyOrder("q0", "q1")
        assertThat(nfa.accept("")).isTrue()
        assertThat(nfa.accept("a")).isFalse()
    }

    @Test
    fun `nfa without epsilon transitions is preserved as is`() {
        val transitions = mapOf(
            "q0" to mapOf('a' to setOf("q1")),
            "q1" to mapOf('b' to setOf("q2")),
        )
        val source = epsilonNfa(
            start = "q0",
            finish = setOf("q2"),
            transitions = transitions
        )
        val nfa = source.convertToNfa()

        assertThat(nfa.transitions).isEqualTo(transitions)
        assertThat(nfa.finish).containsExactly("q2")
    }

    @Test
    fun `self epsilon loop is dropped without breaking transitions`() {
        val source = epsilonNfa(
            start = "q0",
            finish = setOf("q1"),
            transitions = mapOf(
                "q0" to mapOf(EPSILON to setOf("q0"), 'a' to setOf("q1")),
            )
        )
        val nfa = source.convertToNfa()

        assertThat(nfa.transitions).isEqualTo(mapOf("q0" to mapOf('a' to setOf("q1"))))
        assertThat(nfa.finish).containsExactly("q1")
    }
}
