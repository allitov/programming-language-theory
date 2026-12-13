package io.allitov.rgr.converter

import io.allitov.rgr.automaton.EPSILON
import io.allitov.rgr.regexp.parseRegexp
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class RegexpTreeToEpsilonNfaConverterStructureTest {

    // Базовые фрагменты

    @Test
    fun `symbol builds two states connected by symbol transition`() {
        val nfa = "a".parseRegexp().toEpsilonNfa()

        assertThat(nfa.start).isEqualTo("q0")
        assertThat(nfa.finish).containsExactly("q1")
        assertThat(nfa.states).containsExactlyInAnyOrder("q0", "q1")
        assertThat(nfa.alphabet).containsExactly('a')
        assertThat(nfa.transitions).isEqualTo(mapOf("q0" to mapOf('a' to setOf("q1"))))
    }

    @Test
    fun `empty regexp builds two states connected by epsilon transition`() {
        val nfa = "".parseRegexp().toEpsilonNfa()

        assertThat(nfa.start).isEqualTo("q0")
        assertThat(nfa.finish).containsExactly("q1")
        assertThat(nfa.states).containsExactlyInAnyOrder("q0", "q1")
        assertThat(nfa.alphabet).isEmpty()
        assertThat(nfa.transitions).isEqualTo(mapOf("q0" to mapOf(EPSILON to setOf("q1"))))
    }

    // Склейка фрагментов

    @Test
    fun `concatenation links fragments and adds no states`() {
        val nfa = "ab".parseRegexp().toEpsilonNfa()

        assertThat(nfa.start).isEqualTo("q0")
        assertThat(nfa.finish).containsExactly("q3")
        assertThat(nfa.states).containsExactlyInAnyOrder("q0", "q1", "q2", "q3")
        assertThat(nfa.alphabet).containsExactlyInAnyOrder('a', 'b')
        assertThat(nfa.sym("q0", 'a')).containsExactly("q1")
        assertThat(nfa.eps("q1")).containsExactly("q2")
        assertThat(nfa.sym("q2", 'b')).containsExactly("q3")
        assertThat(nfa.eps("q3")).isEmpty()
    }

    @Test
    fun `alternation branches from new start to new final`() {
        val nfa = "a|b".parseRegexp().toEpsilonNfa()

        assertThat(nfa.start).isEqualTo("q4")
        assertThat(nfa.finish).containsExactly("q5")
        assertThat(nfa.states).containsExactlyInAnyOrder("q0", "q1", "q2", "q3", "q4", "q5")
        assertThat(nfa.eps("q4")).containsExactlyInAnyOrder("q0", "q2")
        assertThat(nfa.sym("q0", 'a')).containsExactly("q1")
        assertThat(nfa.eps("q1")).containsExactly("q5")
        assertThat(nfa.sym("q2", 'b')).containsExactly("q3")
        assertThat(nfa.eps("q3")).containsExactly("q5")
    }

    @Test
    fun `star adds start and final with skip and loop edges`() {
        val nfa = "a*".parseRegexp().toEpsilonNfa()

        assertThat(nfa.start).isEqualTo("q2")
        assertThat(nfa.finish).containsExactly("q3")
        assertThat(nfa.states).containsExactlyInAnyOrder("q0", "q1", "q2", "q3")
        assertThat(nfa.eps("q2")).containsExactlyInAnyOrder("q0", "q3")
        assertThat(nfa.sym("q0", 'a')).containsExactly("q1")
        assertThat(nfa.eps("q1")).containsExactlyInAnyOrder("q3", "q0")
        assertThat(nfa.outgoing("q3")).isEmpty()
    }

    // Композиция

    @Test
    fun `left subtree receives smaller state ids than right`() {
        val nfa = "(a|b)c".parseRegexp().toEpsilonNfa()

        assertThat(nfa.start).isEqualTo("q4")
        assertThat(nfa.finish).containsExactly("q7")
        assertThat(nfa.states).hasSize(8)
        assertThat(nfa.eps("q5")).containsExactly("q6")
        assertThat(nfa.sym("q6", 'c')).containsExactly("q7")
        assertThat(nfa.sym("q0", 'a')).containsExactly("q1")
        assertThat(nfa.sym("q2", 'b')).containsExactly("q3")
    }

    @Test
    fun `star over group concatenates without extra states`() {
        val nfa = "(a|b)*c".parseRegexp().toEpsilonNfa()

        assertThat(nfa.start).isEqualTo("q6")
        assertThat(nfa.finish).containsExactly("q9")
        assertThat(nfa.states).hasSize(10)
        assertThat(nfa.eps("q6")).containsExactlyInAnyOrder("q4", "q7")
        assertThat(nfa.eps("q5")).containsExactlyInAnyOrder("q7", "q4")
        assertThat(nfa.eps("q7")).containsExactly("q8")
        assertThat(nfa.sym("q8", 'c')).containsExactly("q9")
    }

    // Инварианты построения

    @Test
    fun `finish state has no outgoing transitions`() {
        val regexps = listOf("a", "", "ab", "a|b", "a*", "(a|b)*c", "a**", "(a)")

        for (regexp in regexps) {
            val nfa = regexp.parseRegexp().toEpsilonNfa()
            assertThat(nfa.outgoing(nfa.finish.single())).isEmpty()
        }
    }

    @Test
    fun `every referenced state belongs to states set`() {
        val regexps = listOf("a", "", "ab", "a|b", "a*", "(a|b)*c", "a**", "(a)")

        for (regexp in regexps) {
            val nfa = regexp.parseRegexp().toEpsilonNfa()
            for ((source, row) in nfa.transitions) {
                assertThat(nfa.states).contains(source)
                for (targets in row.values) {
                    assertThat(nfa.states).containsAll(targets)
                }
            }
        }
    }

    @Test
    fun `alphabet does not contain epsilon`() {
        val regexps = listOf("a", "", "ab", "a|b", "a*", "(a|b)*c", "a**")

        for (regexp in regexps) {
            val nfa = regexp.parseRegexp().toEpsilonNfa()
            assertThat(nfa.alphabet).doesNotContain(EPSILON)
        }
    }

    @Test
    fun `each build starts numbering from zero`() {
        val first = "a".parseRegexp().toEpsilonNfa()
        val second = "b".parseRegexp().toEpsilonNfa()

        assertThat(first.start).isEqualTo("q0")
        assertThat(second.start).isEqualTo("q0")
    }
}
