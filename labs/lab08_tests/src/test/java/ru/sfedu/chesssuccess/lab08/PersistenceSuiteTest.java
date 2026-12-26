package ru.sfedu.chesssuccess.lab08;

import org.junit.Assume;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import ru.sfedu.chesssuccess.lab04.MongoHistoryRepository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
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
    public void testHistoryPositive() {
        try {
            Path historyPath = tempFolder.newFile("history_test.jsonl").toPath();
            MongoHistoryRepository repo = new MongoHistoryRepository(historyPath, null);
            repo.save("ClubEvent", "CREATE", "Inclusive Cup");
            repo.save("User", "REGISTER", "Ivan Petrov");

            List<String> lines = repo.readAll();
            assertEquals(2, lines.size());
            assertTrue(lines.get(0).contains("ClubEvent"));
            assertTrue(lines.get(1).contains("User"));
        } catch (Exception e) {
            fail("Позитивный тест истории упал: " + e.getMessage());
        }
    }

    @Test
    public void testHistoryNegativeInvalidFile() {
        try {
            Path dirAsFile = tempFolder.newFolder("not_a_file").toPath();
            MongoHistoryRepository badRepo = new MongoHistoryRepository(dirAsFile, null);
            badRepo.save("ClubEvent", "UPDATE", "Should fail");
            fail("Ожидалась ошибка записи поверх директории");
        } catch (Exception expected) {
            assertTrue(expected.getMessage() != null);
        }
    }

    @Test
    public void testH2ConnectionPositive() {
        Path dbFile = Paths.get("data", "lab07", "chess_db.mv.db");
        Assume.assumeTrue("Локальная база H2 не создана, пропускаем проверку", Files.exists(dbFile));
        String validUrl = "jdbc:h2:./data/lab07/chess_db;IFEXISTS=TRUE";
        try (Connection conn = DriverManager.getConnection(validUrl, "sa", "");
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM PUBLIC.CLUB_EVENTS");
             ResultSet rs = ps.executeQuery()) {
            assertTrue(rs.next());
            assertTrue(rs.getInt(1) >= 0);
        } catch (Exception e) {
            fail("Нет подключения к H2 или не создана таблица PUBLIC.CLUB_EVENTS: " + e.getMessage());
        }
    }

    @Test
    public void testH2ConnectionNegative() {
        String badUrl = "jdbc:h2:./data/lab07/not_existing_db;IFEXISTS=TRUE";
        try (Connection ignored = DriverManager.getConnection(badUrl, "sa", "")) {
            fail("Ожидалась ошибка подключения к несуществующей БД");
        } catch (Exception expected) {
            assertFalse(expected.getMessage() == null);
        }
    }
}
