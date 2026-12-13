package io.allitov.rgr.converter

import io.allitov.rgr.regexp.parseRegexp
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class RegexpTreeToEpsilonNfaConverterAcceptanceTest {

    @Test
    fun `symbol accepts exactly that symbol`() {
        val nfa = "a".parseRegexp().toEpsilonNfa()

        assertThat(nfa.accept("a")).isTrue()
        assertThat(nfa.accept("")).isFalse()
        assertThat(nfa.accept("b")).isFalse()
        assertThat(nfa.accept("aa")).isFalse()
    }

    @Test
    fun `empty regexp accepts only empty word`() {
        val nfa = "".parseRegexp().toEpsilonNfa()

        assertThat(nfa.accept("")).isTrue()
        assertThat(nfa.accept("a")).isFalse()
    }

    @Test
    fun `alternation accepts either branch`() {
        val nfa = "a|b".parseRegexp().toEpsilonNfa()

        assertThat(nfa.accept("a")).isTrue()
        assertThat(nfa.accept("b")).isTrue()
        assertThat(nfa.accept("")).isFalse()
        assertThat(nfa.accept("ab")).isFalse()
        assertThat(nfa.accept("c")).isFalse()
    }

    @Test
    fun `concatenation accepts only the joined word`() {
        val nfa = "ab".parseRegexp().toEpsilonNfa()

        assertThat(nfa.accept("ab")).isTrue()
        assertThat(nfa.accept("")).isFalse()
        assertThat(nfa.accept("a")).isFalse()
        assertThat(nfa.accept("b")).isFalse()
        assertThat(nfa.accept("ba")).isFalse()
    }

    @Test
    fun `star accepts empty word and repetitions`() {
        val nfa = "a*".parseRegexp().toEpsilonNfa()

        assertThat(nfa.accept("")).isTrue()
        assertThat(nfa.accept("a")).isTrue()
        assertThat(nfa.accept("aa")).isTrue()
        assertThat(nfa.accept("aaaa")).isTrue()
        assertThat(nfa.accept("b")).isFalse()
        assertThat(nfa.accept("ab")).isFalse()
    }

    @Test
    fun `empty alternation branch allows empty word`() {
        val nfa = "a|".parseRegexp().toEpsilonNfa()

        assertThat(nfa.accept("a")).isTrue()
        assertThat(nfa.accept("")).isTrue()
        assertThat(nfa.accept("b")).isFalse()
    }

    @Test
    fun `double star accepts repetitions`() {
        val nfa = "a**".parseRegexp().toEpsilonNfa()

        assertThat(nfa.accept("")).isTrue()
        assertThat(nfa.accept("a")).isTrue()
        assertThat(nfa.accept("aa")).isTrue()
        assertThat(nfa.accept("aaa")).isTrue()
    }

    @Test
    fun `parenthesized regexp keeps the language`() {
        val nfa = "(a)".parseRegexp().toEpsilonNfa()

        assertThat(nfa.accept("a")).isTrue()
        assertThat(nfa.accept("")).isFalse()
    }

    @Test
    fun `star over alternation group followed by symbol`() {
        val nfa = "(a|b)*c".parseRegexp().toEpsilonNfa()

        assertThat(nfa.accept("c")).isTrue()
        assertThat(nfa.accept("ac")).isTrue()
        assertThat(nfa.accept("bc")).isTrue()
        assertThat(nfa.accept("abac")).isTrue()
        assertThat(nfa.accept("abc")).isTrue()
        assertThat(nfa.accept("")).isFalse()
        assertThat(nfa.accept("a")).isFalse()
        assertThat(nfa.accept("b")).isFalse()
        assertThat(nfa.accept("ca")).isFalse()
        assertThat(nfa.accept("acb")).isFalse()
    }
}
