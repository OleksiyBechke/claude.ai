package org.kpi.view;

import org.kpi.controller.CommandExecutor;
import org.kpi.intellisense.IntelliSenseEngine;
import org.kpi.model.Configuration;
import org.kpi.model.TerminalSession;
import org.kpi.syntax.SyntaxHighlighter;

import javax.swing.*;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Панель терміналу з текстовим полем та функціями виконання команд
 * Патерн: Observer - спостерігає за змінами в сесії
 * Власна реалізація командного рядка
 */
public class TerminalPanel extends JPanel {

    private final JTextPane textPane;
    private final TerminalSession session;
    private final Configuration config;
    private final SyntaxHighlighter syntaxHighlighter;
    private final IntelliSenseEngine intelliSense;

    private int promptPosition;
    private String currentPrompt;
    private boolean isExecuting;

    /**
     * Конструктор
     * @param session сесія терміналу
     */
    public TerminalPanel(TerminalSession session) {
        this.session = session;
        this.config = Configuration.getInstance();
        this.textPane = new JTextPane();
        this.syntaxHighlighter = new SyntaxHighlighter(textPane.getStyledDocument());
        this.intelliSense = new IntelliSenseEngine(textPane);
        this.isExecuting = false;

        initializeUI();
        setupTextPane();
        initializeSession();
    }

    /**
     * Ініціалізація UI
     */
    private void initializeUI() {
        setLayout(new BorderLayout());

        // Налаштування текстової панелі
        textPane.setBackground(config.getBackgroundColor());
        textPane.setForeground(config.getForegroundColor());
        textPane.setCaretColor(config.getCaretColor());
        textPane.setSelectionColor(config.getSelectionColor());
        textPane.setFont(config.getFont());
        textPane.setMargin(new Insets(5, 5, 5, 5));

        // Додаємо в scroll pane
        JScrollPane scrollPane = new JScrollPane(textPane);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        add(scrollPane, BorderLayout.CENTER);
    }

    /**
     * Налаштування текстової панелі та обробників подій
     */
    private void setupTextPane() {
        // Обробник клавіатури
        textPane.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                handleKeyPress(e);
            }

