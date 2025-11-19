package org.kpi.intellisense;

import org.kpi.syntax.PowerShellLexer;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Клас для пропонування команд та автодоповнення
 * Власна реалізація механізму IntelliSense без використання сторонніх бібліотек
 * Патерн: Strategy - стратегія пошуку підказок
 */
public class CommandSuggester {

    private final PowerShellLexer lexer;
    private final Map<String, List<String>> commandParameters;
    private final List<String> fileSystemPaths;

    /**
     * Конструктор
     */
    public CommandSuggester() {
        this.lexer = new PowerShellLexer();
        this.commandParameters = new HashMap<>();
        this.fileSystemPaths = new ArrayList<>();
        initializeCommandParameters();
    }

    /**
     * Ініціалізація параметрів команд
     * Реалізовано вручну замість використання сторонніх бібліотек
     */
    private void initializeCommandParameters() {
        // Get-ChildItem параметри
        commandParameters.put("Get-ChildItem", Arrays.asList(
                "-Path", "-Filter", "-Recurse", "-Force", "-Name",
                "-Include", "-Exclude", "-Directory", "-File", "-Hidden"
        ));

        // Get-Content параметри
        commandParameters.put("Get-Content", Arrays.asList(
                "-Path", "-Encoding", "-Raw", "-TotalCount", "-Tail"
        ));

        // Set-Location параметри
        commandParameters.put("Set-Location", Arrays.asList(
                "-Path", "-PassThru", "-StackName"
        ));

        // Get-Process параметри
        commandParameters.put("Get-Process", Arrays.asList(
                "-Name", "-Id", "-ComputerName", "-Module", "-FileVersionInfo"
        ));

        // Select-Object параметри
        commandParameters.put("Select-Object", Arrays.asList(
                "-Property", "-First", "-Last", "-Skip", "-Unique", "-ExpandProperty"
        ));

        // Where-Object параметри
        commandParameters.put("Where-Object", Arrays.asList(
                "-Property", "-Value", "-FilterScript", "-EQ", "-NE", "-GT", "-LT"
        ));

        // Copy-Item параметри
        commandParameters.put("Copy-Item", Arrays.asList(
                "-Path", "-Destination", "-Recurse", "-Force", "-Filter", "-Include"
        ));

        // Додаємо параметри для коротких команд
        commandParameters.put("ls", commandParameters.get("Get-ChildItem"));
        commandParameters.put("dir", commandParameters.get("Get-ChildItem"));
        commandParameters.put("cd", commandParameters.get("Set-Location"));
        commandParameters.put("cat", commandParameters.get("Get-Content"));
    }

    /**
     * Отримує пропозиції для поточного вводу
     * @param input поточний текст
     * @return список пропозицій
     */
    public List<String> getSuggestions(String input) {
        if (input == null || input.trim().isEmpty()) {
            return new ArrayList<>();
        }

        String trimmed = input.trim();
        String[] parts = trimmed.split("\\s+");

        if (parts.length == 0) {
            return new ArrayList<>();
        }

        String lastPart = parts[parts.length - 1];

        // Якщо це перше слово - пропонуємо команди
        if (parts.length == 1) {
            return suggestCommands(lastPart);
        }

        // Якщо останнє слово починається з "-" - пропонуємо параметри
        if (lastPart.startsWith("-")) {
            String command = parts[0];
            return suggestParameters(command, lastPart);
        }

        // Якщо попереднє слово - це параметр -Path - пропонуємо шляхи
        if (parts.length >= 2 && parts[parts.length - 2].equalsIgnoreCase("-Path")) {
            return suggestPaths(lastPart);
        }

        return new ArrayList<>();
    }

    /**
     * Пропонує команди на основі введеного тексту
     * @param prefix префікс для пошуку
     * @return список команд
     */
    private List<String> suggestCommands(String prefix) {
        String lowerPrefix = prefix.toLowerCase();

        return lexer.getCommands().stream()
                .filter(cmd -> cmd.toLowerCase().startsWith(lowerPrefix))
                .sorted()
                .limit(10)
                .collect(Collectors.toList());
    }

