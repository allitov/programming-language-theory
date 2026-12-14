package io.allitov.rgr.util

import io.allitov.rgr.converter.convertToDfa
import io.allitov.rgr.converter.convertToNfa
import io.allitov.rgr.converter.removeUnreachableStates
import io.allitov.rgr.converter.toEpsilonNfa
import io.allitov.rgr.regexp.parseRegexp
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class CalculationLogTest {

    @Test
    fun `converters record each transformation step`() {
        val log = CalculationLog()
        val epsilonNfa = "(a|b)*bc".parseRegexp().toEpsilonNfa(log)
        val nfa = epsilonNfa.convertToNfa(log).removeUnreachableStates(log)
        nfa.convertToDfa(log)

        assertThat(log.text).contains("1. Построение ε-НКА из регулярного выражения (алгоритм Томпсона)")
        assertThat(log.text).contains("объединение")
        assertThat(log.text).contains("итерация")
            .contains("конкатенация")
        assertThat(log.text).contains("2. Устранение ε-переходов: построение НКА")
        assertThat(log.text).contains("ε-замыкание(q0)")
        assertThat(log.text).contains("3. Минимизация НКА: удаление недостижимых состояний")
        assertThat(log.text).contains("4. Преобразование НКА в ДКА (метод подмножеств)")
        assertThat(log.text).contains("новое состояние")
    }

    @Test
    fun `logging is optional and keeps default behaviour`() {
        val epsilonNfa = "a|bc".parseRegexp().toEpsilonNfa()

        assertThat(epsilonNfa.states).isNotEmpty
    }
}
