package org.kpi.syntax;

import javax.swing.text.*;
import java.awt.Color;
import java.util.List;

/**
 * Клас для підсвічування синтаксису PowerShell команд
 * Патерн: Strategy - стратегія підсвічування
 * Використовує власний лексер замість сторонніх бібліотек
 */
public class SyntaxHighlighter {

    private final PowerShellLexer lexer;
    private final StyledDocument document;

    /**
     * Конструктор підсвічувача синтаксису
     * @param document документ для підсвічування
     */
    public SyntaxHighlighter(StyledDocument document) {
        this.document = document;
        this.lexer = new PowerShellLexer();
    }

    /**
     * Застосовує підсвічування до тексту
     * @param text текст для підсвічування
     * @param offset зміщення в документі
     */
    public void highlight(String text, int offset) {
        // Отримуємо токени з лексера
        List<PowerShellLexer.Token> tokens = lexer.tokenize(text);

        // Застосовуємо стилі до кожного токену
        for (PowerShellLexer.Token token : tokens) {
            SimpleAttributeSet style = new SimpleAttributeSet();
            StyleConstants.setForeground(style, token.type.getColor());

            try {
                document.setCharacterAttributes(
                        offset + token.start,
                        token.end - token.start,
                        style,
                        true
                );
            } catch (Exception e) {
                // Ігноруємо помилки при застосуванні стилів
            }
        }
    }

    /**
     * Підсвічує весь рядок у документі
     * @param lineNumber номер рядка
     */
    public void highlightLine(int lineNumber) {
        try {
            Element root = document.getDefaultRootElement();
            if (lineNumber < 0 || lineNumber >= root.getElementCount()) {
                return;
            }

            Element line = root.getElement(lineNumber);
            int start = line.getStartOffset();
            int end = line.getEndOffset();
            int length = end - start;

            if (length <= 0) return;

            String text = document.getText(start, length);
            highlight(text, start);

        } catch (BadLocationException e) {
            e.printStackTrace();
        }
    }

    /**
     * Підсвічує весь документ
     */
    public void highlightAll() {
        try {
            String text = document.getText(0, document.getLength());
            highlight(text, 0);
        } catch (BadLocationException e) {
            e.printStackTrace();
        }
    }

    /**
     * Скидає підсвічування до стандартного кольору
     * @param offset зміщення
     * @param length довжина
     * @param color колір
     */
    public void resetHighlight(int offset, int length, Color color) {
        SimpleAttributeSet style = new SimpleAttributeSet();
        StyleConstants.setForeground(style, color);
        document.setCharacterAttributes(offset, length, style, true);
    }

    /**
     * Перевіряє, чи є слово командою
     * @param word слово для перевірки
     * @return true якщо це команда
     */
    public boolean isCommand(String word) {
        return lexer.isCommand(word);
    }

    /**
     * Отримує лексер
     * @return лексер PowerShell
     */
    public PowerShellLexer getLexer() {
        return lexer;
    }
}