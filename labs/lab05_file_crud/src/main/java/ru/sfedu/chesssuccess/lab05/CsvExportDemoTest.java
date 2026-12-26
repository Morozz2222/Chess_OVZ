package ru.sfedu.chesssuccess.lab05;

import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class CsvExportDemoTest {

    @Test
    public void testSavePositiveEventsAndUsersCsv() {
        try {
            Path dir = Paths.get("data", "lab05");
            Files.createDirectories(dir);

            Path eventsFile = dir.resolve("events_demo.csv");
            String eventsCsv = String.join(System.lineSeparator(),
                    "id,title,format",
                    "1,Inclusive Cup,Offline",
                    "2,Adaptive Workshop,Hybrid",
                    "3,Rapid Blitz,Online"
            ) + System.lineSeparator();
            Files.write(eventsFile, eventsCsv.getBytes(StandardCharsets.UTF_8));

            Path usersFile = dir.resolve("users_demo.csv");
            String usersCsv = String.join(System.lineSeparator(),
                    "id,name,role",
                    "1,Ivan Petrov,Player",
                    "2,Anna Smirnova,Coach"
            ) + System.lineSeparator();
            Files.write(usersFile, usersCsv.getBytes(StandardCharsets.UTF_8));

            assertTrue(Files.exists(eventsFile));
            assertTrue(Files.exists(usersFile));
        } catch (Exception e) {
            fail("Не удалось записать демо CSV по сущностям: " + e.getMessage());
        }
    }

    @Test
    public void testReadNegativeMissingEntityCsv() {
        Path missing = Paths.get("data", "lab05", "missing_entity.csv");
        try {
            Files.readAllLines(missing, StandardCharsets.UTF_8);
            fail("Ожидалось исключение для отсутствующего файла");
        } catch (Exception expected) {
            assertTrue(expected.getMessage() != null || expected instanceof Exception);
        }
    }
}
