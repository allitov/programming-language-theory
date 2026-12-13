package io.allitov.rgr.util

import io.allitov.rgr.converter.convertToDfa
import io.allitov.rgr.converter.convertToNfa
import io.allitov.rgr.converter.toEpsilonNfa
import io.allitov.rgr.regexp.parseRegexp
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class GraphvizUtilsTest {

    @Test
    fun `renders epsilon nfa nfa and dfa images`() {
        val epsilonNfa = "(a|b)*abb".parseRegexp().toEpsilonNfa()
        val nfa = epsilonNfa.convertToNfa()
        val dfa = nfa.convertToDfa()

        assertThat(GraphvizUtils.renderEpsilonNfa(epsilonNfa)).exists()
        assertThat(GraphvizUtils.renderNfa(nfa)).exists()
        assertThat(GraphvizUtils.renderDfa(dfa)).exists()
    }
}
