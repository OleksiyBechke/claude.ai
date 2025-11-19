package org.kpi.controller;

import java.io.*;
import java.util.concurrent.*;

/**
 * Виконавець PowerShell команд
 * Патерн: Command - інкапсулює виконання команд
 * Запускає PowerShell процеси та отримує результати
 */
public class CommandExecutor {

    private Process currentProcess;
    private BufferedWriter processInput;
    private ExecutorService executorService;
    private String workingDirectory;

    /**
     * Інтерфейс для отримання виводу команд
     */
    public interface OutputListener {
        void onOutput(String output);
        void onError(String error);
        void onComplete(int exitCode);
    }

    /**
     * Конструктор
     * @param workingDirectory робоча директорія
     */
    public CommandExecutor(String workingDirectory) {
        this.workingDirectory = workingDirectory;
        this.executorService = Executors.newCachedThreadPool();
    }

    /**
     * Ініціалізує PowerShell сесію
     * @param listener слухач виводу
     * @throws IOException при помилці запуску
     */
    public void initializePowerShell(OutputListener listener) throws IOException {
        // Запускаємо PowerShell в інтерактивному режимі
        ProcessBuilder pb = new ProcessBuilder(
                "powershell.exe",
                "-NoLogo",
                "-NoExit",
                "-Command", "-"
        );

        pb.directory(new File(workingDirectory));
        pb.redirectErrorStream(true);

        currentProcess = pb.start();
        processInput = new BufferedWriter(
                new OutputStreamWriter(currentProcess.getOutputStream())
        );

        // Запускаємо читання виводу в окремому потоці
        startOutputReader(currentProcess.getInputStream(), listener);
    }

    /**
     * Виконує команду в поточній PowerShell сесії
     * @param command команда для виконання
     * @param listener слухач виводу
     */
    public void executeCommand(String command, OutputListener listener) {
        if (currentProcess == null || !currentProcess.isAlive()) {
            try {
                initializePowerShell(listener);
            } catch (IOException e) {
                listener.onError("Помилка ініціалізації PowerShell: " + e.getMessage());
                return;
            }
        }

        executorService.submit(() -> {
            try {
                // Відправляємо команду в PowerShell
                processInput.write(command);
                processInput.newLine();
                processInput.flush();

                // Додаємо маркер завершення
                processInput.write("Write-Host '<<<COMMAND_COMPLETE>>>'");
                processInput.newLine();
                processInput.flush();

            } catch (IOException e) {
                listener.onError("Помилка виконання команди: " + e.getMessage());
            }
        });
    }

    /**
     * Виконує просту команду без створення сесії
     * @param command команда
     * @param listener слухач
     */
    public void executeSimpleCommand(String command, OutputListener listener) {
        executorService.submit(() -> {
            try {
                ProcessBuilder pb = new ProcessBuilder(
                        "powershell.exe",
                        "-NoLogo",
                        "-NonInteractive",
                        "-Command", command
                );

                pb.directory(new File(workingDirectory));
                pb.redirectErrorStream(true);

                Process process = pb.start();

                // Читаємо вивід
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(process.getInputStream())
                );

                String line;
                StringBuilder output = new StringBuilder();

                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                    listener.onOutput(line + "\n");
                }

                int exitCode = process.waitFor();
                listener.onComplete(exitCode);

            } catch (Exception e) {
                listener.onError("Помилка: " + e.getMessage());
            }
        });
    }

    /**
     * Запускає читання виводу процесу
     * @param inputStream потік вводу
     * @param listener слухач
     */
    private void startOutputReader(InputStream inputStream, OutputListener listener) {
        executorService.submit(() -> {
            try {
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(inputStream)
                );

                String line;
                while ((line = reader.readLine()) != null) {
                    // Пропускаємо маркер завершення
                    if (line.contains("<<<COMMAND_COMPLETE>>>")) {
                        continue;
                    }

                    listener.onOutput(line + "\n");
                }

            } catch (IOException e) {
                if (currentProcess != null && currentProcess.isAlive()) {
                    listener.onError("Помилка читання виводу: " + e.getMessage());
                }
            }
        });
    }

    /**
     * Змінює робочу директорію
     * @param directory нова директорія
     */
    public void changeWorkingDirectory(String directory) {
        this.workingDirectory = directory;

        // Якщо є активний процес, надсилаємо команду зміни директорії
        if (currentProcess != null && currentProcess.isAlive()) {
            try {
                processInput.write("Set-Location '" + directory + "'");
                processInput.newLine();
                processInput.flush();
            } catch (IOException e) {
                // Ігноруємо помилку
            }
        }
    }

    /**
     * Отримує поточну робочу директорію
     * @return шлях до директорії
     */
    public String getWorkingDirectory() {
        return workingDirectory;
    }

    /**
     * Перериває виконання поточної команди
     */
    public void interruptCommand() {
        if (currentProcess != null && currentProcess.isAlive()) {
            currentProcess.descendants().forEach(ProcessHandle::destroy);
            currentProcess.destroy();
        }
    }

    /**
     * Завершує PowerShell сесію
     */
    public void terminate() {
        if (currentProcess != null) {
            try {
                processInput.write("exit");
                processInput.newLine();
                processInput.flush();
                processInput.close();
            } catch (IOException e) {
                // Ігноруємо
            }

            currentProcess.destroy();
            currentProcess = null;
        }

        executorService.shutdown();
    }

    /**
     * Перевіряє, чи активна PowerShell сесія
     * @return true якщо активна
     */
    public boolean isActive() {
        return currentProcess != null && currentProcess.isAlive();
    }

    /**
     * Отримує інформацію про PowerShell версію
     * @param listener слухач
     */
    public void getPowerShellVersion(OutputListener listener) {
        executeSimpleCommand("$PSVersionTable.PSVersion", listener);
    }
}