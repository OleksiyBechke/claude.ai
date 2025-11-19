package org.kpi.syntax;

import java.util.*;
import java.util.regex.*;

/**
 * Лексичний аналізатор для PowerShell команд
 * Розбиває текст на токени для подальшого підсвічування
 * Патерн: Strategy - різні стратегії токенізації
 */
public class PowerShellLexer {

    // PowerShell команди (cmdlets)
    private static final Set<String> COMMANDS = new HashSet<>(Arrays.asList(
            "Get-ChildItem", "Set-Location", "Get-Content", "Set-Content",
            "Get-Process", "Stop-Process", "Start-Process", "Get-Service",
            "Start-Service", "Stop-Service", "Get-Item", "Copy-Item",
            "Move-Item", "Remove-Item", "New-Item", "Get-Location",
            "Write-Output", "Write-Host", "Clear-Host", "Get-Help",
            "Get-Command", "Get-Member", "Select-Object", "Where-Object",
            "ForEach-Object", "Sort-Object", "Measure-Object", "Group-Object",
            "cd", "ls", "dir", "pwd", "cat", "cp", "mv", "rm", "mkdir",
            "echo", "cls", "clear", "help", "man"
    ));

    // PowerShell ключові слова
    private static final Set<String> KEYWORDS = new HashSet<>(Arrays.asList(
            "if", "else", "elseif", "switch", "while", "for", "foreach",
            "do", "until", "break", "continue", "return", "function",
            "param", "begin", "process", "end", "try", "catch", "finally",
            "throw", "trap", "filter", "in", "class", "enum"
    ));

    /**
     * Внутрішній клас для представлення токена
     */
    public static class Token {
        public final TokenType type;
        public final String value;
        public final int start;
        public final int end;

        public Token(TokenType type, String value, int start, int end) {
            this.type = type;
            this.value = value;
            this.start = start;
            this.end = end;
        }
    }

    /**
     * Токенізує PowerShell команду
     * @param text текст для аналізу
     * @return список токенів
     */
    public List<Token> tokenize(String text) {
        List<Token> tokens = new ArrayList<>();
        int pos = 0;
        int len = text.length();

        while (pos < len) {
            char ch = text.charAt(pos);

            // Пропуск пробілів
            if (Character.isWhitespace(ch)) {
                pos++;
                continue;
            }

            // Коментарі
            if (ch == '#') {
                int start = pos;
                while (pos < len && text.charAt(pos) != '\n') {
                    pos++;
                }
                tokens.add(new Token(TokenType.COMMENT,
                        text.substring(start, pos), start, pos));
                continue;
            }

            // Рядки в подвійних лапках
            if (ch == '"') {
                int start = pos;
                pos++;
                while (pos < len && text.charAt(pos) != '"') {
                    if (text.charAt(pos) == '\\') pos++;
                    pos++;
                }
                if (pos < len) pos++; // закриваюча лапка
                tokens.add(new Token(TokenType.STRING,
                        text.substring(start, pos), start, pos));
                continue;
            }

            // Рядки в одинарних лапках
            if (ch == '\'') {
                int start = pos;
                pos++;
                while (pos < len && text.charAt(pos) != '\'') {
                    if (text.charAt(pos) == '\\') pos++;
                    pos++;
                }
                if (pos < len) pos++;
                tokens.add(new Token(TokenType.STRING,
                        text.substring(start, pos), start, pos));
                continue;
            }

            // Змінні $variable
            if (ch == '$') {
                int start = pos;
                pos++;
                while (pos < len && (Character.isLetterOrDigit(text.charAt(pos))
                        || text.charAt(pos) == '_')) {
                    pos++;
                }
                tokens.add(new Token(TokenType.VARIABLE,
                        text.substring(start, pos), start, pos));
                continue;
            }

            // Параметри -Name
            if (ch == '-' && pos + 1 < len && Character.isLetter(text.charAt(pos + 1))) {
                int start = pos;
                pos++;
                while (pos < len && (Character.isLetterOrDigit(text.charAt(pos))
                        || text.charAt(pos) == '_')) {
                    pos++;
                }
                tokens.add(new Token(TokenType.PARAMETER,
                        text.substring(start, pos), start, pos));
                continue;
            }

            // Числа
            if (Character.isDigit(ch)) {
                int start = pos;
                while (pos < len && (Character.isDigit(text.charAt(pos))
                        || text.charAt(pos) == '.')) {
                    pos++;
                }
                tokens.add(new Token(TokenType.NUMBER,
                        text.substring(start, pos), start, pos));
                continue;
            }

            // Оператори та спеціальні символи
            if (ch == '|' || ch == '>' || ch == '<' || ch == '&' ||
                    ch == ';' || ch == '=' || ch == '+' || ch == '*') {
                tokens.add(new Token(TokenType.OPERATOR,
                        String.valueOf(ch), pos, pos + 1));
                pos++;
                continue;
            }

            // Слова (команди, ключові слова, шляхи)
            if (Character.isLetterOrDigit(ch) || ch == '.' || ch == '\\' || ch == '/') {
                int start = pos;
                while (pos < len) {
                    char c = text.charAt(pos);
                    if (Character.isWhitespace(c) || c == '|' || c == '>' ||
                            c == '<' || c == ';' || c == '&') {
                        break;
                    }
                    pos++;
                }

                String word = text.substring(start, pos);
                TokenType type = determineWordType(word);
                tokens.add(new Token(type, word, start, pos));
                continue;
            }

            // Інші символи
            tokens.add(new Token(TokenType.DEFAULT,
                    String.valueOf(ch), pos, pos + 1));
            pos++;
        }

        return tokens;
    }

    /**
     * Визначає тип слова (команда, ключове слово, шлях тощо)
     */
    private TokenType determineWordType(String word) {
        String lower = word.toLowerCase();

        // Перевірка на команду
        if (COMMANDS.contains(word) || COMMANDS.contains(lower)) {
            return TokenType.COMMAND;
        }

        // Перевірка на ключове слово
        if (KEYWORDS.contains(lower)) {
            return TokenType.KEYWORD;
        }

        // Перевірка на шлях Windows
        if (word.contains(":\\") || word.contains("\\") ||
                (word.contains("/") && word.length() > 2)) {
            return TokenType.PATH;
        }

        // Перевірка на команду з розширенням .exe, .bat, .ps1
        if (word.endsWith(".exe") || word.endsWith(".bat") ||
                word.endsWith(".ps1") || word.endsWith(".cmd")) {
            return TokenType.COMMAND;
        }

        return TokenType.DEFAULT;
    }

    /**
     * Перевіряє, чи є слово командою PowerShell
     */
    public boolean isCommand(String word) {
        return COMMANDS.contains(word) || COMMANDS.contains(word.toLowerCase());
    }

    /**
     * Отримує список всіх відомих команд
     */
    public Set<String> getCommands() {
        return new HashSet<>(COMMANDS);
    }

    /**
     * Отримує список всіх ключових слів
     */
    public Set<String> getKeywords() {
        return new HashSet<>(KEYWORDS);
    }
}