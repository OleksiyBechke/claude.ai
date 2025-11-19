package org.kpi.intellisense;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.List;

/**
 * Головний движок IntelliSense
 * Об'єднує всі компоненти автодоповнення
 * Патерн: Facade - спрощує роботу з підсистемою IntelliSense
 */
public class IntelliSenseEngine {

    private final CommandSuggester suggester;
    private final AutoCompletePopup popup;
    private final JTextPane textPane;
    private boolean enabled;
    private String currentInput;

    /**
     * Конструктор
     * @param textPane текстове поле для автодоповнення
     */
    public IntelliSenseEngine(JTextPane textPane) {
        this.textPane = textPane;
        this.suggester = new CommandSuggester();
        this.popup = new AutoCompletePopup(textPane);
        this.enabled = true;
        this.currentInput = "";

        setupPopupListener();
    }

    /**
     * Налаштування слухача popup
     */
    private void setupPopupListener() {
        popup.setCompletionListener(completion -> {
            insertCompletion(completion);
        });
    }

    /**
     * Обробляє введення тексту
     * @param text поточний текст
     */
    public void handleInput(String text) {
        if (!enabled || text == null) {
            popup.hidePopup();
            return;
        }

        currentInput = text;

        // Отримуємо пропозиції
        List<String> suggestions = suggester.getSuggestions(text);

        if (!suggestions.isEmpty()) {
            // Обчислюємо позицію для popup
            try {
                Rectangle rect = textPane.modelToView(textPane.getCaretPosition());
                if (rect != null) {
                    popup.showSuggestions(suggestions, rect.x, rect.y + rect.height);
                }
            } catch (Exception e) {
                // Ігноруємо помилки позиціонування
            }
        } else {
            popup.hidePopup();
        }
    }

    /**
     * Обробляє натискання клавіш
     * @param e подія клавіатури
     * @return true якщо подію оброблено
     */
    public boolean handleKeyPress(KeyEvent e) {
        if (!enabled || !popup.isPopupVisible()) {
            return false;
        }

        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP:
                popup.moveSelectionUp();
                return true;

            case KeyEvent.VK_DOWN:
                popup.moveSelectionDown();
                return true;

            case KeyEvent.VK_ENTER:
            case KeyEvent.VK_TAB:
                String selected = popup.getSelectedSuggestion();
                if (selected != null) {
                    insertCompletion(selected);
                    return true;
                }
                break;

            case KeyEvent.VK_ESCAPE:
                popup.hidePopup();
                return true;
        }

        return false;
    }

    /**
     * Вставляє автодоповнення в текст
     * @param completion текст для доповнення
     */
    private void insertCompletion(String completion) {
        try {
            String text = getCurrentLineText();
            String[] parts = text.split("\\s+");

            if (parts.length > 0) {
                String lastPart = parts[parts.length - 1];

                // Якщо доповнення починається з того ж, що й останнє слово
                if (completion.toLowerCase().startsWith(lastPart.toLowerCase())) {
                    // Видаляємо останнє слово і вставляємо доповнення
                    int lineStart = getLineStartOffset();
                    int caretPos = textPane.getCaretPosition();
                    int deleteStart = caretPos - lastPart.length();

                    textPane.getDocument().remove(deleteStart, lastPart.length());
                    textPane.getDocument().insertString(deleteStart, completion, null);
                } else {
                    // Просто додаємо доповнення
                    textPane.getDocument().insertString(
                            textPane.getCaretPosition(),
                            " " + completion,
                            null
                    );
                }
            }

            popup.hidePopup();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Отримує текст поточного рядка
     * @return текст рядка
     */
    private String getCurrentLineText() {
        try {
            int caretPos = textPane.getCaretPosition();
            int lineStart = getLineStartOffset();
            int length = caretPos - lineStart;

            if (length <= 0) {
                return "";
            }

            return textPane.getDocument().getText(lineStart, length);
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * Отримує зміщення початку поточного рядка
     * @return зміщення
     */
    private int getLineStartOffset() {
        try {
            int caretPos = textPane.getCaretPosition();
            String text = textPane.getDocument().getText(0, caretPos);
            int lastNewline = text.lastIndexOf('\n');
            return lastNewline + 1;
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Перевіряє, чи є команда невідомою
     * @param command команда
     * @return true якщо невідома
     */
    public boolean isUnknownCommand(String command) {
        return suggester.isUnknownCommand(command);
    }

    /**
     * Отримує опис команди
     * @param command команда
     * @return опис
     */
    public String getCommandDescription(String command) {
        return suggester.getCommandDescription(command);
    }

    /**
     * Ховає popup
     */
    public void hidePopup() {
        popup.hidePopup();
    }

    /**
     * Вмикає/вимикає IntelliSense
     * @param enabled статус
     */
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        if (!enabled) {
            popup.hidePopup();
        }
    }

    /**
     * Перевіряє, чи увімкнений IntelliSense
     * @return true якщо увімкнений
     */
    public boolean isEnabled() {
        return enabled;
    }

    /**
     * Отримує suggester
     * @return CommandSuggester
     */
    public CommandSuggester getSuggester() {
        return suggester;
    }
}