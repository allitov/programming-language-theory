package io.allitov.rgr.util

import io.allitov.rgr.converter.convertToDfa
import io.allitov.rgr.converter.convertToNfa
import io.allitov.rgr.converter.toEpsilonNfa
import io.allitov.rgr.regexp.parseRegexp
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatIllegalArgumentException
import org.junit.jupiter.api.Test

class ChainGeneratorTest {

    // Star

    @Test
    fun `star generates empty chain and repetitions of increasing length`() {
        assertThat(ChainGenerator.generateChains("a*")).containsExactly("", "a", "aa", "aaa", "aaaa")
    }

    @Test
    fun `generated chains never exceed the max length`() {
        assertThat(ChainGenerator.generateChains("a*", maxLength = 2)).containsExactly("", "a", "aa")
    }

    @Test
    fun `star of empty expression yields only the empty chain`() {
        assertThat(ChainGenerator.generateChains("()*")).containsExactly("")
    }

    // Alternation and concatenation

    @Test
    fun `alternation chains are ordered from shortest to longest`() {
        assertThat(ChainGenerator.generateChains("bbbb|a")).containsExactly("a", "bbbb")
    }

    @Test
    fun `concatenation builds products of alternatives`() {
        assertThat(ChainGenerator.generateChains("(a|b)(a|b)")).containsExactly("aa", "ab", "ba", "bb")
    }

    // Finite languages and limits

    @Test
    fun `all chains are returned when language is smaller than the count`() {
        assertThat(ChainGenerator.generateChains("a|bc")).containsExactly("a", "bc")
    }

    @Test
    fun `nested stars do not duplicate chains`() {
        assertThat(ChainGenerator.generateChains("((a|b)*)*", maxLength = 1)).containsExactly("", "a", "b")
    }

    @Test
    fun `no chains are generated when max length is below minimal word length`() {
        assertThat(ChainGenerator.generateChains("abc", maxLength = 2)).isEmpty()
    }

    @Test
    fun `zero count and negative max length are rejected`() {
        assertThatIllegalArgumentException().isThrownBy { ChainGenerator.generateChains("a", count = 0) }
        assertThatIllegalArgumentException().isThrownBy { ChainGenerator.generateChains("a", maxLength = -1) }
    }

    // Chains of the regexp belong to the language of every automaton built from it

    @Test
    fun `generated chains are accepted by every automaton built from the same regexp`() {
        val chains = ChainGenerator.generateChains("(0|1)*11")
        val epsilonNfa = "(0|1)*11".parseRegexp().toEpsilonNfa()
        val nfa = epsilonNfa.convertToNfa()
        val dfa = nfa.convertToDfa()

        assertThat(chains).hasSize(5).contains("11")
        for (chain in chains) {
            assertThat(epsilonNfa.accept(chain)).`as`(chain).isTrue()
            assertThat(nfa.accept(chain)).`as`(chain).isTrue()
            assertThat(dfa.accept(chain)).`as`(chain).isTrue()
        }
    }
}
