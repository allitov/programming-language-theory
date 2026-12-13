package io.allitov.rgr.converter

import io.allitov.rgr.automaton.Dfa
import io.allitov.rgr.automaton.EPSILON
import io.allitov.rgr.automaton.Nfa

/**
 * Тестовые помощники для структурных проверок е-NКА, построенного конвертером.
 */

/** Цели е-переходов состояния (ключ EPSILON в таблице переходов). */
fun Nfa.eps(state: State): Set<State> = transitions[state]?.get(EPSILON).orEmpty()

/** Цели символьных переходов состояния по заданному символу. */
fun Nfa.sym(state: State, symbol: Char): Set<State> = transitions[state]?.get(symbol).orEmpty()

/** Все исходящие рёбра состояния в виде пар (символ, цель), включая е-переходы. */
fun Nfa.outgoing(state: State): Set<Pair<Char, State>> =
    transitions[state]?.flatMapTo(mutableSetOf()) { (symbol, targets) ->
        targets.map { symbol to it }
    }.orEmpty()

/** Фикстура е-NКА: состояния и алфавит выводятся из переходов, старта и финалов. */
fun epsilonNfa(
    start: State,
    finish: Set<State>,
    transitions: Map<State, Map<Char, Set<State>>>
): Nfa {
    val states = mutableSetOf(start) + finish +
        transitions.keys + transitions.values.flatMap { it.values.flatten() }
    val alphabet = transitions.values.flatMapTo(mutableSetOf()) { it.keys } - EPSILON
    return Nfa(states, alphabet, start, finish, transitions)
}

/** Фикстура НКА без е-переходов: состояния и алфавит выводятся из переходов, старта и финалов. */
fun nfa(
    start: State,
    finish: Set<State>,
    transitions: Map<State, Map<Char, Set<State>>>
): Nfa = epsilonNfa(start, finish, transitions)

/** Цель детерминированного перехода DFA из состояния по символу (null, если перехода нет). */
fun Dfa.target(state: State, symbol: Char): State? = transitions[state]?.get(symbol)
