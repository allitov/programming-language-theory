package io.allitov.rgr.ui

import io.allitov.rgr.converter.convertToDfa
import io.allitov.rgr.converter.convertToNfa
import io.allitov.rgr.converter.toEpsilonNfa
import io.allitov.rgr.regexp.RegexpParser.RegexpParseException
import io.allitov.rgr.regexp.parseRegexp
import io.allitov.rgr.util.GraphvizUtils
import java.awt.BorderLayout
import java.awt.Cursor
import java.awt.Dimension
import java.awt.Font
import java.io.File
import java.nio.file.Path
import javax.swing.BorderFactory
import javax.swing.ImageIcon
import javax.swing.JButton
import javax.swing.JComponent
import javax.swing.JFileChooser
import javax.swing.JFrame
import javax.swing.JLabel
import javax.swing.JMenuBar
import javax.swing.JMenuItem
import javax.swing.JOptionPane
import javax.swing.JPanel
import javax.swing.JScrollPane
import javax.swing.JSplitPane
import javax.swing.JTabbedPane
import javax.swing.JTextArea
import javax.swing.JTextField
import javax.swing.UIManager
import javax.swing.WindowConstants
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
    private var calculations = ""

    init {
        defaultCloseOperation = WindowConstants.EXIT_ON_CLOSE
        layout = BorderLayout(8, 8)
        add(inputPanel(), BorderLayout.NORTH)
        add(JSplitPane(JSplitPane.HORIZONTAL_SPLIT, JScrollPane(calcArea), imagesTabs).apply {
            resizeWeight = 0.4
        }, BorderLayout.CENTER)
        setJMenuBar(menuBar())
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

    private fun menuBar(): JMenuBar = JMenuBar().apply {
        add(item("Автор") { showTextDialog("Автор", AUTHOR) })
        add(item("Тема") { showTextDialog("Тема", TOPIC) })
        add(item("Справка") { showTextDialog("Справка", HELP) })
        add(item("Расчёты") { build() })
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
            val epsilonNfa = source.parseRegexp().toEpsilonNfa()
            val nfa = epsilonNfa.convertToNfa()
            val dfa = nfa.convertToDfa()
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
                    "ε-НКА (алгоритм Томпсона)" to GraphvizUtils.renderEpsilonNfa(epsilonNfa),
                    "НКА (после устранения ε-переходов)" to GraphvizUtils.renderNfa(nfa),
                    "ДКА (метод подмножеств)" to GraphvizUtils.renderDfa(dfa),
                )
            )
        } catch (e: RegexpParseException) {
            showError("Не удалось разобрать регулярное выражение: ${e.message}")
        } catch (e: StackOverflowError) {
            showError("Выражение слишком сложное: уменьшите глубину вложенности.")
        } catch (e: Exception) {
            showError("Не удалось выполнить построение: ${e.message}")
        } finally {
            rootPane.cursor = Cursor.getDefaultCursor()
        }
    }

    private fun refreshImages(sections: List<Pair<String, Path>>) {
        imagesTabs.removeAll()
        for ((title, path) in sections) {
            val image = JLabel(ImageIcon(path.readBytes()), JLabel.CENTER)
            imagesTabs.addTab(title.substringBefore(" ("), scrollable(image))
            imagesTabs.setToolTipTextAt(imagesTabs.tabCount - 1, title)
        }
        imagesTabs.selectedIndex = 0
        imagesTabs.revalidate()
        imagesTabs.repaint()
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

    private fun showTextDialog(title: String, text: String) {
        val area = JTextArea(text).apply {
            isEditable = false
            lineWrap = true
            wrapStyleWord = true
            font = Font(Font.SANS_SERIF, Font.PLAIN, 13)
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
        const val RESULT_FILE_NAME = "результаты.txt"
        const val FRAME_WIDTH = 1300
        const val FRAME_HEIGHT = 820
        const val MIN_FRAME_WIDTH = 900
        const val MIN_FRAME_HEIGHT = 600
        const val SCROLL_UNIT = 24
        const val DIALOG_WIDTH = 560
        const val DIALOG_HEIGHT = 340
        val AUTHOR = """
            Расчётно-графическая работа
            «Построение конечных автоматов по регулярному выражению»

            Автор: allitov (io.allitov)
        """.trimIndent()
        val TOPIC = """
            Тема работы:
            построение ε-НКА из регулярного выражения по алгоритму Томпсона,
            преобразование ε-НКА в НКА (устранение ε-переходов) и
            преобразование НКА в ДКА (метод подмножеств).

            Для введённого регулярного выражения строятся три автомата:
              1. ε-НКА — алгоритм Томпсона;
              2. НКА   — устранение ε-переходов;
              3. ДКА   — построение подмножеств состояний.
            Каждый автомат выводится в виде графа (изображение PNG)
            и таблицы переходов в нотации M = (Q, V, δ, q₀, F).
        """.trimIndent()
        val HELP = """
            Формат ввода регулярного выражения:
              • символы входного алфавита: a, b, c, …, 0, 1, …
                (в том числе символы + и λ — они воспринимаются как обычные символы);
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
        val FILE_NOTE = """

            ----------------------------------------
            Изображения автоматов сохранены в каталоге rgr/src/main/resources:
              epsilon-nfa.png — ε-НКА
              nfa.png         — НКА
              dfa.png         — ДКА
        """
    }
}
