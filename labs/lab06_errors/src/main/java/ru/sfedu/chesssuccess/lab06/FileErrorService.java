package ru.sfedu.chesssuccess.lab06;

import org.apache.log4j.Logger;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;

// Сервис демонстрации обработки ошибок при работе с файлами конфигурации и данных.
public class FileErrorService {

    private static final Logger log = Logger.getLogger(FileErrorService.class);

    public Optional<String> readFirstLine(String rawPath) throws LabException {
        log.debug("readFirstLine[0]: start reading path=" + rawPath);
        if (rawPath == null || rawPath.isBlank()) {
            log.error("readFirstLine[1]: empty file path");
            throw new LabException("File path must not be empty");
        }

        Path path = Paths.get(rawPath.trim());
        // Используем try-catch-finally, чтобы явно зафиксировать завершение попытки чтения.
        try (InputStream ignored = Files.newInputStream(path)) {
            List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
            if (lines.isEmpty()) {
                log.info("readFirstLine[2]: file is empty, returning Optional.empty()");
                return Optional.empty();
            }
            log.info("readFirstLine[3]: successfully read first line");
            return Optional.of(lines.get(0));
        } catch (Exception e) {
            log.error("readFirstLine[4]: failed to read file " + path, e);
            throw new LabException("Cannot read file: " + path, e);
        } finally {
            log.debug("readFirstLine[5]: finished attempt for path=" + rawPath);
        }
    }

    public int countNonEmptyLines(String rawPath) throws LabException {
        log.debug("countNonEmptyLines[0]: path=" + rawPath);
        if (rawPath == null || rawPath.isBlank()) {
            throw new LabException("File path must not be empty");
        }
        Path path = Paths.get(rawPath.trim());
        if (!Files.exists(path)) {
            log.error("countNonEmptyLines[1]: file does not exist " + path);
            throw new LabException("File not found: " + path);
        }
        try {
            long count = Files.lines(path, StandardCharsets.UTF_8)
                    .map(String::trim)
                    .filter(line -> !line.isEmpty())
                    .count();
            log.info("countNonEmptyLines[2]: non-empty lines=" + count);
            return (int) count;
        } catch (Exception e) {
            log.error("countNonEmptyLines[3]: error counting lines", e);
            throw new LabException("Failed to count lines in " + path, e);
        }
    }
}
