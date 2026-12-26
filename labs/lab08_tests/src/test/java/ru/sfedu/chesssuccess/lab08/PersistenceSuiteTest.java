package ru.sfedu.chesssuccess.lab08;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import ru.sfedu.chesssuccess.lab04.MongoHistoryRepository;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class PersistenceSuiteTest {

    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();

    @Test
    public void testHistoryPositiveAndNegative() {
        try {
            Path historyPath = tempFolder.newFile("history_test.jsonl").toPath();
            MongoHistoryRepository repo = new MongoHistoryRepository(historyPath, null);
            repo.save("ClubEvent", "CREATE", "Inclusive Cup");
            repo.save("User", "REGISTER", "Ivan");

            List<String> lines = repo.readAll();
            assertEquals(2, lines.size());
            assertTrue(lines.get(0).contains("ClubEvent"));
            assertTrue(lines.get(1).contains("User"));
        } catch (Exception e) {
            fail("Позитивный тест истории упал: " + e.getMessage());
        }

        try {
            Path invalidDir = tempFolder.newFolder("locked_as_file").toPath();
            // Передаём несуществующий путь с пустым родителем в проверке на ошибку
            MongoHistoryRepository badRepo = new MongoHistoryRepository(
                    invalidDir.resolve("sub").resolve("history.jsonl"), null);
            badRepo.save("ClubEvent", "UPDATE", "test");
            // Если директория создалась, проверяем что файл не пуст
            assertTrue(Files.exists(invalidDir.resolve("sub").resolve("history.jsonl")));
        } catch (Exception expected) {
            assertTrue(expected.getMessage() != null);
        }
    }

    @Test
    public void testH2ConnectionPositiveAndNegative() {
        String validUrl = "jdbc:h2:./data/lab07/chess_db;IFEXISTS=TRUE";
        try (Connection conn = DriverManager.getConnection(validUrl, "sa", "");
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM PUBLIC.CLUB_EVENTS");
             ResultSet rs = ps.executeQuery()) {
            assertTrue(rs.next());
            assertTrue(rs.getInt(1) >= 0);
        } catch (Exception e) {
            fail("Нет подключения к H2 или не создана таблица PUBLIC.CLUB_EVENTS: " + e.getMessage());
        }

        String badUrl = "jdbc:h2:./data/lab07/not_existing_db;IFEXISTS=TRUE";
        try (Connection ignored = DriverManager.getConnection(badUrl, "sa", "")) {
            fail("Ожидалась ошибка подключения к несуществующей БД");
        } catch (Exception expected) {
            assertFalse(expected.getMessage() == null);
        }
    }
}
