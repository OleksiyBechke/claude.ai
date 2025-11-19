package org.kpi.view;

import org.kpi.model.Configuration;
import org.kpi.model.TerminalSession;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Головне вікно програми PowerShell Terminal
 * Патерн: Composite - управління множинними терміналами
 * Патерн: Factory - створення нових вкладок терміналу
 */
public class MainWindow extends JFrame {

    private final Configuration config;
    private final JTabbedPane tabbedPane;
    private final List<TerminalPanel> terminals;
    private JSplitPane splitPane;
    private boolean isSplitMode;

    /**
     * Конструктор
     */
    public MainWindow() {
        this.config = Configuration.getInstance();
        this.tabbedPane = new JTabbedPane();
        this.terminals = new ArrayList<>();
        this.isSplitMode = false;

        initializeWindow();
        setupMenuBar();
        setupTabbedPane();
        createNewTerminal();

        setupWindowListeners();
    }

    /**
     * Ініціалізація вікна
     */
    private void initializeWindow() {
        setTitle("PowerShell Terminal");
        setSize(config.getWindowWidth(), config.getWindowHeight());
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);

        // Встановлення іконки (якщо є)
        try {
            // Можна додати іконку
        } catch (Exception e) {
            // Ігноруємо
        }
    }

    /**
     * Налаштування меню
     */
    private void setupMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // Меню "Файл"
        JMenu fileMenu = new JMenu("Файл");

        JMenuItem newTabItem = new JMenuItem("Нова вкладка");
        newTabItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_T,
                InputEvent.CTRL_DOWN_MASK));
        newTabItem.addActionListener(e -> createNewTerminal());
        fileMenu.add(newTabItem);

        JMenuItem closeTabItem = new JMenuItem("Закрити вкладку");
        closeTabItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_W,
                InputEvent.CTRL_DOWN_MASK));
        closeTabItem.addActionListener(e -> closeCurrentTab());
        fileMenu.add(closeTabItem);

        fileMenu.addSeparator();

        JMenuItem settingsItem = new JMenuItem("Налаштування");
        settingsItem.addActionListener(e -> openSettings());
        fileMenu.add(settingsItem);

        fileMenu.addSeparator();

        JMenuItem exitItem = new JMenuItem("Вихід");
        exitItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q,
                InputEvent.CTRL_DOWN_MASK));
        exitItem.addActionListener(e -> exitApplication());
        fileMenu.add(exitItem);

        // Меню "Вигляд"
        JMenu viewMenu = new JMenu("Вигляд");

        JMenuItem splitHorizontalItem = new JMenuItem("Розділити горизонтально");
        splitHorizontalItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_H,
                InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK));
        splitHorizontalItem.addActionListener(e -> splitHorizontal());
        viewMenu.add(splitHorizontalItem);

        JMenuItem splitVerticalItem = new JMenuItem("Розділити вертикально");
        splitVerticalItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_V,
                InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK));
        splitVerticalItem.addActionListener(e -> splitVertical());
        viewMenu.add(splitVerticalItem);

        JMenuItem unsplitItem = new JMenuItem("Скасувати розділення");
        unsplitItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_U,
                InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK));
        unsplitItem.addActionListener(e -> unsplit());
        viewMenu.add(unsplitItem);

        viewMenu.addSeparator();

        JCheckBoxMenuItem syntaxItem = new JCheckBoxMenuItem("Підсвічування синтаксису");
        syntaxItem.setSelected(config.isSyntaxHighlightingEnabled());
        syntaxItem.addActionListener(e -> {
            config.setSyntaxHighlightingEnabled(syntaxItem.isSelected());
            updateAllTerminals();
        });
        viewMenu.add(syntaxItem);

        JCheckBoxMenuItem intelliSenseItem = new JCheckBoxMenuItem("IntelliSense");
        intelliSenseItem.setSelected(config.isIntelliSenseEnabled());
        intelliSenseItem.addActionListener(e -> {
            config.setIntelliSenseEnabled(intelliSenseItem.isSelected());
            updateAllTerminals();
        });
        viewMenu.add(intelliSenseItem);

        // Меню "Довідка"
        JMenu helpMenu = new JMenu("Довідка");

        JMenuItem aboutItem = new JMenuItem("Про програму");
        aboutItem.addActionListener(e -> showAbout());
        helpMenu.add(aboutItem);

        JMenuItem helpItem = new JMenuItem("Допомога");
        helpItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0));
        helpItem.addActionListener(e -> showHelp());
        helpMenu.add(helpItem);

        // Додаємо меню до панелі
        menuBar.add(fileMenu);
        menuBar.add(viewMenu);
        menuBar.add(helpMenu);

        setJMenuBar(menuBar);
    }

    /**
     * Налаштування вкладок
     */
    private void setupTabbedPane() {
        tabbedPane.setTabPlacement(JTabbedPane.TOP);
        tabbedPane.setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);

        // Додаємо можливість закривати вкладки середньою кнопкою миші
        tabbedPane.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isMiddleMouseButton(e)) {
                    int index = tabbedPane.indexAtLocation(e.getX(), e.getY());
                    if (index >= 0) {
                        closeTab(index);
                    }
                }
            }
        });

        add(tabbedPane, BorderLayout.CENTER);
    }

    /**
     * Створює нову вкладку терміналу
     * Патерн: Factory Method
     */
    private void createNewTerminal() {
        String workingDir = config.getWorkingDirectory();
        TerminalSession session = new TerminalSession(workingDir);
        TerminalPanel terminal = new TerminalPanel(session);

        terminals.add(terminal);

        // Створюємо панель для вкладки з кнопкою закриття
        JPanel tabPanel = new JPanel(new BorderLayout());
        tabPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("Terminal " + terminals.size());
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 5));
        tabPanel.add(titleLabel, BorderLayout.CENTER);

        JButton closeButton = new JButton("×");
        closeButton.setPreferredSize(new Dimension(20, 20));
        closeButton.setMargin(new Insets(0, 0, 0, 0));
        closeButton.setFocusable(false);
        closeButton.setBorderPainted(false);
        closeButton.setContentAreaFilled(false);
        closeButton.addActionListener(e -> {
            int index = tabbedPane.indexOfTabComponent(tabPanel);
            if (index >= 0) {
                closeTab(index);
            }
        });
        tabPanel.add(closeButton, BorderLayout.EAST);

        tabbedPane.addTab(null, terminal);
        tabbedPane.setTabComponentAt(tabbedPane.getTabCount() - 1, tabPanel);
        tabbedPane.setSelectedIndex(tabbedPane.getTabCount() - 1);

        terminal.focusTerminal();
    }

    /**
     * Закриває поточну вкладку
     */
    private void closeCurrentTab() {
        int index = tabbedPane.getSelectedIndex();
        if (index >= 0) {
            closeTab(index);
        }
    }

    /**
     * Закриває вкладку за індексом
     */
    private void closeTab(int index) {
        if (terminals.size() <= 1) {
            int result = JOptionPane.showConfirmDialog(
                    this,
                    "Ви впевнені, що хочете вийти?",
                    "Закриття останньої вкладки",
                    JOptionPane.YES_NO_OPTION
            );

            if (result == JOptionPane.YES_OPTION) {
                exitApplication();
            }
            return;
        }

        TerminalPanel terminal = terminals.get(index);
        terminal.terminate();
        terminals.remove(index);
        tabbedPane.removeTabAt(index);
    }

    /**
     * Розділяє вікно горизонтально
     */
    private void splitHorizontal() {
        if (isSplitMode) {
            JOptionPane.showMessageDialog(this,
                    "Вікно вже розділено. Спочатку скасуйте розділення.",
                    "Інформація", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        createSplit(JSplitPane.HORIZONTAL_SPLIT);
    }

    /**
     * Розділяє вікно вертикально
     */
    private void splitVertical() {
        if (isSplitMode) {
            JOptionPane.showMessageDialog(this,
                    "Вікно вже розділено. Спочатку скасуйте розділення.",
                    "Інформація", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        createSplit(JSplitPane.VERTICAL_SPLIT);
    }

    /**
     * Створює розділене вікно
     */
    private void createSplit(int orientation) {
        // Створюємо нову вкладку для правої/нижньої панелі
        String workingDir = config.getWorkingDirectory();
        TerminalSession session = new TerminalSession(workingDir);
        TerminalPanel newTerminal = new TerminalPanel(session);
        terminals.add(newTerminal);

        // Отримуємо поточну панель
        Component currentComponent = tabbedPane.getSelectedComponent();

        if (currentComponent == null) {
            return;
        }

        // Створюємо split pane
        splitPane = new JSplitPane(orientation, currentComponent, newTerminal);
        splitPane.setResizeWeight(0.5);
        splitPane.setOneTouchExpandable(true);

        // Замінюємо вкладку на split pane
        int selectedIndex = tabbedPane.getSelectedIndex();
        tabbedPane.setComponentAt(selectedIndex, splitPane);

        isSplitMode = true;
        newTerminal.focusTerminal();
    }

    /**
     * Скасовує розділення
     */
    private void unsplit() {
        if (!isSplitMode || splitPane == null) {
            JOptionPane.showMessageDialog(this,
                    "Вікно не розділено.",
                    "Інформація", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // Відновлюємо ліву/верхню панель
        Component leftComponent = splitPane.getLeftComponent();
        int selectedIndex = tabbedPane.getSelectedIndex();
        tabbedPane.setComponentAt(selectedIndex, leftComponent);

        // Видаляємо праву/нижню панель
        Component rightComponent = splitPane.getRightComponent();
        if (rightComponent instanceof TerminalPanel) {
            TerminalPanel terminal = (TerminalPanel) rightComponent;
            terminal.terminate();
            terminals.remove(terminal);
        }

        splitPane = null;
        isSplitMode = false;
    }

    /**
     * Відкриває діалог налаштувань
     */
    private void openSettings() {
        SettingsDialog dialog = new SettingsDialog(this, config);
        dialog.setVisible(true);

        if (dialog.isSettingsChanged()) {
            updateAllTerminals();
            config.saveConfiguration();
        }
    }

    /**
     * Оновлює всі термінали після зміни налаштувань
     */
    private void updateAllTerminals() {
        for (TerminalPanel terminal : terminals) {
            terminal.updateConfiguration();
        }
    }

    /**
     * Показує інформацію про програму
     */
    private void showAbout() {
        String message = "PowerShell Terminal\n\n" +
                "Версія: 1.0\n\n" +
                "Розроблено як курсову роботу\n" +
                "Термінал з підсвічуванням синтаксису PowerShell,\n" +
                "IntelliSense та підтримкою вкладок.\n\n" +
                "Використані патерни проєктування:\n" +
                "• Singleton (Configuration)\n" +
                "• Factory (створення терміналів)\n" +
                "• Command (виконання команд)\n" +
                "• Strategy (підсвічування синтаксису)\n" +
                "• Observer (оновлення UI)\n" +
                "• Facade (IntelliSense)\n" +
                "• MVC (архітектура)\n\n" +
                "© 2024";

        JOptionPane.showMessageDialog(this, message,
                "Про програму", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Показує довідку
     */
    private void showHelp() {
        String helpText = "Гарячі клавіші:\n\n" +
                "Ctrl+T - Нова вкладка\n" +
                "Ctrl+W - Закрити вкладку\n" +
                "Ctrl+Q - Вихід\n\n" +
                "Ctrl+Shift+H - Розділити горизонтально\n" +
                "Ctrl+Shift+V - Розділити вертикально\n" +
                "Ctrl+Shift+U - Скасувати розділення\n\n" +
                "Ctrl+L - Очистити екран\n" +
                "Ctrl+C - Перервати команду\n\n" +
                "Стрілки вгору/вниз - Навігація історією\n" +
                "Tab - Автодоповнення (коли відкрито IntelliSense)\n" +
                "Esc - Закрити IntelliSense\n\n" +
                "Функції:\n" +
                "• Підсвічування синтаксису PowerShell\n" +
                "• IntelliSense для команд та параметрів\n" +
                "• Історія команд\n" +
                "• Підтримка вкладок\n" +
                "• Розділення вікна\n" +
                "• Налаштування кольорів та шрифтів\n" +
                "• Виконання PowerShell команд\n" +
                "• Попередження про невідомі команди";

        JTextArea textArea = new JTextArea(helpText);
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        textArea.setBackground(getBackground());

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(500, 400));

        JOptionPane.showMessageDialog(this, scrollPane,
                "Довідка", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Налаштування слухачів вікна
     */
    private void setupWindowListeners() {
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                exitApplication();
            }
        });

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                config.setWindowWidth(getWidth());
                config.setWindowHeight(getHeight());
            }
        });
    }

    /**
     * Вихід з програми
     */
    private void exitApplication() {
        int result = JOptionPane.showConfirmDialog(
                this,
                "Ви впевнені, що хочете вийти?",
                "Підтвердження виходу",
                JOptionPane.YES_NO_OPTION
        );

        if (result == JOptionPane.YES_OPTION) {
            // Закриваємо всі сесії
            for (TerminalPanel terminal : terminals) {
                terminal.terminate();
            }

            // Зберігаємо конфігурацію
            config.saveConfiguration();

            // Виходимо
            System.exit(0);
        }
    }

    /**
     * Отримує список всіх терміналів
     */
    public List<TerminalPanel> getTerminals() {
        return new ArrayList<>(terminals);
    }

    /**
     * Отримує поточний активний термінал
     */
    public TerminalPanel getCurrentTerminal() {
        Component comp = tabbedPane.getSelectedComponent();

        if (comp instanceof TerminalPanel) {
            return (TerminalPanel) comp;
        } else if (comp instanceof JSplitPane) {
            JSplitPane split = (JSplitPane) comp;
            Component left = split.getLeftComponent();
            if (left instanceof TerminalPanel) {
                return (TerminalPanel) left;
            }
        }

        return null;
    }
}