package io.allitov.rgr.thompson

import io.allitov.rgr.regexp.RegexpTree

class ThompsonBuilder {

    private var currentStateId = 0;

    private fun createState() = State(currentStateId++)

    fun build(tree: RegexpTree): ThompsonNfa = when (tree) {
        is RegexpTree.Alt -> processAlt(build(tree.left), build(tree.right))
        is RegexpTree.Concat -> processConcat(build(tree.left), build(tree.right))
        is RegexpTree.Star -> processStar(build(tree.inner))
        is RegexpTree.Symbol -> processSymbol(tree.value)
        is RegexpTree.Empty -> processEmpty()
    }

    private fun processAlt(left: ThompsonNfa, right: ThompsonNfa): ThompsonNfa {
        val start = createState()
        val final = createState()
        start.addEpsilon(left.start)
        start.addEpsilon(right.start)
        left.final.addEpsilon(final)
        right.final.addEpsilon(final)
        return ThompsonNfa(start, final)
    }

    private fun processConcat(left: ThompsonNfa, right: ThompsonNfa): ThompsonNfa {
        left.final.addEpsilon(right.start)
        return ThompsonNfa(left.start, right.final)
    }

    private fun processStar(inner: ThompsonNfa): ThompsonNfa {
        val start = createState()
        val final = createState()
        start.addEpsilon(inner.start)
        inner.final.addEpsilon(final)
        start.addEpsilon(final)
        inner.final.addEpsilon(inner.start)
        return ThompsonNfa(start, final)
    }

    private fun processSymbol(symbol: Char): ThompsonNfa {
        val start = createState()
        val final = createState()
        start.addSymbol(symbol, final)
        return ThompsonNfa(start, final)
    }

    private fun processEmpty(): ThompsonNfa {
        val start = createState()
        val final = createState()
        start.addEpsilon(final)
        return ThompsonNfa(start, final)
    }
}

fun RegexpTree.toEpsilonNfa(): ThompsonNfa = ThompsonBuilder().build(this)
