package io.allitov.rgr.converter

import io.allitov.rgr.automaton.Nfa
import io.allitov.rgr.regexp.parseRegexp
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class NfaToDfaConverterStructureTest {

    @Test
    fun `deterministic nfa maps each state to singleton subset`() {
        val source = nfa(
            start = "q0",
            finish = setOf("q2"),
            transitions = mapOf(
                "q0" to mapOf('a' to setOf("q1")),
                "q1" to mapOf('b' to setOf("q2")),
            )
        )
        val dfa = source.convertToDfa()

        assertThat(dfa.transitions).isEqualTo(
            mapOf(
                "{q0}" to mapOf('a' to "{q1}"),
                "{q1}" to mapOf('b' to "{q2}"),
                "{q2}" to emptyMap<Char, String>(),
            )
        )
        assertThat(dfa.states).containsExactlyInAnyOrder("{q0}", "{q1}", "{q2}")
        assertThat(dfa.start).isEqualTo("{q0}")
        assertThat(dfa.finish).containsExactly("{q2}")
        assertThat(dfa.alphabet).containsExactlyInAnyOrder('a', 'b')
    }

    @Test
    fun `nondeterministic targets merge into sorted subset label`() {
        val source = nfa(
            start = "q0",
            finish = setOf("q3"),
            transitions = mapOf(
                "q0" to mapOf('a' to setOf("q2", "q1")),
                "q1" to mapOf('c' to setOf("q3")),
                "q2" to mapOf('c' to setOf("q3")),
            )
        )
        val dfa = source.convertToDfa()

        assertThat(dfa.transitions).isEqualTo(
            mapOf(
                "{q0}" to mapOf('a' to "{q1,q2}"),
                "{q1,q2}" to mapOf('c' to "{q3}"),
                "{q3}" to emptyMap<Char, String>(),
            )
        )
        assertThat(dfa.states).containsExactlyInAnyOrder("{q0}", "{q1,q2}", "{q3}")
        assertThat(dfa.finish).containsExactly("{q3}")
    }

    @Test
    fun `existing subsets are reused instead of rediscovered`() {
        val source = nfa(
            start = "q0",
            finish = setOf("q1"),
            transitions = mapOf(
                "q0" to mapOf('a' to setOf("q1")),
                "q1" to mapOf('b' to setOf("q0")),
            )
        )
        val dfa = source.convertToDfa()

        assertThat(dfa.transitions).isEqualTo(
            mapOf(
                "{q0}" to mapOf('a' to "{q1}"),
                "{q1}" to mapOf('b' to "{q0}"),
            )
        )
        assertThat(dfa.states).hasSize(2)
        assertThat(dfa.target("{q1}", 'b')).isEqualTo("{q0}")
    }

    @Test
    fun `subset containing any finish state becomes finishing`() {
        val source = nfa(
            start = "q0",
            finish = setOf("q1"),
            transitions = mapOf(
                "q0" to mapOf('a' to setOf("q1", "q2")),
            )
        )
        val dfa = source.convertToDfa()

        assertThat(dfa.finish).containsExactly("{q1,q2}")
        assertThat(dfa.transitions).isEqualTo(
            mapOf(
                "{q0}" to mapOf('a' to "{q1,q2}"),
                "{q1,q2}" to emptyMap<Char, String>(),
            )
        )
    }

    @Test
    fun `unreachable states are not present in dfa`() {
        val source = Nfa(
            states = setOf("q0", "q1", "q9"),
            alphabet = setOf('a'),
            start = "q0",
            finish = setOf("q1"),
            transitions = mapOf("q0" to mapOf('a' to setOf("q1"))),
        )
        val dfa = source.convertToDfa()

        assertThat(dfa.states).containsExactlyInAnyOrder("{q0}", "{q1}")
        assertThat(dfa.transitions).isEqualTo(
            mapOf(
                "{q0}" to mapOf('a' to "{q1}"),
                "{q1}" to emptyMap<Char, String>(),
            )
        )
    }

    @Test
    fun `start with no transitions produces empty row and stays finishable`() {
        val source = Nfa(
            states = setOf("q0"),
            alphabet = setOf('a'),
            start = "q0",
            finish = setOf("q0"),
            transitions = emptyMap(),
        )
        val dfa = source.convertToDfa()

        assertThat(dfa.states).containsExactly("{q0}")
        assertThat(dfa.start).isEqualTo("{q0}")
        assertThat(dfa.finish).containsExactly("{q0}")
        assertThat(dfa.transitions).isEqualTo(mapOf("{q0}" to emptyMap<Char, String>()))
        assertThat(dfa.accept("")).isTrue()
        assertThat(dfa.accept("a")).isFalse()
    }

    @Test
    fun `pipeline group star followed by symbol produces four-state dfa with single finishing state`() {
        val dfa = "(a|b)*c".parseRegexp().toEpsilonNfa().convertToNfa().convertToDfa()

        assertThat(dfa.transitions).isEqualTo(
            mapOf(
                "{q6}" to mapOf('a' to "{q1}", 'b' to "{q3}", 'c' to "{q9}"),
                "{q1}" to mapOf('a' to "{q1}", 'b' to "{q3}", 'c' to "{q9}"),
                "{q3}" to mapOf('a' to "{q1}", 'b' to "{q3}", 'c' to "{q9}"),
                "{q9}" to emptyMap<Char, String>(),
            )
        )
        assertThat(dfa.states).hasSize(4)
        assertThat(dfa.start).isEqualTo("{q6}")
        assertThat(dfa.finish).containsExactly("{q9}")
    }
}
