package io.allitov.rgr.regexp

sealed class RegexpTree {

    object Empty : RegexpTree()

    data class Symbol(val value: Char) : RegexpTree()

    data class Concat(val left: RegexpTree, val right: RegexpTree) : RegexpTree()

    data class Alt(val left: RegexpTree, val right: RegexpTree) : RegexpTree()

    data class Star(val inner: RegexpTree) : RegexpTree()
}