package io.allitov.rgr.regexp

class RegexpParser(private val tokens: List<Token>) {

    private var currentPosition = 0

    companion object {
        private val FIRST_ATOM = setOf(TokenType.SYMBOL, TokenType.LPAREN)
    }

    private fun peek(): Token = tokens[currentPosition]

    private fun fetch(): Token = tokens[currentPosition++]

    private fun error(message: String): Nothing {
        val token = peek()
        throw RegexpParseException("$message (position: ${currentPosition + 1}, token: '${token.value}')")
    }

    class RegexpParseException(message: String) : Exception(message)

    fun parseRegexp(): RegexpTree {
        val result = parseAlteration()
        if (peek().type != TokenType.END) error("Expected end of regexp.")
        return result
    }

    private fun parseAlteration(): RegexpTree = parseAlterationTail(parseConcatenation())

    private fun parseAlterationTail(left: RegexpTree): RegexpTree =
        when (peek().type) {
            TokenType.PIPE -> {
                fetch()
                parseAlterationTail(RegexpTree.Alt(left, parseConcatenation()))
            }
            else -> left
        }

    private fun parseConcatenation(): RegexpTree =
        when (peek().type) {
            in FIRST_ATOM -> parseConcatenationTail(parseRepeated())
            else -> RegexpTree.Empty
        }

    private fun parseConcatenationTail(left: RegexpTree): RegexpTree =
        when (peek().type) {
            in FIRST_ATOM -> parseConcatenationTail(RegexpTree.Concat(left, parseRepeated()))
            else -> left
        }

    private fun parseRepeated(): RegexpTree = parseRepeatedTail(parseAtom())

    private fun parseRepeatedTail(inner: RegexpTree): RegexpTree =
        when (peek().type) {
            TokenType.STAR -> {
                fetch()
                parseRepeatedTail(RegexpTree.Star(inner))
            }
            else -> inner
        }

    private fun parseAtom(): RegexpTree =
        when(peek().type) {
            TokenType.LPAREN -> {
                fetch()
                val inner = parseAlteration()
                if (peek().type != TokenType.RPAREN) error("Expected ')'.")
                fetch()
                inner
            }
            TokenType.SYMBOL -> RegexpTree.Symbol(fetch().value)
            else -> error("Expected symbol or '('.")
        }
}

fun String.parseRegexp(): RegexpTree = RegexpParser(this.tokenize()).parseRegexp()