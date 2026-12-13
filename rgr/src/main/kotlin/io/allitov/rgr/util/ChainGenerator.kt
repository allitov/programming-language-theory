package io.allitov.rgr.util

import io.allitov.rgr.regexp.RegexpTree
import io.allitov.rgr.regexp.parseRegexp

object ChainGenerator {

    const val DEFAULT_CHAIN_COUNT = 5
    const val DEFAULT_MAX_LENGTH = 10

    fun generateChains(
        source: String,
        count: Int = DEFAULT_CHAIN_COUNT,
        maxLength: Int = DEFAULT_MAX_LENGTH
    ): List<String> = generateChains(source.parseRegexp(), count, maxLength)

    fun generateChains(
        tree: RegexpTree,
        count: Int = DEFAULT_CHAIN_COUNT,
        maxLength: Int = DEFAULT_MAX_LENGTH
    ): List<String> {
        require(count > 0) { "Chain count must be positive." }
        require(maxLength >= 0) { "Max chain length must not be negative." }
        val memo = mutableMapOf<Pair<RegexpTree, Int>, Set<String>>()
        val chains = LinkedHashSet<String>()
        for (budget in 0..maxLength) {
            chains += derivableChains(tree, budget, memo)
            if (chains.size >= count) break
        }
        return chains.take(count)
    }

    private fun derivableChains(
        tree: RegexpTree,
        budget: Int,
        memo: MutableMap<Pair<RegexpTree, Int>, Set<String>>
    ): Set<String> = memo.getOrPut(tree to budget) {
        when (tree) {
            RegexpTree.Empty -> setOf("")
            is RegexpTree.Symbol -> if (budget >= 1) setOf("${tree.value}") else emptySet()
            is RegexpTree.Alt -> derivableChains(tree.left, budget, memo) + derivableChains(tree.right, budget, memo)
            is RegexpTree.Concat -> buildSet {
                for (prefix in derivableChains(tree.left, budget, memo)) {
                    for (suffix in derivableChains(tree.right, budget - prefix.length, memo)) add(prefix + suffix)
                }
            }

            is RegexpTree.Star -> {
                val result = mutableSetOf("")
                var extensions = setOf("")
                while (extensions.isNotEmpty()) {
                    extensions = buildSet {
                        for (chain in extensions) {
                            for (piece in derivableChains(tree.inner, budget - chain.length, memo)) {
                                if (piece.isNotEmpty()) add(chain + piece)
                            }
                        }
                    }
                    result += extensions
                }
                result
            }
        }
    }
}
