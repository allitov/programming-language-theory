package io.allitov.rgr.automaton

fun interface Automaton {

    fun accept(input: String): Boolean
}