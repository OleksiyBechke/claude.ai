package org.kpi.model;

import java.awt.Color;
import java.awt.Font;
import java.io.*;
import java.util.Properties;

/**
 * Клас конфігурації терміналу
 * Патерн: Singleton - єдиний екземпляр конфігурації
 * Зберігає налаштування кольорів, шрифтів та інших параметрів
 */
public class Configuration {

    private static Configuration instance;

    // Кольори
    private Color backgroundColor;
    private Color foregroundColor;
    private Color selectionColor;
    private Color caretColor;

    // Шрифт
    private String fontName;
    private int fontSize;

    // Розміри вікна
    private int windowWidth;
    private int windowHeight;

    // Інші налаштування
    private boolean syntaxHighlightingEnabled;
    private boolean intelliSenseEnabled;
    private String workingDirectory;

    // Файл конфігурації
    private static final String CONFIG_FILE = "terminal_config.properties";

    /**
     * Приватний конструктор (Singleton)
     */
    private Configuration() {
        setDefaultValues();
        loadConfiguration();
    }

    /**
     * Отримати екземпляр конфігурації (Singleton)
     * @return екземпляр Configuration
     */
    public static Configuration getInstance() {
        if (instance == null) {
            synchronized (Configuration.class) {
                if (instance == null) {
                    instance = new Configuration();
                }
            }
        }
        return instance;
    }

    /**
     * Встановлює значення за замовчуванням
     */
    private void setDefaultValues() {
        // Кольори за замовчуванням (темна тема)
        backgroundColor = new Color(30, 30, 30);
        foregroundColor = new Color(212, 212, 212);
        selectionColor = new Color(0, 120, 215);
        caretColor = new Color(255, 255, 255);

        // Шрифт
        fontName = "Consolas";
        fontSize = 14;

        // Розміри вікна
        windowWidth = 1000;
        windowHeight = 600;

        // Налаштування
        syntaxHighlightingEnabled = true;
        intelliSenseEnabled = true;
        workingDirectory = System.getProperty("user.home");
    }

    /**
     * Завантажує конфігурацію з файлу
     */
    public void loadConfiguration() {
        Properties props = new Properties();

        try (FileInputStream fis = new FileInputStream(CONFIG_FILE)) {
            props.load(fis);

            // Завантаження кольорів
            backgroundColor = parseColor(props.getProperty("backgroundColor"), backgroundColor);
            foregroundColor = parseColor(props.getProperty("foregroundColor"), foregroundColor);
            selectionColor = parseColor(props.getProperty("selectionColor"), selectionColor);
            caretColor = parseColor(props.getProperty("caretColor"), caretColor);

            // Завантаження шрифту
            fontName = props.getProperty("fontName", fontName);
            fontSize = Integer.parseInt(props.getProperty("fontSize", String.valueOf(fontSize)));

            // Завантаження розмірів
            windowWidth = Integer.parseInt(props.getProperty("windowWidth", String.valueOf(windowWidth)));
            windowHeight = Integer.parseInt(props.getProperty("windowHeight", String.valueOf(windowHeight)));

            // Завантаження налаштувань
            syntaxHighlightingEnabled = Boolean.parseBoolean(
                    props.getProperty("syntaxHighlighting", "true"));
            intelliSenseEnabled = Boolean.parseBoolean(
                    props.getProperty("intelliSense", "true"));
            workingDirectory = props.getProperty("workingDirectory", workingDirectory);

        } catch (IOException e) {
            // Якщо файл не існує, використовуємо значення за замовчуванням
            System.out.println("Конфігураційний файл не знайдено. Використовуються налаштування за замовчуванням.");
        }
    }

