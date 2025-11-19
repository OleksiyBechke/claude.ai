package org.kpi.intellisense;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * Спливаюче вікно для відображення пропозицій автодоповнення
 * Власна реалізація UI компонента без використання сторонніх бібліотек
 */
public class AutoCompletePopup extends JWindow {

    private final JList<String> suggestionList;
    private final DefaultListModel<String> listModel;
    private final JComponent parent;
    private CompletionListener completionListener;

    /**
     * Інтерфейс для обробки вибору пропозиції
     */
    public interface CompletionListener {
        void onComplete(String completion);
    }

    /**
     * Конструктор
     * @param parent батьківський компонент
     */
    public AutoCompletePopup(JComponent parent) {
        this.parent = parent;
        this.listModel = new DefaultListModel<>();
        this.suggestionList = new JList<>(listModel);

        initializeUI();
        setupListeners();
    }

    /**
     * Ініціалізація UI
     */
    private void initializeUI() {
        // Налаштування списку
        suggestionList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        suggestionList.setFont(new Font("Consolas", Font.PLAIN, 13));
        suggestionList.setBackground(new Color(30, 30, 30));
        suggestionList.setForeground(new Color(220, 220, 220));
        suggestionList.setBorder(BorderFactory.createLineBorder(new Color(70, 70, 70), 1));

        // Встановлення рендерера для кращого вигляду
        suggestionList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                Component c = super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);

                if (isSelected) {
                    setBackground(new Color(0, 120, 215));
                    setForeground(Color.WHITE);
                } else {
                    setBackground(new Color(30, 30, 30));
                    setForeground(new Color(220, 220, 220));
                }

                setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
                return c;
            }
        });

        // Додаємо список уScrollPane
        JScrollPane scrollPane = new JScrollPane(suggestionList);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        // Налаштування вікна
        setContentPane(scrollPane);
        setFocusable(false);
        setAlwaysOnTop(true);
    }

    /**
     * Налаштування слухачів подій
     */
    private void setupListeners() {
        // Вибір елемента мишкою
        suggestionList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 1) {
                    selectCurrentSuggestion();
                }
            }
        });

        // Навігація клавіатурою
        suggestionList.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_ENTER:
                        selectCurrentSuggestion();
                        break;
                    case KeyEvent.VK_ESCAPE:
                        hidePopup();
                        break;
                }
            }
        });
    }

    /**
     * Показує popup з пропозиціями
     * @param suggestions список пропозицій
     * @param x координата X
     * @param y координата Y
     */
    public void showSuggestions(List<String> suggestions, int x, int y) {
        if (suggestions == null || suggestions.isEmpty()) {
            hidePopup();
            return;
        }

        // Оновлюємо список пропозицій
        listModel.clear();
        suggestions.forEach(listModel::addElement);

        // Вибираємо перший елемент
        suggestionList.setSelectedIndex(0);

        // Обчислюємо розмір popup
        int itemCount = Math.min(suggestions.size(), 8);
        int itemHeight = 25;
        int width = 300;
        int height = itemCount * itemHeight;

        setSize(width, height);

        // Позиціонуємо popup відносно батьківського компонента
        Point parentLocation = parent.getLocationOnScreen();
        setLocation(parentLocation.x + x, parentLocation.y + y);

        setVisible(true);
    }

    /**
     *Ховає popup
     */
    public void hidePopup() {
        setVisible(false);
        listModel.clear();
    }

    /**
     * Вибирає поточну пропозицію
     */
    private void selectCurrentSuggestion() {
        String selected = suggestionList.getSelectedValue();
        if (selected != null && completionListener != null) {
            completionListener.onComplete(selected);
        }
        hidePopup();
    }

    /**
     * Переміщує вибір вгору
     */
    public void moveSelectionUp() {
        int index = suggestionList.getSelectedIndex();
        if (index > 0) {
            suggestionList.setSelectedIndex(index - 1);
            suggestionList.ensureIndexIsVisible(index - 1);
        }
    }

    /**
     * Переміщує вибір вниз
     */
    public void moveSelectionDown() {
        int index = suggestionList.getSelectedIndex();
        if (index < listModel.getSize() - 1) {
            suggestionList.setSelectedIndex(index + 1);
            suggestionList.ensureIndexIsVisible(index + 1);
        }
    }

    /**
     * Встановлює слухач завершення
     * @param listener слухач
     */
    public void setCompletionListener(CompletionListener listener) {
        this.completionListener = listener;
    }

    /**
     * Перевіряє, чи відображається popup
     * @return true якщо видимий
     */
    public boolean isPopupVisible() {
        return isVisible();
    }

    /**
     * Отримує поточну вибрану пропозицію
     * @return вибрана пропозиція
     */
    public String getSelectedSuggestion() {
        return suggestionList.getSelectedValue();
    }
}