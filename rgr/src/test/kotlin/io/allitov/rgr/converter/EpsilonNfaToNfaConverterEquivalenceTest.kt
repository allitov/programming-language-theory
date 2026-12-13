package io.allitov.rgr.converter

import io.allitov.rgr.automaton.EPSILON
import io.allitov.rgr.automaton.Nfa
import io.allitov.rgr.regexp.parseRegexp
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class EpsilonNfaToNfaConverterEquivalenceTest {

    private val corpus = listOf("", "a", "b", "c", "aa", "ab", "ba", "ac", "abc", "aaa")

    private fun assertSameLanguage(epsilonNfa: Nfa, nfa: Nfa) {
        for (word in corpus) {
            assertThat(nfa.accept(word))
                .describedAs("word '$word'")
                .isEqualTo(epsilonNfa.accept(word))
        }
    }

    @Test
    fun `converted nfa accepts expected words for group star followed by symbol`() {
        val nfa = "(a|b)*c".parseRegexp().toEpsilonNfa().convertToNfa()

        assertThat(nfa.accept("c")).isTrue()
        assertThat(nfa.accept("ac")).isTrue()
        assertThat(nfa.accept("abc")).isTrue()
        assertThat(nfa.accept("abac")).isTrue()
        assertThat(nfa.accept("")).isFalse()
        assertThat(nfa.accept("ca")).isFalse()
        assertThat(nfa.accept("acb")).isFalse()
    }

    @Test
    fun `language is preserved for every regexp in corpus`() {
        val regexps = listOf("a", "", "ab", "a|b", "a*", "a**", "(a|b)*c", "a|")

        for (regexp in regexps) {
            val source = regexp.parseRegexp().toEpsilonNfa()
            assertSameLanguage(source, source.convertToNfa())
        }
    }

    @Test
    fun `converted star fragment accepts same words as source`() {
        val source = epsilonNfa(
            start = "q2",
            finish = setOf("q3"),
            transitions = mapOf(
                "q2" to mapOf(EPSILON to setOf("q0", "q3")),
                "q1" to mapOf(EPSILON to setOf("q3", "q0")),
                "q0" to mapOf('a' to setOf("q1")),
            )
        )

        assertSameLanguage(source, source.convertToNfa())
    }
}
