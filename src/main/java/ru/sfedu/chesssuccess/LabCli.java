package ru.sfedu.chesssuccess;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.Scanner;

public class LabCli {

    private static final Path EVENTS_CSV = Paths.get("data", "lab05", "events_demo.csv");
    private static final Path USERS_CSV = Paths.get("data", "lab05", "users_demo.csv");
    private static final Path HISTORY_FILE = Paths.get("logs", "history_content.jsonl");
    private static final Path H2_DB_FILE = Paths.get("data", "lab07", "chess_db.mv.db");
    private static final String H2_JDBC_URL = "jdbc:h2:./data/lab07/chess_db;IFEXISTS=TRUE";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
        ensureDemoArtifacts();

        while (true) {
            System.out.println("\n=== Проверка ЛР (Chess to Success) ===");
            System.out.println("1. ЛР4: показать историю (logs/history_content.jsonl)");
            System.out.println("2. ЛР4: добавить демо-строку в history_content.jsonl");
            System.out.println("3. ЛР5: показать CSV сущностей (events_demo.csv, users_demo.csv)");
            System.out.println("4. ЛР5: создать/обновить демо CSV для обеих сущностей");
            System.out.println("5. ЛР7: проверить файл базы H2");
            System.out.println("6. ЛР7: прочитать PUBLIC.CLUB_EVENTS и PUBLIC.CLUB_USERS через JDBC");
            System.out.println("7. Сводка по веткам и хранилищам (ЛР4-ЛР8)");
            System.out.println("0. Выход");
            System.out.print("Выбор: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    ensureDemoArtifacts();
                    printFile(HISTORY_FILE, "Файл истории пока не создан.");
                    break;
                case "2":
                    appendHistoryDemo();
                    break;
                case "3":
                    ensureDemoArtifacts();
                    printFile(EVENTS_CSV, "Файл events_demo.csv не найден. Создайте через пункт 4.");
                    printFile(USERS_CSV, "Файл users_demo.csv не найден. Создайте через пункт 4.");
                    break;
                case "4":
                    createDemoCsv();
                    break;
                case "5":
                    checkH2File();
                    break;
                case "6":
                    readH2Tables();
                    break;
                case "7":
                    printSummary();
                    break;
                case "0":
                    System.out.println("Выход.");
                    return;
                default:
                    System.out.println("Нет такого пункта, попробуйте еще раз.");
            }
        }
    }

    private static void ensureDemoArtifacts() {
        try {
            if (HISTORY_FILE.getParent() != null) {
                Files.createDirectories(HISTORY_FILE.getParent());
            }
            if (!Files.exists(HISTORY_FILE) || Files.size(HISTORY_FILE) == 0) {
                String initialHistory = String.join(System.lineSeparator(),
                        "{\"ts\":\"2026-01-15T10:00:00Z\",\"entity\":\"ClubEvent\",\"action\":\"CREATE\",\"details\":\"Inclusive Cup\",\"mode\":\"local-jsonl\"}",
                        "{\"ts\":\"2026-01-15T10:05:00Z\",\"entity\":\"User\",\"action\":\"REGISTER\",\"details\":\"Ivan Petrov\",\"mode\":\"local-jsonl\"}"
                ) + System.lineSeparator();
                Files.write(HISTORY_FILE, initialHistory.getBytes(StandardCharsets.UTF_8),
                        StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            }

            if (!Files.exists(EVENTS_CSV) || !Files.exists(USERS_CSV)) {
                createDemoCsv();
            }
        } catch (IOException e) {
            System.out.println("Не удалось подготовить демо-файлы: " + e.getMessage());
        }
    }

    private static void printFile(Path path, String notFoundMessage) {
        if (!Files.exists(path)) {
            System.out.println(notFoundMessage + " (" + path.toAbsolutePath() + ")");
            return;
        }
        try {
            List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
            System.out.println("\n--- " + path + " ---");
            for (String line : lines) {
                System.out.println(line);
            }
        } catch (IOException e) {
            System.out.println("Не удалось прочитать файл: " + e.getMessage());
        }
    }

    private static void appendHistoryDemo() {
        try {
            if (HISTORY_FILE.getParent() != null) {
                Files.createDirectories(HISTORY_FILE.getParent());
            }
            String line = String.format(
                    "{\"ts\":\"%s\",\"entity\":\"ClubEvent\",\"action\":\"DEMO\",\"details\":\"Inclusive Cup\",\"mode\":\"local-jsonl\"}%n",
                    Instant.now().toString()
            );
            Files.write(HISTORY_FILE, line.getBytes(StandardCharsets.UTF_8),
                    Files.exists(HISTORY_FILE) ? StandardOpenOption.APPEND : StandardOpenOption.CREATE);
            System.out.println("Добавил строку в " + HISTORY_FILE);
        } catch (IOException e) {
            System.out.println("Ошибка записи истории: " + e.getMessage());
        }
    }

    private static void createDemoCsv() {
        try {
            Files.createDirectories(EVENTS_CSV.getParent());
            String events = String.join(System.lineSeparator(),
                    "id,title,format",
                    "1,Inclusive Cup,Offline",
                    "2,Adaptive Workshop,Hybrid",
                    "3,Rapid Blitz,Online"
            ) + System.lineSeparator();
            Files.write(EVENTS_CSV, events.getBytes(StandardCharsets.UTF_8));

            String users = String.join(System.lineSeparator(),
                    "id,name,role",
                    "1,Ivan Petrov,Player",
                    "2,Anna Smirnova,Coach"
            ) + System.lineSeparator();
            Files.write(USERS_CSV, users.getBytes(StandardCharsets.UTF_8));

            System.out.println("Готово, записал в " + EVENTS_CSV + " и " + USERS_CSV);
        } catch (IOException e) {
            System.out.println("Ошибка записи CSV: " + e.getMessage());
        }
    }

    private static void checkH2File() {
        if (Files.exists(H2_DB_FILE)) {
            try {
                long size = Files.size(H2_DB_FILE);
                System.out.println("База H2 на месте: " + H2_DB_FILE + " (" + size + " байт)");
            } catch (IOException e) {
                System.out.println("Файл есть, но размер не прочитался: " + e.getMessage());
            }
        } else {
            System.out.println("Файл H2 не найден: " + H2_DB_FILE.toAbsolutePath());
        }
    }

    private static void readH2Tables() {
        if (!Files.exists(H2_DB_FILE)) {
            System.out.println("Нет файла H2: " + H2_DB_FILE);
            return;
        }
        try (Connection conn = DriverManager.getConnection(H2_JDBC_URL, "sa", "")) {
            printEvents(conn);
            printUsers(conn);
        } catch (SQLException e) {
            System.out.println("Ошибка чтения H2 (возможно, база открыта в DBeaver или не создана таблица): " + e.getMessage());
        }
    }

    private static void printEvents(Connection conn) throws SQLException {
        String sql = "SELECT id, title, format FROM PUBLIC.CLUB_EVENTS ORDER BY id";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            System.out.println("\n--- PUBLIC.CLUB_EVENTS ---");
            boolean any = false;
            while (rs.next()) {
                any = true;
                System.out.println(rs.getLong("id") + " | " + rs.getString("title") + " | " + rs.getString("format"));
            }
            if (!any) {
                System.out.println("Таблица пустая.");
            }
        }
    }

    private static void printUsers(Connection conn) throws SQLException {
        String sql = "SELECT id, full_name, role FROM PUBLIC.CLUB_USERS ORDER BY id";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            System.out.println("\n--- PUBLIC.CLUB_USERS ---");
            boolean any = false;
            while (rs.next()) {
                any = true;
                System.out.println(rs.getLong("id") + " | " + rs.getString("full_name") + " | " + rs.getString("role"));
            }
            if (!any) {
                System.out.println("Таблица пустая.");
            }
        }
    }

    private static void printSummary() {
        System.out.println("\nЛР4: " + HISTORY_FILE + " (фолбэк вместо живой MongoDB)");
        System.out.println("ЛР5: " + EVENTS_CSV + " и " + USERS_CSV + " (по файлу на сущность)");
        System.out.println("ЛР6: ErrorHandlingSuiteTest -> LabException + логи в logs/");
        System.out.println("ЛР7: " + H2_DB_FILE + " (PUBLIC.CLUB_EVENTS, PUBLIC.CLUB_USERS)");
        System.out.println("ЛР8: PersistenceSuiteTest, ClubEventProviderSuiteTest");
    }
}
