package io.allitov.rgr.ui

import io.allitov.rgr.automaton.Dfa
import io.allitov.rgr.automaton.Nfa
import io.allitov.rgr.converter.convertToDfa
import io.allitov.rgr.converter.convertToNfa
import io.allitov.rgr.converter.removeUnreachableStates
import io.allitov.rgr.converter.toEpsilonNfa
import io.allitov.rgr.regexp.RegexpParser.RegexpParseException
import io.allitov.rgr.regexp.parseRegexp
import io.allitov.rgr.util.CalculationLog
import io.allitov.rgr.util.ChainGenerator
import io.allitov.rgr.util.GraphvizUtils
import java.awt.BorderLayout
import java.awt.Cursor
import java.awt.Dimension
import java.awt.Font
import java.io.File
import java.nio.file.Path
import javax.swing.*
import kotlin.io.path.readBytes
import kotlin.io.path.writeText

class RgrFrame : JFrame(TITLE) {

    private val regexpField = JTextField(DEFAULT_REGEXP)
    private val buildButton = JButton("Построить")
    private val calcArea = JTextArea().apply {
        isEditable = false
        font = Font(Font.MONOSPACED, Font.PLAIN, 13)
    }
    private val imagesTabs = JTabbedPane()
    private val epsilonNfaImage = imageLabel()
    private val nfaImage = imageLabel()
    private val dfaImage = imageLabel()
    private var calculations = ""
    private var steps = ""

    init {
        defaultCloseOperation = EXIT_ON_CLOSE
        layout = BorderLayout(8, 8)
        add(inputPanel(), BorderLayout.NORTH)
        add(JSplitPane(JSplitPane.HORIZONTAL_SPLIT, JScrollPane(calcArea), imagesTabs).apply {
            resizeWeight = 0.4
        }, BorderLayout.CENTER)
        jMenuBar = menuBar()
        imagesTabs.addTab("ε-НКА", scrollable(epsilonNfaImage))
        imagesTabs.addTab("НКА", scrollable(nfaImage))
        imagesTabs.addTab("ДКА", scrollable(dfaImage))
        imagesTabs.setToolTipTextAt(0, "ε-НКА (алгоритм Томпсона)")
        imagesTabs.setToolTipTextAt(1, "НКА (после устранения ε-переходов и недостижимых состояний)")
        imagesTabs.setToolTipTextAt(2, "ДКА (метод подмножеств)")
        imagesTabs.selectedIndex = 0
        regexpField.addActionListener { build() }
        buildButton.addActionListener { build() }
        size = Dimension(FRAME_WIDTH, FRAME_HEIGHT)
        minimumSize = Dimension(MIN_FRAME_WIDTH, MIN_FRAME_HEIGHT)
        setLocationRelativeTo(null)
        build()
    }

    private fun inputPanel(): JComponent = JPanel(BorderLayout(8, 8)).apply {
        border = BorderFactory.createTitledBorder("Регулярное выражение")
        add(regexpField, BorderLayout.CENTER)
        add(buildButton, BorderLayout.EAST)
    }

    private fun checkChains(source: String, epsilonNfa: Nfa, nfa: Nfa, dfa: Dfa, log: CalculationLog) {
        log.section("Проверка эквивалентности автоматов на цепочках")
        val chains = ChainGenerator.generateChains(source)
        if (chains.isEmpty()) {
            log.step("цепочки не сгенерированы")
            return
        }
        log.step(
            "сгенерированные цепочки (не более ${ChainGenerator.DEFAULT_CHAIN_COUNT}, " +
                "максимальная длина ${ChainGenerator.DEFAULT_MAX_LENGTH}): " +
                chains.joinToString(", ") { displayChain(it) }
        )
        var consistent = true
        for (chain in chains) {
            val answers = listOf(
                epsilonNfa.accept(chain) to "ε-НКА",
                nfa.accept(chain) to "НКА",
                dfa.accept(chain) to "ДКА",
            )
            if (answers.map { it.first }.toSet().size > 1) consistent = false
            log.step("цепочка ${displayChain(chain)}: " + answers.joinToString(", ") { (accepted, name) -> "$name = ${accepted.yesNo()}" })
        }
        log.step(
            if (consistent) "результат: ответы всех трёх автоматов совпали на всех цепочках — преобразования эквивалентны"
            else "результат: обнаружено расхождение ответов — автоматы не эквивалентны"
        )
    }

    private fun displayChain(chain: String): String = if (chain.isEmpty()) "λ" else "'$chain'"

    private fun Boolean.yesNo(): String = if (this) "да" else "нет"

    private fun menuBar(): JMenuBar = JMenuBar().apply {
        add(item("Автор") { showTextDialog("Автор", AUTHOR) })
        add(item("Тема") { showTextDialog("Тема", TOPIC) })
        add(item("Справка") { showTextDialog("Справка", HELP) })
        add(item("Расчёты") { showCalculations() })
        add(item("Запись результатов в файл") { saveToFile() })
    }

    private fun item(title: String, action: () -> Unit): JMenuItem =
        JMenuItem(title).apply { addActionListener { action() } }

