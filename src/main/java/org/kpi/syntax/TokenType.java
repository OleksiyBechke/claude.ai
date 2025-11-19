package org.kpi.syntax;

import java.awt.Color;

/**
 * Enum для типів токенів PowerShell синтаксису
 * Використовується для підсвічування різних елементів команд
 */
public enum TokenType {
    COMMAND(new Color(0, 128, 255)),      // Команди PowerShell - синій
    PARAMETER(new Color(255, 165, 0)),    // Параметри -Name - помаранчевий
    STRING(new Color(206, 145, 120)),     // Рядки "text" - бежевий
    NUMBER(new Color(181, 206, 168)),     // Числа - світло-зелений
    VARIABLE(new Color(156, 220, 254)),   // Змінні $var - блакитний
    OPERATOR(new Color(212, 212, 212)),   // Оператори |, >, < - сірий
    COMMENT(new Color(87, 166, 74)),      // Коментарі # - зелений
    PATH(new Color(206, 145, 120)),       // Шляхи C:\ - бежевий
    KEYWORD(new Color(197, 134, 192)),    // Ключові слова if, else - фіолетовий
    DEFAULT(new Color(212, 212, 212));    // Звичайний текст - світло-сірий

    private final Color color;

    TokenType(Color color) {
        this.color = color;
    }

    public Color getColor() {
        return color;
    }
}