package org.kpi.view;

import org.kpi.model.Configuration;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.*;

/**
 * Діалогове вікно налаштувань терміналу
 * Дозволяє налаштувати кольори, шрифти та інші параметри
 */
public class SettingsDialog extends JDialog {

    private final Configuration config;
    private boolean settingsChanged;

    // Компоненти UI
    private JButton bgColorButton;
    private JButton fgColorButton;
    private JButton selectionColorButton;
    private JButton caretColorButton;

    private JComboBox<String> fontNameCombo;
    private JSpinner fontSizeSpinner;

    private JTextField workingDirField;
    private JCheckBox syntaxHighlightCheck;
    private JCheckBox intelliSenseCheck;

    // Тимчасові кольори
    private Color tempBgColor;
    private Color tempFgColor;
    private Color tempSelColor;
    private Color tempCaretColor;

    /**
     * Конструктор
     */
    public SettingsDialog(JFrame parent, Configuration config) {
        super(parent, "Налаштування", true);
        this.config = config;
        this.settingsChanged = false;

        // Ініціалізуємо тимчасові кольори
        tempBgColor = config.getBackgroundColor();
        tempFgColor = config.getForegroundColor();
        tempSelColor = config.getSelectionColor();
        tempCaretColor = config.getCaretColor();

        initializeUI();
        loadCurrentSettings();

        setSize(500, 600);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    /**
     * Ініціалізація UI
     */
    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));

        // Головна панель з налаштуваннями
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Панель кольорів
        mainPanel.add(createColorPanel());
        mainPanel.add(Box.createVerticalStrut(10));

        // Панель шрифтів
        mainPanel.add(createFontPanel());
        mainPanel.add(Box.createVerticalStrut(10));

        // Панель загальних налаштувань
        mainPanel.add(createGeneralPanel());

        // Scroll pane
        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        add(scrollPane, BorderLayout.CENTER);

        // Панель кнопок
        add(createButtonPanel(), BorderLayout.SOUTH);
    }

    /**
     * Створює панель налаштування кольорів
     */
    private JPanel createColorPanel() {
        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        panel.setBorder(new TitledBorder("Кольори"));

        // Колір фону
        panel.add(new JLabel("Колір фону:"));
        bgColorButton = createColorButton(tempBgColor);
        bgColorButton.addActionListener(e -> {
            Color newColor = JColorChooser.showDialog(this,
                    "Виберіть колір фону", tempBgColor);
            if (newColor != null) {
                tempBgColor = newColor;
                updateButtonColor(bgColorButton, newColor);
            }
        });
        panel.add(bgColorButton);

        // Колір тексту
        panel.add(new JLabel("Колір тексту:"));
        fgColorButton = createColorButton(tempFgColor);
        fgColorButton.addActionListener(e -> {
            Color newColor = JColorChooser.showDialog(this,
                    "Виберіть колір тексту", tempFgColor);
            if (newColor != null) {
                tempFgColor = newColor;
                updateButtonColor(fgColorButton, newColor);
            }
        });
        panel.add(fgColorButton);

        // Колір виділення
        panel.add(new JLabel("Колір виділення:"));
        selectionColorButton = createColorButton(tempSelColor);
        selectionColorButton.addActionListener(e -> {
            Color newColor = JColorChooser.showDialog(this,
                    "Виберіть колір виділення", tempSelColor);
            if (newColor != null) {
                tempSelColor = newColor;
                updateButtonColor(selectionColorButton, newColor);
            }
        });
        panel.add(selectionColorButton);

        // Колір курсора
        panel.add(new JLabel("Колір курсора:"));
        caretColorButton = createColorButton(tempCaretColor);
        caretColorButton.addActionListener(e -> {
            Color newColor = JColorChooser.showDialog(this,
                    "Виберіть колір курсора", tempCaretColor);
            if (newColor != null) {
                tempCaretColor = newColor;
                updateButtonColor(caretColorButton, newColor);
            }
        });
        panel.add(caretColorButton);

        return panel;
    }

    /**
     * Створює кнопку вибору кольору
     */
    private JButton createColorButton(Color color) {
        JButton button = new JButton("    ");
        button.setPreferredSize(new Dimension(100, 30));
        updateButtonColor(button, color);
        return button;
    }

    /**
     * Оновлює колір кнопки
     */
    private void updateButtonColor(JButton button, Color color) {
        button.setBackground(color);
        button.setOpaque(true);
        button.setBorderPainted(true);
    }

    /**
     * Створює панель налаштування шрифтів
     */
    private JPanel createFontPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 10, 10));
        panel.setBorder(new TitledBorder("Шрифт"));

        // Назва шрифту
        panel.add(new JLabel("Шрифт:"));
        String[] fonts = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getAvailableFontFamilyNames();
        fontNameCombo = new JComboBox<>(fonts);
        fontNameCombo.setSelectedItem(config.getFontName());
        panel.add(fontNameCombo);

        // Розмір шрифту
        panel.add(new JLabel("Розмір:"));
        SpinnerNumberModel sizeModel = new SpinnerNumberModel(
                config.getFontSize(), 8, 72, 1);
        fontSizeSpinner = new JSpinner(sizeModel);
        panel.add(fontSizeSpinner);

        return panel;
    }

    /**
     * Створює панель загальних налаштувань
     */
    private JPanel createGeneralPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new TitledBorder("Загальні"));

        // Робоча директорія
        JPanel dirPanel = new JPanel(new BorderLayout(5, 5));
        dirPanel.add(new JLabel("Робоча директорія:"), BorderLayout.NORTH);

        JPanel dirInputPanel = new JPanel(new BorderLayout(5, 0));
        workingDirField = new JTextField(config.getWorkingDirectory());
        dirInputPanel.add(workingDirField, BorderLayout.CENTER);

        JButton browseButton = new JButton("Огляд...");
        browseButton.addActionListener(e -> browseDirectory());
        dirInputPanel.add(browseButton, BorderLayout.EAST);

        dirPanel.add(dirInputPanel, BorderLayout.CENTER);
        panel.add(dirPanel);

        panel.add(Box.createVerticalStrut(10));

        // Чекбокси
        syntaxHighlightCheck = new JCheckBox("Підсвічування синтаксису",
                config.isSyntaxHighlightingEnabled());
        panel.add(syntaxHighlightCheck);

        intelliSenseCheck = new JCheckBox("IntelliSense",
                config.isIntelliSenseEnabled());
        panel.add(intelliSenseCheck);

        return panel;
    }

    /**
     * Огляд директорії
     */
    private void browseDirectory() {
        JFileChooser chooser = new JFileChooser(workingDirField.getText());
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);

        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            workingDirField.setText(chooser.getSelectedFile().getAbsolutePath());
        }
    }

    /**
     * Створює панель кнопок
     */
    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton okButton = new JButton("OK");
        okButton.addActionListener(e -> saveSettings());
        panel.add(okButton);

        JButton cancelButton = new JButton("Скасувати");
        cancelButton.addActionListener(e -> dispose());
        panel.add(cancelButton);

        JButton applyButton = new JButton("Застосувати");
        applyButton.addActionListener(e -> applySettings());
        panel.add(applyButton);

        JButton resetButton = new JButton("За замовчуванням");
        resetButton.addActionListener(e -> resetToDefaults());
        panel.add(resetButton);

        return panel;
    }

    /**
     * Завантажує поточні налаштування
     */
    private void loadCurrentSettings() {
        updateButtonColor(bgColorButton, tempBgColor);
        updateButtonColor(fgColorButton, tempFgColor);
        updateButtonColor(selectionColorButton, tempSelColor);
        updateButtonColor(caretColorButton, tempCaretColor);

        fontNameCombo.setSelectedItem(config.getFontName());
        fontSizeSpinner.setValue(config.getFontSize());

        workingDirField.setText(config.getWorkingDirectory());
        syntaxHighlightCheck.setSelected(config.isSyntaxHighlightingEnabled());
        intelliSenseCheck.setSelected(config.isIntelliSenseEnabled());
    }

    /**
     * Застосовує налаштування
     */
    private void applySettings() {
        config.setBackgroundColor(tempBgColor);
        config.setForegroundColor(tempFgColor);
        config.setSelectionColor(tempSelColor);
        config.setCaretColor(tempCaretColor);

        config.setFontName((String) fontNameCombo.getSelectedItem());
        config.setFontSize((Integer) fontSizeSpinner.getValue());

        config.setWorkingDirectory(workingDirField.getText());
        config.setSyntaxHighlightingEnabled(syntaxHighlightCheck.isSelected());
        config.setIntelliSenseEnabled(intelliSenseCheck.isSelected());

        settingsChanged = true;
    }

    /**
     * Зберігає налаштування та закриває діалог
     */
    private void saveSettings() {
        applySettings();
        dispose();
    }

    /**
     * Скидає налаштування до значень за замовчуванням
     */
    private void resetToDefaults() {
        int result = JOptionPane.showConfirmDialog(this,
                "Скинути всі налаштування до значень за замовчуванням?",
                "Підтвердження",
                JOptionPane.YES_NO_OPTION);

        if (result == JOptionPane.YES_OPTION) {
            Configuration tempConfig = Configuration.getInstance();

            tempBgColor = new Color(30, 30, 30);
            tempFgColor = new Color(212, 212, 212);
            tempSelColor = new Color(0, 120, 215);
            tempCaretColor = Color.WHITE;

            fontNameCombo.setSelectedItem("Consolas");
            fontSizeSpinner.setValue(14);

            workingDirField.setText(System.getProperty("user.home"));
            syntaxHighlightCheck.setSelected(true);
            intelliSenseCheck.setSelected(true);

            updateButtonColor(bgColorButton, tempBgColor);
            updateButtonColor(fgColorButton, tempFgColor);
            updateButtonColor(selectionColorButton, tempSelColor);
            updateButtonColor(caretColorButton, tempCaretColor);
        }
    }

    /**
     * Перевіряє, чи були змінені налаштування
     */
    public boolean isSettingsChanged() {
        return settingsChanged;
    }
}