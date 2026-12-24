package ru.sfedu.chesssuccess.lab08;

import org.junit.Test;
import ru.sfedu.chesssuccess.lab05.ClubEventRecord;
import ru.sfedu.chesssuccess.lab05.CsvEventProvider;
import ru.sfedu.chesssuccess.lab05.FileDataProvider;
import ru.sfedu.chesssuccess.lab05.XmlEventProvider;

import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

// Набор позитивных и негативных сценариев поверх единого TestBase.
public class ClubEventProviderSuiteTest extends LabTestBase {

    @Test
    public void testCsvPositiveSaveReadUpdateDelete() {
        FileDataProvider provider = new CsvEventProvider(csvFile);
        ClubEventRecord initial = createSampleEvent(101L);

        provider.saveRecord(initial);
        Optional<ClubEventRecord> loaded = provider.getRecordById(101L);
        assertTrue(loaded.isPresent());
        assertEquals("Tournament #101", loaded.get().getTitle());

        ClubEventRecord updated = new ClubEventRecord(101L, "Tournament #101 Final", "Online");
        assertTrue(provider.updateRecord(updated));
        assertEquals("Online", provider.getRecordById(101L).orElseThrow().getFormat());

        assertTrue(provider.deleteRecord(101L));
        assertFalse(provider.getRecordById(101L).isPresent());
    }

    @Test
    public void testCsvNegativeMissingIdAndDuplicateDelete() {
        FileDataProvider provider = new CsvEventProvider(csvFile);
        provider.initDataSource();

        // Негативный кейс: запрашиваем несуществующий ID и пробуем обновить отсутствующую запись.
        assertFalse(provider.getRecordById(99999L).isPresent());
        assertFalse(provider.updateRecord(createSampleEvent(99999L)));
        assertFalse(provider.deleteRecord(99999L));
    }

    @Test
    public void testXmlPositiveAndNegative() {
        FileDataProvider provider = new XmlEventProvider(xmlFile);
        ClubEventRecord record = createSampleEvent(202L);

        provider.saveRecord(record);
        assertTrue(provider.getRecordById(202L).isPresent());
        assertTrue(provider.deleteRecord(202L));
        assertFalse(provider.getRecordById(202L).isPresent());
    }
}