    /**
     * Зберігає конфігурацію у файл
     */
    public void saveConfiguration() {
        Properties props = new Properties();

        // Збереження кольорів
        props.setProperty("backgroundColor", colorToString(backgroundColor));
        props.setProperty("foregroundColor", colorToString(foregroundColor));
        props.setProperty("selectionColor", colorToString(selectionColor));
        props.setProperty("caretColor", colorToString(caretColor));

        // Збереження шрифту
        props.setProperty("fontName", fontName);
        props.setProperty("fontSize", String.valueOf(fontSize));

        // Збереження розмірів
        props.setProperty("windowWidth", String.valueOf(windowWidth));
        props.setProperty("windowHeight", String.valueOf(windowHeight));

        // Збереження налаштувань
        props.setProperty("syntaxHighlighting", String.valueOf(syntaxHighlightingEnabled));
        props.setProperty("intelliSense", String.valueOf(intelliSenseEnabled));
        props.setProperty("workingDirectory", workingDirectory);

        try (FileOutputStream fos = new FileOutputStream(CONFIG_FILE)) {
            props.store(fos, "PowerShell Terminal Configuration");
            System.out.println("Конфігурацію збережено.");
        } catch (IOException e) {
            System.err.println("Помилка збереження конфігурації: " + e.getMessage());
        }
    }

    /**
     * Парсить колір з рядка формату "R,G,B"
     */
    private Color parseColor(String colorStr, Color defaultColor) {
        if (colorStr == null) {
            return defaultColor;
        }

        try {
            String[] parts = colorStr.split(",");
            if (parts.length == 3) {
                int r = Integer.parseInt(parts[0].trim());
                int g = Integer.parseInt(parts[1].trim());
                int b = Integer.parseInt(parts[2].trim());
                return new Color(r, g, b);
            }
        } catch (Exception e) {
            // Повертаємо колір за замовчуванням при помилці
        }

        return defaultColor;
    }

    /**
     * Конвертує колір в рядок формату "R,G,B"
     */
    private String colorToString(Color color) {
        return color.getRed() + "," + color.getGreen() + "," + color.getBlue();
    }

    // Getters and Setters

    public Color getBackgroundColor() {
        return backgroundColor;
    }

    public void setBackgroundColor(Color backgroundColor) {
        this.backgroundColor = backgroundColor;
    }

    public Color getForegroundColor() {
        return foregroundColor;
    }

    public void setForegroundColor(Color foregroundColor) {
        this.foregroundColor = foregroundColor;
    }

    public Color getSelectionColor() {
        return selectionColor;
    }

    public void setSelectionColor(Color selectionColor) {
        this.selectionColor = selectionColor;
    }

    public Color getCaretColor() {
        return caretColor;
    }

    public void setCaretColor(Color caretColor) {
        this.caretColor = caretColor;
    }

    public Font getFont() {
        return new Font(fontName, Font.PLAIN, fontSize);
    }

    public String getFontName() {
        return fontName;
    }

    public void setFontName(String fontName) {
        this.fontName = fontName;
    }

    public int getFontSize() {
        return fontSize;
    }

    public void setFontSize(int fontSize) {
        this.fontSize = fontSize;
    }

    public int getWindowWidth() {
        return windowWidth;
    }

    public void setWindowWidth(int windowWidth) {
        this.windowWidth = windowWidth;
    }

    public int getWindowHeight() {
        return windowHeight;
    }

    public void setWindowHeight(int windowHeight) {
        this.windowHeight = windowHeight;
    }

    public boolean isSyntaxHighlightingEnabled() {
        return syntaxHighlightingEnabled;
    }

    public void setSyntaxHighlightingEnabled(boolean syntaxHighlightingEnabled) {
        this.syntaxHighlightingEnabled = syntaxHighlightingEnabled;
    }

    public boolean isIntelliSenseEnabled() {
        return intelliSenseEnabled;
    }

    public void setIntelliSenseEnabled(boolean intelliSenseEnabled) {
        this.intelliSenseEnabled = intelliSenseEnabled;
    }

    public String getWorkingDirectory() {
        return workingDirectory;
    }

    public void setWorkingDirectory(String workingDirectory) {
        this.workingDirectory = workingDirectory;
    }
}