    private fun build() {
        val source = regexpField.text.trim()
        if (source.isEmpty()) {
            showWarning("Введите регулярное выражение.")
            return
        }
        rootPane.cursor = Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR)
        try {
            val log = CalculationLog()
            val epsilonNfa = source.parseRegexp().toEpsilonNfa(log)
            val nfa = epsilonNfa.convertToNfa(log).removeUnreachableStates(log)
            val dfa = nfa.convertToDfa(log)
            checkChains(source, epsilonNfa, nfa, dfa, log)
            calculations = buildString {
                appendLine("Регулярное выражение: $source")
                appendLine()
                append(AutomatonFormatter.formatEpsilonNfa(epsilonNfa))
                append(AutomatonFormatter.formatNfa(nfa))
                append(AutomatonFormatter.formatDfa(dfa))
            }
            calcArea.text = calculations
            calcArea.caretPosition = 0
            refreshImages(
                listOf(
                    epsilonNfaImage to GraphvizUtils.renderEpsilonNfa(epsilonNfa),
                    nfaImage to GraphvizUtils.renderNfa(nfa),
                    dfaImage to GraphvizUtils.renderDfa(dfa),
                )
            )
            steps = log.text
        } catch (e: RegexpParseException) {
            showError("Не удалось разобрать регулярное выражение: ${e.message}")
        } catch (_: StackOverflowError) {
            showError("Выражение слишком сложное: уменьшите глубину вложенности.")
        } catch (e: Exception) {
            showError("Не удалось выполнить построение: ${e.message}")
        } finally {
            rootPane.cursor = Cursor.getDefaultCursor()
        }
    }

    private fun refreshImages(images: List<Pair<JLabel, Path>>) {
        for ((label, path) in images) {
            label.icon = ImageIcon(path.readBytes())
        }
    }

    private fun imageLabel(): JLabel = JLabel().apply {
        horizontalAlignment = JLabel.CENTER
        verticalAlignment = JLabel.CENTER
    }

    private fun scrollable(content: JComponent): JScrollPane = JScrollPane(content).apply {
        verticalScrollBar.unitIncrement = SCROLL_UNIT
        horizontalScrollBar.unitIncrement = SCROLL_UNIT
    }

    private fun saveToFile() {
        if (calculations.isEmpty()) {
            showWarning("Расчёты ещё не выполнены. Сначала нажмите «Построить».")
            return
        }
        val chooser = JFileChooser().apply { selectedFile = File(RESULT_FILE_NAME) }
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return
        val file = chooser.selectedFile
        try {
            file.toPath().writeText(calculations + FILE_NOTE)
            showInfo("Результаты записаны в файл:\n${file.absolutePath}")
        } catch (e: Exception) {
            showError("Не удалось записать результаты в файл '${file.absolutePath}': ${e.message}")
        }
    }

    private fun showCalculations() {
        if (steps.isEmpty()) {
            showWarning("Расчёты ещё не выполнены. Сначала нажмите «Построить».")
            return
        }
        showTextDialog("Пошаговые расчёты", steps, monospaced = true)
    }

    private fun showTextDialog(title: String, text: String, monospaced: Boolean = false) {
        val area = JTextArea(text).apply {
            isEditable = false
            lineWrap = true
            wrapStyleWord = true
            font = Font(if (monospaced) Font.MONOSPACED else Font.SANS_SERIF, Font.PLAIN, 13)
        }
        val scroll = JScrollPane(area).apply { preferredSize = Dimension(DIALOG_WIDTH, DIALOG_HEIGHT) }
        JOptionPane.showMessageDialog(this, scroll, title, JOptionPane.INFORMATION_MESSAGE)
    }

    private fun showError(message: String): Unit =
        JOptionPane.showMessageDialog(this, message, "Ошибка", JOptionPane.ERROR_MESSAGE)

    private fun showWarning(message: String): Unit =
        JOptionPane.showMessageDialog(this, message, "Внимание", JOptionPane.WARNING_MESSAGE)

    private fun showInfo(message: String): Unit =
        JOptionPane.showMessageDialog(this, message, "Информация", JOptionPane.INFORMATION_MESSAGE)

    private companion object {
        const val TITLE = "Построение ε-НКА, НКА и ДКА по регулярному выражению"
        const val DEFAULT_REGEXP = "a|bc"
        const val RESULT_FILE_NAME = "results.txt"
        const val FRAME_WIDTH = 1300
        const val FRAME_HEIGHT = 820
        const val MIN_FRAME_WIDTH = 900
        const val MIN_FRAME_HEIGHT = 600
        const val SCROLL_UNIT = 24
        const val DIALOG_WIDTH = 560
        const val DIALOG_HEIGHT = 340
        val AUTHOR = """
            Автор: студент группы ИП-316
            Литовкин Александр Олегович
        """.trimIndent()
        val TOPIC = """
            Преобразования КС-грамматик
            Реализовать алгоритм Томпсона для построения НКА по регулярному
            выражению. Реализовать преобразование НКА в ДКА. Все преобразования
            выполнять поэтапно с выводом на экран. Проверить эквивалентность полученных
            результатов, путем генерации различных цепочек.
        """.trimIndent()
        val HELP = """
            Формат ввода регулярного выражения:
              • символы входного алфавита: a, b, c, …, 0, 1, …
              • конкатенация — запись выражений подряд: ab;
              • объединение — знак |: a|b;
              • итерация (замыкание) — знак *: a*;
              • группировка — круглые скобки: (a|b)*.

            Приоритет операций (в порядке убывания): * , конкатенация, | .

            Примеры ввода:
              a|bc
              (a|b)*abb
              (0|1)*11
              (0|1)*00(0|1)*

            Пустой ввод не допускается.
        """.trimIndent()
        const val FILE_NOTE = """

            ----------------------------------------
            Изображения автоматов сохранены в каталоге rgr/src/main/resources:
              epsilon-nfa.png — ε-НКА
              nfa.png         — НКА
              dfa.png         — ДКА
        """
    }
}
