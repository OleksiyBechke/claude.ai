package org.kpi.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Клас для зберігання історії виконаних команд
 * Реалізує навігацію по історії за допомогою стрілок вгору/вниз
 */
public class CommandHistory {

    private final List<String> history;
    private int currentPosition;
    private String tempCommand; // Тимчасова команда при навігації
    private static final int MAX_HISTORY_SIZE = 1000;

    /**
     * Конструктор
     */
    public CommandHistory() {
        this.history = new ArrayList<>();
        this.currentPosition = -1;
        this.tempCommand = "";
    }

    /**
     * Додає команду до історії
     * @param command команда для додавання
     */
    public void addCommand(String command) {
        if (command == null || command.trim().isEmpty()) {
            return;
        }

        String trimmedCommand = command.trim();

        // Не додаємо дублікати підряд
        if (!history.isEmpty() && history.get(history.size() - 1).equals(trimmedCommand)) {
            resetPosition();
            return;
        }

        history.add(trimmedCommand);

        // Обмежуємо розмір історії
        if (history.size() > MAX_HISTORY_SIZE) {
            history.remove(0);
        }

        resetPosition();
    }

    /**
     * Отримує попередню команду з історії (стрілка вгору)
     * @param currentInput поточний введений текст
     * @return попередня команда або null
     */
    public String getPrevious(String currentInput) {
        if (history.isEmpty()) {
            return null;
        }

        // Якщо це перший раз, зберігаємо поточну команду
        if (currentPosition == -1) {
            tempCommand = currentInput;
            currentPosition = history.size() - 1;
        } else if (currentPosition > 0) {
            currentPosition--;
        }

        if (currentPosition >= 0 && currentPosition < history.size()) {
            return history.get(currentPosition);
        }

        return null;
    }

    /**
     * Отримує наступну команду з історії (стрілка вниз)
     * @return наступна команда або тимчасова команда
     */
    public String getNext() {
        if (history.isEmpty() || currentPosition == -1) {
            return null;
        }

        currentPosition++;

        // Якщо досягли кінця, повертаємо тимчасову команду
        if (currentPosition >= history.size()) {
            currentPosition = -1;
            String result = tempCommand;
            tempCommand = "";
            return result;
        }

        return history.get(currentPosition);
    }

    /**
     * Скидає позицію в історії
     */
    public void resetPosition() {
        currentPosition = -1;
        tempCommand = "";
    }

    /**
     * Отримує всю історію команд
     * @return список команд
     */
    public List<String> getHistory() {
        return new ArrayList<>(history);
    }

    /**
     * Очищує історію команд
     */
    public void clear() {
        history.clear();
        resetPosition();
    }

    /**
     * Отримує розмір історії
     * @return кількість команд в історії
     */
    public int size() {
        return history.size();
    }

    /**
     * Перевіряє, чи порожня історія
     * @return true якщо історія порожня
     */
    public boolean isEmpty() {
        return history.isEmpty();
    }

    /**
     * Шукає команди в історії за префіксом
     * @param prefix префікс для пошуку
     * @return список команд, що починаються з префіксу
     */
    public List<String> searchByPrefix(String prefix) {
        List<String> results = new ArrayList<>();

        if (prefix == null || prefix.isEmpty()) {
            return results;
        }

        String lowerPrefix = prefix.toLowerCase();

        for (String command : history) {
            if (command.toLowerCase().startsWith(lowerPrefix)) {
                if (!results.contains(command)) {
                    results.add(command);
                }
            }
        }

        return results;
    }

    /**
     * Отримує останню команду
     * @return остання команда або null
     */
    public String getLastCommand() {
        if (history.isEmpty()) {
            return null;
        }
        return history.get(history.size() - 1);
    }

    /**
     * Отримує команду за індексом
     * @param index індекс команди
     * @return команда або null
     */
    public String getCommand(int index) {
        if (index >= 0 && index < history.size()) {
            return history.get(index);
        }
        return null;
    }
}