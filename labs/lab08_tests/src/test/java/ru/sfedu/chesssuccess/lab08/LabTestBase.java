package ru.sfedu.chesssuccess.lab08;

import org.apache.log4j.Logger;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;
import ru.sfedu.chesssuccess.lab05.ClubEventRecord;

import java.nio.file.Path;

// Общая база для тестов: убирает дублирование инициализации сущностей и временных файлов.
public abstract class LabTestBase {

    protected final Logger log = Logger.getLogger(getClass());

    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();

    protected Path csvFile;
    protected Path xmlFile;

    @Before
    public void setUpBase() throws Exception {
        // Создаём чистые пути в изолированной временной папке перед каждым тестом.
        csvFile = tempFolder.getRoot().toPath().resolve("events.csv");
        xmlFile = tempFolder.getRoot().toPath().resolve("events.xml");
        log.debug("LabTestBase[0]: prepared temp paths");
    }

    @After
    public void tearDownBase() {
        log.debug("LabTestBase[1]: finished test case");
    }

    protected ClubEventRecord createSampleEvent(long id) {
        return new ClubEventRecord(id, "Tournament #" + id, "Offline");
    }

    protected ClubEventRecord createInvalidEvent() {
        return new ClubEventRecord(-1L, "", "");
    }
}
