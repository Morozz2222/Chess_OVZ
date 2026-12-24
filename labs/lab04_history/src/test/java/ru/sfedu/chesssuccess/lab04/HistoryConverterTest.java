package ru.sfedu.chesssuccess.lab04;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class HistoryConverterTest {

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    @Test
    public void testRoundTripAndRepository() throws Exception {
        HistoryContent record = new HistoryContent();
        record.setClassName(HistoryContent.class.getSimpleName());
        record.setMethodName("saveRecord");
        record.setObject(Map.of("title", "Inclusive cup", "round", 1));

        Map<String, Object> jsonMap = HistoryConverter.objectToJsonMap(record);
        List<HistoryContent> restored = HistoryConverter.jsonArrayToObjectList(
                List.of(jsonMap),
                HistoryContent.class
        );
        assertEquals(1, restored.size());
        assertEquals("saveRecord", restored.get(0).getMethodName());

        Path outFile = folder.newFile("history_content.jsonl").toPath();
        HistoryRepository repo = new MongoHistoryRepository("mongodb://localhost:27017/chess", outFile);
        repo.save(record);

        Optional<HistoryContent> found = repo.findById(record.getId());
        assertTrue(found.isPresent());
        assertEquals(HistoryStatus.SUCCESS, found.get().getStatus());
        assertTrue(Files.size(outFile) > 0);
    }
}
