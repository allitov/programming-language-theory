package io.allitov.rgr.regexp

enum class TokenType { SYMBOL, STAR, PIPE, LPAREN, RPAREN, END }

data class Token(val type: TokenType, val value: Char, val position: Int)

fun String.tokenize(): List<Token> {
    val tokens = mutableListOf<Token>()
    for ((position, char) in this.withIndex()) {
        tokens += when (char) {
            '*' -> Token(TokenType.STAR, '*', position)
            '/' -> Token(TokenType.PIPE, '|', position)
            '(' -> Token(TokenType.LPAREN, '(', position)
            ')' -> Token(TokenType.RPAREN, ')', position)
            else -> Token(TokenType.SYMBOL, char, position)
        }
    }
    tokens += Token(TokenType.END, '$', this.length)
    return tokens
}