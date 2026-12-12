package io.allitov.rgr.regexp

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class TokenizerTest {

    @Test
    fun `alternation and symbols are tokenized with positions`() {
        assertThat("a|bc".tokenize()).containsExactly(
            Token(TokenType.SYMBOL, 'a', 0),
            Token(TokenType.PIPE, '|', 1),
            Token(TokenType.SYMBOL, 'b', 2),
            Token(TokenType.SYMBOL, 'c', 3),
            Token(TokenType.END, '$', 4),
        )
    }

    @Test
    fun `empty input produces only end token at position zero`() {
        assertThat("".tokenize()).containsExactly(Token(TokenType.END, '$', 0))
    }

    @Test
    fun `star and parens are tokenized`() {
        assertThat("*()".tokenize()).containsExactly(
            Token(TokenType.STAR, '*', 0),
            Token(TokenType.LPAREN, '(', 1),
            Token(TokenType.RPAREN, ')', 2),
            Token(TokenType.END, '$', 3),
        )
    }

    @Test
    fun `slash plus and digits are ordinary symbols`() {
        assertThat("/+1".tokenize()).containsExactly(
            Token(TokenType.SYMBOL, '/', 0),
            Token(TokenType.SYMBOL, '+', 1),
            Token(TokenType.SYMBOL, '1', 2),
            Token(TokenType.END, '$', 3),
        )
    }

    @Test
    fun `end token position equals input length`() {
        assertThat("abc".tokenize()).endsWith(Token(TokenType.END, '$', 3))
    }
}
