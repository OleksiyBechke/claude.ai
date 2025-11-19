package org.kpi;

import org.kpi.view.MainWindow;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Головний клас програми PowerShell Terminal
 * Точка входу в застосунок
 */
public class Main {
    public static void main(String[] args) {
        // Встановлення системного Look and Feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Запуск GUI в Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            MainWindow mainWindow = new MainWindow();
            mainWindow.setVisible(true);
        });
    }
}