    /**
     * Пропонує параметри для команди
     * @param command команда
     * @param prefix префікс параметра
     * @return список параметрів
     */
    private List<String> suggestParameters(String command, String prefix) {
        List<String> params = commandParameters.get(command);

        if (params == null) {
            params = commandParameters.get(command.toLowerCase());
        }

        if (params == null) {
            return new ArrayList<>();
        }

        String lowerPrefix = prefix.toLowerCase();

        return params.stream()
                .filter(param -> param.toLowerCase().startsWith(lowerPrefix))
                .sorted()
                .collect(Collectors.toList());
    }

    /**
     * Пропонує шляхи файлової системи
     * @param prefix префікс шляху
     * @return список шляхів
     */
    private List<String> suggestPaths(String prefix) {
        List<String> suggestions = new ArrayList<>();

        // Базові шляхи Windows
        if (prefix.isEmpty() || "C".toLowerCase().startsWith(prefix.toLowerCase())) {
            suggestions.add("C:\\");
        }
        if (prefix.isEmpty() || "D".toLowerCase().startsWith(prefix.toLowerCase())) {
            suggestions.add("D:\\");
        }

        // Загальні папки
        if (prefix.isEmpty() || prefix.startsWith("C:") || prefix.startsWith("c:")) {
            suggestions.add("C:\\Users\\");
            suggestions.add("C:\\Windows\\");
            suggestions.add("C:\\Program Files\\");
        }

        return suggestions;
    }

    /**
     * Знаходить найкращу пропозицію для автодоповнення
     * @param input поточний текст
     * @return текст для доповнення або null
     */
    public String getAutoComplete(String input) {
        List<String> suggestions = getSuggestions(input);

        if (suggestions.isEmpty()) {
            return null;
        }

        // Повертаємо першу пропозицію
        String suggestion = suggestions.get(0);

        // Витягуємо останнє слово з вводу
        String[] parts = input.trim().split("\\s+");
        String lastPart = parts[parts.length - 1];

        // Якщо пропозиція починається з останнього слова
        if (suggestion.toLowerCase().startsWith(lastPart.toLowerCase())) {
            // Повертаємо тільки частину, яку треба додати
            return suggestion.substring(lastPart.length());
        }

        return null;
    }

    /**
     * Перевіряє, чи є команда невідомою
     * @param command команда для перевірки
     * @return true якщо команда невідома
     */
    public boolean isUnknownCommand(String command) {
        if (command == null || command.trim().isEmpty()) {
            return false;
        }

        String cmd = command.trim().split("\\s+")[0];

        // Перевіряємо, чи це відома команда PowerShell
        if (lexer.isCommand(cmd)) {
            return false;
        }

        // Перевіряємо, чи це виконуваний файл
        if (cmd.endsWith(".exe") || cmd.endsWith(".bat") ||
                cmd.endsWith(".ps1") || cmd.endsWith(".cmd")) {
            return false;
        }

        // Перевіряємо, чи це шлях
        if (cmd.contains("\\") || cmd.contains("/") || cmd.contains(":")) {
            return false;
        }

        return true;
    }

    /**
     * Отримує опис команди
     * @param command назва команди
     * @return опис команди
     */
    public String getCommandDescription(String command) {
        // Базові описи команд (реалізовано вручну)
        Map<String, String> descriptions = new HashMap<>();
        descriptions.put("Get-ChildItem", "Отримує елементи в одному або кількох розташуваннях");
        descriptions.put("Set-Location", "Встановлює поточне робоче розташування");
        descriptions.put("Get-Content", "Отримує вміст елемента");
        descriptions.put("Get-Process", "Отримує процеси на локальному або віддаленому комп'ютері");
        descriptions.put("ls", "Псевдонім для Get-ChildItem");
        descriptions.put("dir", "Псевдонім для Get-ChildItem");
        descriptions.put("cd", "Псевдонім для Set-Location");
        descriptions.put("cat", "Псевдонім для Get-Content");

        return descriptions.getOrDefault(command, "Команда PowerShell");
    }
}