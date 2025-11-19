package org.kpi.model;

import org.kpi.controller.CommandExecutor;
import java.util.UUID;

/**
 * Модель сесії терміналу
 * Патерн: Facade - об'єднує командний виконавець та історію
 * Кожна вкладка має свою власну сесію
 */
public class TerminalSession {

    private final String sessionId;
    private final CommandHistory history;
    private final CommandExecutor executor;
    private String title;
    private String currentDirectory;
    private boolean isActive;

    /**
     * Конструктор
     * @param workingDirectory початкова робоча директорія
     */
    public TerminalSession(String workingDirectory) {
        this.sessionId = UUID.randomUUID().toString();
        this.history = new CommandHistory();
        this.executor = new CommandExecutor(workingDirectory);
        this.currentDirectory = workingDirectory;
        this.title = "Terminal";
        this.isActive = true;
    }

    /**
     * Виконує команду в сесії
     * @param command команда
     * @param listener слухач виводу
     */
    public void executeCommand(String command, CommandExecutor.OutputListener listener) {
        // Додаємо команду до історії
        history.addCommand(command);

        // Якщо команда змінює директорію
        if (command.trim().toLowerCase().startsWith("cd ") ||
                command.trim().toLowerCase().startsWith("set-location")) {
            updateDirectory(command);
        }

        // Виконуємо команду
        executor.executeCommand(command, listener);
    }

    /**
     * Оновлює поточну директорію на основі команди
     * @param command команда зміни директорії
     */
    private void updateDirectory(String command) {
        String[] parts = command.trim().split("\\s+", 2);
        if (parts.length > 1) {
            String newDir = parts[1].replace("'", "").replace("\"", "").trim();

            // Обробляємо відносні шляхи
            if (!newDir.contains(":") && !newDir.startsWith("\\")) {
                newDir = currentDirectory + "\\" + newDir;
            }

            currentDirectory = newDir;
            executor.changeWorkingDirectory(newDir);
        }
    }

    /**
     * Отримує попередню команду з історії
     * @param currentInput поточний ввід
     * @return попередня команда
     */
    public String getPreviousCommand(String currentInput) {
        return history.getPrevious(currentInput);
    }

    /**
     * Отримує наступну команду з історії
     * @return наступна команда
     */
    public String getNextCommand() {
        return history.getNext();
    }

    /**
     * Скидає позицію в історії
     */
    public void resetHistoryPosition() {
        history.resetPosition();
    }

    /**
     * Перериває виконання команди
     */
    public void interruptCommand() {
        executor.interruptCommand();
    }

    /**
     * Завершує сесію
     */
    public void terminate() {
        isActive = false;
        executor.terminate();
    }

    // Getters and Setters

    public String getSessionId() {
        return sessionId;
    }

    public CommandHistory getHistory() {
        return history;
    }

    public CommandExecutor getExecutor() {
        return executor;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCurrentDirectory() {
        return currentDirectory;
    }

    public void setCurrentDirectory(String currentDirectory) {
        this.currentDirectory = currentDirectory;
        executor.changeWorkingDirectory(currentDirectory);
    }

    public boolean isActive() {
        return isActive;
    }
}