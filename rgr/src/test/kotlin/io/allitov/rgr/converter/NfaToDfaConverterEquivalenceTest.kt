package io.allitov.rgr.converter

import io.allitov.rgr.automaton.Nfa
import io.allitov.rgr.regexp.parseRegexp
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class NfaToDfaConverterEquivalenceTest {

    private val corpus = listOf("", "a", "b", "c", "aa", "ab", "ba", "ac", "abc", "aaa")

    private fun assertSameLanguage(source: Nfa, dfa: io.allitov.rgr.automaton.Dfa) {
        for (word in corpus) {
            assertThat(dfa.accept(word))
                .describedAs("word '$word'")
                .isEqualTo(source.accept(word))
        }
    }

    @Test
    fun `dfa accepts expected words for group star followed by symbol`() {
        val dfa = "(a|b)*c".parseRegexp().toEpsilonNfa().convertToNfa().convertToDfa()

        assertThat(dfa.accept("c")).isTrue()
        assertThat(dfa.accept("ac")).isTrue()
        assertThat(dfa.accept("bc")).isTrue()
        assertThat(dfa.accept("abc")).isTrue()
        assertThat(dfa.accept("abac")).isTrue()
        assertThat(dfa.accept("")).isFalse()
        assertThat(dfa.accept("a")).isFalse()
        assertThat(dfa.accept("b")).isFalse()
        assertThat(dfa.accept("ca")).isFalse()
        assertThat(dfa.accept("acb")).isFalse()
    }

    @Test
    fun `language is preserved for every regexp in pipeline`() {
        val regexps = listOf("a", "", "ab", "a|b", "a*", "a**", "(a|b)*c", "a|")

        for (regexp in regexps) {
            val source = regexp.parseRegexp().toEpsilonNfa().convertToNfa()
            assertSameLanguage(source, source.convertToDfa())
        }
    }

    @Test
    fun `dfa accepts same words as source nfa for star fragment`() {
        val source = nfa(
            start = "q2",
            finish = setOf("q1", "q2", "q3"),
            transitions = mapOf(
                "q0" to mapOf('a' to setOf("q1")),
                "q1" to mapOf('a' to setOf("q1")),
                "q2" to mapOf('a' to setOf("q1")),
            )
        )

        assertSameLanguage(source, source.convertToDfa())
    }
}
