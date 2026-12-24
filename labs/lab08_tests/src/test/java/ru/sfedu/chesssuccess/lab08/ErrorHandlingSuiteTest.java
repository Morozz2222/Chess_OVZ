package ru.sfedu.chesssuccess.lab08;

import org.junit.Test;
import ru.sfedu.chesssuccess.lab06.FileErrorService;
import ru.sfedu.chesssuccess.lab06.LabException;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class ErrorHandlingSuiteTest extends LabTestBase {

    @Test
    public void testReadFirstLinePositive() throws Exception {
        Path file = tempFolder.newFile("note.txt").toPath();
        Files.writeString(file, "header\nrow1\n", StandardCharsets.UTF_8);

        FileErrorService service = new FileErrorService();
        Optional<String> line = service.readFirstLine(file.toString());
        assertTrue(line.isPresent());
        assertEquals("header", line.get());
    }

    @Test(expected = LabException.class)
    public void testReadFirstLineNegativeNullPath() throws Exception {
        FileErrorService service = new FileErrorService();
        service.readFirstLine(null);
    }

    @Test(expected = LabException.class)
    public void testCountLinesNegativeNonExistent() throws Exception {
        FileErrorService service = new FileErrorService();
        service.countNonEmptyLines(tempFolder.getRoot().resolve("absent.csv").toString());
    }
}
