package ru.sfedu.chesssuccess.lab06;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class FileErrorServiceTest {

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    @Test
    public void testReadFirstLinePositive() throws Exception {
        Path file = folder.newFile("sample.txt").toPath();
        Files.writeString(file, "first line\nsecond line\n", StandardCharsets.UTF_8);

        FileErrorService service = new FileErrorService();
        Optional<String> first = service.readFirstLine(file.toString());

        assertTrue(first.isPresent());
        assertEquals("first line", first.get());
        assertEquals(2, service.countNonEmptyLines(file.toString()));
    }

    @Test(expected = LabException.class)
    public void testReadFirstLineNegativeMissingFile() throws Exception {
        FileErrorService service = new FileErrorService();
        // Ожидаем LabException при обращении к несуществующему файлу.
        service.readFirstLine(folder.getRoot().resolve("missing.txt").toString());
    }

    @Test(expected = LabException.class)
    public void testCountLinesNegativeBlankPath() throws Exception {
        FileErrorService service = new FileErrorService();
        service.countNonEmptyLines("   ");
    }
}
