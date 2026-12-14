package io.allitov.rgr.converter

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class NfaMinimizationTest {

    @Test
    fun `unreachable states are removed from nfa`() {
        val source = nfa(
            start = "q0",
            finish = setOf("q1", "qX"),
            transitions = mapOf(
                "q0" to mapOf('a' to setOf("q1")),
                "qX" to mapOf('a' to setOf("q1")),
            )
        )
        val minimized = source.removeUnreachableStates()

        assertThat(minimized.states).containsExactlyInAnyOrder("q0", "q1")
        assertThat(minimized.start).isEqualTo("q0")
        assertThat(minimized.finish).containsExactly("q1")
        assertThat(minimized.alphabet).containsExactly('a')
        assertThat(minimized.transitions).isEqualTo(mapOf("q0" to mapOf('a' to setOf("q1"))))
    }

    @Test
    fun `fully reachable nfa is unchanged`() {
        val source = nfa(
            start = "q0",
            finish = setOf("q2"),
            transitions = mapOf(
                "q0" to mapOf('a' to setOf("q1")),
                "q1" to mapOf('b' to setOf("q2")),
            )
        )
        val minimized = source.removeUnreachableStates()

        assertThat(minimized.states).containsExactlyInAnyOrder("q0", "q1", "q2")
        assertThat(minimized.transitions).isEqualTo(source.transitions)
        assertThat(minimized.finish).containsExactly("q2")
    }

    @Test
    fun `removal preserves accepted language`() {
        val source = nfa(
            start = "q0",
            finish = setOf("q3"),
            transitions = mapOf(
                "q0" to mapOf('a' to setOf("q1")),
                "q1" to mapOf('b' to setOf("q2")),
                "q2" to mapOf('c' to setOf("q3")),
                "qX" to mapOf('a' to setOf("q3")),
            )
        )
        val minimized = source.removeUnreachableStates()

        for (chain in listOf("", "a", "ab", "abc", "ac", "abcabc")) {
            assertThat(minimized.accept(chain)).isEqualTo(source.accept(chain))
        }
    }
}
