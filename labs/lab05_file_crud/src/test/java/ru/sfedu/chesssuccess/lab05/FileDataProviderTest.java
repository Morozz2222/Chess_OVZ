package ru.sfedu.chesssuccess.lab05;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class FileDataProviderTest {

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    @Test
    public void testCsvCrud() throws Exception {
        Path file = folder.newFile("events.csv").toPath();
        Files.deleteIfExists(file);
        FileDataProvider provider = new CsvEventProvider(file);
        provider.saveRecord(new ClubEventRecord(1L, "Cup", "Offline"));
        assertEquals("Cup", provider.getRecordById(1L).orElseThrow().getTitle());
        assertTrue(provider.updateRecord(new ClubEventRecord(1L, "Cup v2", "Online")));
        assertEquals("Online", provider.getRecordById(1L).orElseThrow().getFormat());
        assertTrue(provider.deleteRecord(1L));
        assertFalse(provider.getRecordById(1L).isPresent());
    }

    @Test
    public void testXmlCrud() throws Exception {
        Path file = folder.newFile("events.xml").toPath();
        Files.deleteIfExists(file);
        FileDataProvider provider = new XmlEventProvider(file);
        provider.saveRecord(new ClubEventRecord(2L, "Workshop", "Hybrid"));
        assertEquals("Hybrid", provider.getRecordById(2L).orElseThrow().getFormat());
        assertTrue(provider.deleteRecord(2L));
        assertFalse(provider.getRecordById(2L).isPresent());
    }
}
