package io.allitov.rgr

import io.allitov.rgr.regexp.parseRegexp

fun main() {
    println("a|bc".parseRegexp())
}