            @Override
            public void keyTyped(KeyEvent e) {
                handleKeyTyped(e);
            }
        });

        // Обробник документа для IntelliSense
        textPane.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                updateIntelliSense();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                updateIntelliSense();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                updateIntelliSense();
            }
        });

        // Обмеження редагування тільки після промпта
        ((AbstractDocument) textPane.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void remove(FilterBypass fb, int offset, int length) throws BadLocationException {
                if (offset >= promptPosition && !isExecuting) {
                    super.remove(fb, offset, length);
                }
            }

            @Override
            public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr)
                    throws BadLocationException {
                if (offset >= promptPosition && !isExecuting) {
                    super.insertString(fb, offset, string, attr);
                }
            }

            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
                    throws BadLocationException {
                if (offset >= promptPosition && !isExecuting) {
                    super.replace(fb, offset, length, text, attrs);
                }
            }
        });
    }

    /**
     * Обробка натискання клавіш
     */
    private void handleKeyPress(KeyEvent e) {
        // Перевіряємо IntelliSense
        if (intelliSense.handleKeyPress(e)) {
            e.consume();
            return;
        }

        switch (e.getKeyCode()) {
            case KeyEvent.VK_ENTER:
                if (!e.isShiftDown()) {
                    e.consume();
                    executeCurrentCommand();
                }
                break;

            case KeyEvent.VK_UP:
                e.consume();
                navigateHistoryUp();
                break;

            case KeyEvent.VK_DOWN:
                e.consume();
                navigateHistoryDown();
                break;

            case KeyEvent.VK_C:
                if (e.isControlDown()) {
                    if (textPane.getSelectedText() == null) {
                        // Ctrl+C без виділення - перервати команду
                        e.consume();
                        interruptCommand();
                    }
                }
                break;

            case KeyEvent.VK_L:
                if (e.isControlDown()) {
                    e.consume();
                    clearScreen();
                }
                break;

            case KeyEvent.VK_HOME:
                e.consume();
                textPane.setCaretPosition(promptPosition);
                break;

            case KeyEvent.VK_BACK_SPACE:
                if (textPane.getCaretPosition() <= promptPosition) {
                    e.consume();
                }
                break;

            case KeyEvent.VK_LEFT:
                if (textPane.getCaretPosition() <= promptPosition) {
                    e.consume();
                }
                break;
        }
    }

    /**
     * Обробка введення символів
     */
    private void handleKeyTyped(KeyEvent e) {
        if (isExecuting) {
            e.consume();
            return;
        }

        // Забороняємо введення перед промптом
        if (textPane.getCaretPosition() < promptPosition) {
            e.consume();
            textPane.setCaretPosition(textPane.getDocument().getLength());
        }
    }

    /**
     * Оновлює IntelliSense на основі поточного вводу
     */
    private void updateIntelliSense() {
        if (!config.isIntelliSenseEnabled() || isExecuting) {
            return;
        }

        SwingUtilities.invokeLater(() -> {
            try {
                String currentLine = getCurrentLine();
                intelliSense.handleInput(currentLine);

                // Застосовуємо підсвічування синтаксису
                if (config.isSyntaxHighlightingEnabled()) {
                    syntaxHighlighter.highlight(currentLine, promptPosition);
                }
            } catch (Exception e) {
                // Ігноруємо помилки
            }
        });
    }

    /**
     * Отримує поточний рядок команди
     */
    private String getCurrentLine() {
        try {
            int docLength = textPane.getDocument().getLength();
            int lineLength = docLength - promptPosition;

            if (lineLength <= 0) {
                return "";
            }

            return textPane.getDocument().getText(promptPosition, lineLength);
        } catch (BadLocationException e) {
            return "";
        }
    }

    /**
     * Ініціалізує PowerShell сесію
     */
    private void initializeSession() {
        currentPrompt = "PS " + session.getCurrentDirectory() + "> ";
        appendPrompt();

        // Ініціалізуємо PowerShell
        try {
            session.getExecutor().initializePowerShell(new CommandExecutor.OutputListener() {
                @Override
                public void onOutput(String output) {
                    // Початковий вивід PowerShell ігноруємо
                }

                @Override
                public void onError(String error) {
                    appendError("Помилка ініціалізації: " + error);
                }

                @Override
                public void onComplete(int exitCode) {
                    // Ігноруємо
                }
            });
        } catch (Exception e) {
            appendError("Не вдалося запустити PowerShell: " + e.getMessage());
        }
    }

    /**
     * Додає промпт до текстової панелі
     */
    private void appendPrompt() {
        SwingUtilities.invokeLater(() -> {
            try {
                StyledDocument doc = textPane.getStyledDocument();

                // Стиль для промпта
                SimpleAttributeSet promptStyle = new SimpleAttributeSet();
                StyleConstants.setForeground(promptStyle, new Color(0, 200, 0));
                StyleConstants.setBold(promptStyle, true);

                doc.insertString(doc.getLength(), currentPrompt, promptStyle);
                promptPosition = doc.getLength();

                textPane.setCaretPosition(promptPosition);
            } catch (BadLocationException e) {
                e.printStackTrace();
            }
        });
    }

    /**
     * Виконує поточну команду
     */
    private void executeCurrentCommand() {
        String command = getCurrentLine().trim();

        if (command.isEmpty()) {
            appendText("\n");
            appendPrompt();
            return;
        }

        // Перевіряємо, чи це невідома команда
        if (intelliSense.isUnknownCommand(command)) {
            appendWarning("Увага: команда '" + command.split("\\s+")[0] +
                    "' не розпізнана як команда PowerShell\n");
        }

        appendText("\n");
        isExecuting = true;
        intelliSense.hidePopup();

        // Виконуємо команду
        session.executeCommand(command, new CommandExecutor.OutputListener() {
            @Override
            public void onOutput(String output) {
                appendOutput(output);
            }

            @Override
            public void onError(String error) {
                appendError(error);
            }

            @Override
            public void onComplete(int exitCode) {
                isExecuting = false;
                appendPrompt();
            }
        });
    }

    /**
     * Навігація історією вгору
     */
    private void navigateHistoryUp() {
        String current = getCurrentLine();
        String previous = session.getPreviousCommand(current);

        if (previous != null) {
            replaceCurrentLine(previous);
        }
    }

    /**
     * Навігація історією вниз
     */
    private void navigateHistoryDown() {
        String next = session.getNextCommand();

        if (next != null) {
            replaceCurrentLine(next);
        } else {
            replaceCurrentLine("");
        }
    }

    /**
     * Замінює поточний рядок команди
     */
    private void replaceCurrentLine(String newText) {
        try {
            StyledDocument doc = textPane.getStyledDocument();
            int lineLength = doc.getLength() - promptPosition;

            if (lineLength > 0) {
                doc.remove(promptPosition, lineLength);
            }

            doc.insertString(promptPosition, newText, null);
            textPane.setCaretPosition(doc.getLength());

            // Оновлюємо підсвічування
            if (config.isSyntaxHighlightingEnabled()) {
                syntaxHighlighter.highlight(newText, promptPosition);
            }
        } catch (BadLocationException e) {
            e.printStackTrace();
        }
    }

    /**
     * Перериває виконання команди
     */
    private void interruptCommand() {
        if (isExecuting) {
            session.interruptCommand();
            appendError("\n^C\n");
            isExecuting = false;
            appendPrompt();
        }
    }

    /**
     * Очищає екран
     */
    private void clearScreen() {
        try {
            textPane.getDocument().remove(0, textPane.getDocument().getLength());
            appendPrompt();
        } catch (BadLocationException e) {
            e.printStackTrace();
        }
    }

    /**
     * Додає звичайний текст
     */
    private void appendText(String text) {
        SwingUtilities.invokeLater(() -> {
            try {
                StyledDocument doc = textPane.getStyledDocument();
                doc.insertString(doc.getLength(), text, null);
                textPane.setCaretPosition(doc.getLength());
            } catch (BadLocationException e) {
                e.printStackTrace();
            }
        });
    }

    /**
     * Додає вивід команди
     */
    private void appendOutput(String output) {
        SwingUtilities.invokeLater(() -> {
            try {
                StyledDocument doc = textPane.getStyledDocument();
                SimpleAttributeSet style = new SimpleAttributeSet();
                StyleConstants.setForeground(style, config.getForegroundColor());

                doc.insertString(doc.getLength(), output, style);
                textPane.setCaretPosition(doc.getLength());
            } catch (BadLocationException e) {
                e.printStackTrace();
            }
        });
    }

    /**
     * Додає помилку
     */
    private void appendError(String error) {
        SwingUtilities.invokeLater(() -> {
            try {
                StyledDocument doc = textPane.getStyledDocument();
                SimpleAttributeSet errorStyle = new SimpleAttributeSet();
                StyleConstants.setForeground(errorStyle, new Color(255, 100, 100));

                doc.insertString(doc.getLength(), error, errorStyle);
                textPane.setCaretPosition(doc.getLength());
            } catch (BadLocationException e) {
                e.printStackTrace();
            }
        });
    }

    /**
     * Додає попередження
     */
    private void appendWarning(String warning) {
        SwingUtilities.invokeLater(() -> {
            try {
                StyledDocument doc = textPane.getStyledDocument();
                SimpleAttributeSet warnStyle = new SimpleAttributeSet();
                StyleConstants.setForeground(warnStyle, new Color(255, 200, 0));

                doc.insertString(doc.getLength(), warning, warnStyle);
                textPane.setCaretPosition(doc.getLength());
            } catch (BadLocationException e) {
                e.printStackTrace();
            }
        });
    }

    /**
     * Оновлює налаштування з конфігурації
     */
    public void updateConfiguration() {
        textPane.setBackground(config.getBackgroundColor());
        textPane.setForeground(config.getForegroundColor());
        textPane.setCaretColor(config.getCaretColor());
        textPane.setSelectionColor(config.getSelectionColor());
        textPane.setFont(config.getFont());

        intelliSense.setEnabled(config.isIntelliSenseEnabled());
    }

    /**
     * Фокусує текстову панель
     */
    public void focusTerminal() {
        textPane.requestFocusInWindow();
    }

    /**
     * Отримує сесію терміналу
     */
    public TerminalSession getSession() {
        return session;
    }

    /**
     * Завершує сесію терміналу
     */
    public void terminate() {
        session.terminate();
    }
}