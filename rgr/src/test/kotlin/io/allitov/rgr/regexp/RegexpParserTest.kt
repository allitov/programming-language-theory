package io.allitov.rgr.regexp

import io.allitov.rgr.regexp.RegexpParser.RegexpParseException
import io.allitov.rgr.regexp.RegexpTree.Alt
import io.allitov.rgr.regexp.RegexpTree.Concat
import io.allitov.rgr.regexp.RegexpTree.Empty
import io.allitov.rgr.regexp.RegexpTree.Star
import io.allitov.rgr.regexp.RegexpTree.Symbol
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test

class RegexpParserTest {

    // Atom

    @Test
    fun `single symbol parses to symbol tree`() {
        assertThat("a".parseRegexp()).isEqualTo(Symbol('a'))
    }

    @Test
    fun `parenthesized regexp parses without extra node`() {
        assertThat("(a)".parseRegexp()).isEqualTo(Symbol('a'))
    }

    @Test
    fun `empty parens parse to empty tree`() {
        assertThat("()".parseRegexp()).isEqualTo(Empty)
    }

    @Test
    fun `empty input parses to empty tree`() {
        assertThat("".parseRegexp()).isEqualTo(Empty)
    }

    // Concatenation

    @Test
    fun `concatenation is left associative`() {
        assertThat("abc".parseRegexp())
            .isEqualTo(Concat(Concat(Symbol('a'), Symbol('b')), Symbol('c')))
    }

    @Test
    fun `star binds to single atom in concatenation`() {
        assertThat("ab*".parseRegexp()).isEqualTo(Concat(Symbol('a'), Star(Symbol('b'))))
    }

    @Test
    fun `star on parenthesized group covers whole group`() {
        assertThat("(ab)*".parseRegexp()).isEqualTo(Star(Concat(Symbol('a'), Symbol('b'))))
    }

    @Test
    fun `grouped alternation concatenates with symbols`() {
        assertThat("a(b|c)d*".parseRegexp())
            .isEqualTo(Concat(Concat(Symbol('a'), Alt(Symbol('b'), Symbol('c'))), Star(Symbol('d'))))
    }

    // Alternation

    @Test
    fun `alternation parses to alt tree`() {
        assertThat("a|b".parseRegexp()).isEqualTo(Alt(Symbol('a'), Symbol('b')))
    }

    @Test
    fun `alternation is left associative`() {
        assertThat("a|b|c".parseRegexp()).isEqualTo(Alt(Alt(Symbol('a'), Symbol('b')), Symbol('c')))
    }

    @Test
    fun `concatenation binds stronger than alternation`() {
        assertThat("ab|c".parseRegexp())
            .isEqualTo(Alt(Concat(Symbol('a'), Symbol('b')), Symbol('c')))
        assertThat("a|bc".parseRegexp())
            .isEqualTo(Alt(Symbol('a'), Concat(Symbol('b'), Symbol('c'))))
    }

    @Test
    fun `alternation with empty left branch parses to empty`() {
        assertThat("|a".parseRegexp()).isEqualTo(Alt(Empty, Symbol('a')))
    }

    @Test
    fun `alternation with empty right branch parses to empty`() {
        assertThat("a|".parseRegexp()).isEqualTo(Alt(Symbol('a'), Empty))
    }

    // Repeated

    @Test
    fun `star parses to star tree`() {
        assertThat("a*".parseRegexp()).isEqualTo(Star(Symbol('a')))
    }

    @Test
    fun `multiple stars nest`() {
        assertThat("a**".parseRegexp()).isEqualTo(Star(Star(Symbol('a'))))
    }

    @Test
    fun `starred atoms concatenate`() {
        assertThat("a*b*".parseRegexp()).isEqualTo(Concat(Star(Symbol('a')), Star(Symbol('b'))))
    }

    @Test
    fun `star over alternation group followed by symbol`() {
        assertThat("(a|b)*c".parseRegexp())
            .isEqualTo(Concat(Star(Alt(Symbol('a'), Symbol('b'))), Symbol('c')))
    }

    // Errors

    @Test
    fun `leading star is rejected with position`() {
        assertThatThrownBy { "*a".parseRegexp() }
            .isInstanceOf(RegexpParseException::class.java)
            .hasMessage("Expected end of regexp. (position: 1, token: '*')")
    }

    @Test
    fun `unmatched closing paren is rejected with position`() {
        assertThatThrownBy { "a)".parseRegexp() }
            .isInstanceOf(RegexpParseException::class.java)
            .hasMessage("Expected end of regexp. (position: 2, token: ')')")
    }

    @Test
    fun `missing closing paren is rejected with position`() {
        assertThatThrownBy { "(a".parseRegexp() }
            .isInstanceOf(RegexpParseException::class.java)
            .hasMessage("Expected ')'. (position: 3, token: '$')")
    }

    @Test
    fun `star after empty alternation branch is rejected with position`() {
        assertThatThrownBy { "a|*".parseRegexp() }
            .isInstanceOf(RegexpParseException::class.java)
            .hasMessage("Expected end of regexp. (position: 3, token: '*')")
    }
}
