package ru.sfedu.chesssuccess.lab04;

import org.apache.log4j.Logger;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

// Репозиторий истории: держит индекс в памяти и дублирует записи в JSONL-файл для наглядной проверки
public class MongoHistoryRepository implements HistoryRepository {

    private static final Logger log = Logger.getLogger(MongoHistoryRepository.class);
    private final Map<String, HistoryContent> storage = new ConcurrentHashMap<>();
    private final String connectionUri;
    private final Path exportFile;

    public MongoHistoryRepository(String connectionUri) {
        this(connectionUri, Path.of("logs/history_content.jsonl"));
    }

    public MongoHistoryRepository(String connectionUri, Path exportFile) {
        this.connectionUri = connectionUri;
        this.exportFile = exportFile;
        log.debug("MongoHistoryRepository init uri=" + connectionUri + " export=" + exportFile);
    }

    @Override
    public void save(HistoryContent record) {
        if (record == null || record.getId() == null) {
            return;
        }
        storage.put(record.getId(), record);
        appendJsonSnapshot(record);
        log.info("Saved history record id=" + record.getId() + " class=" + record.getClassName());
    }

    private void appendJsonSnapshot(HistoryContent record) {
        try {
            if (exportFile.getParent() != null) {
                Files.createDirectories(exportFile.getParent());
            }
            String line = HistoryConverter.toJsonLine(record) + System.lineSeparator();
            Files.writeString(
                    exportFile,
                    line,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
        } catch (Exception e) {
            log.error("appendJsonSnapshot failed for file=" + exportFile, e);
        }
    }

    @Override
    public Optional<HistoryContent> findById(String id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<HistoryContent> findByClassName(String className) {
        if (className == null) {
            return Collections.emptyList();
        }
        return storage.values().stream()
                .filter(item -> className.equals(item.getClassName()))
                .collect(Collectors.toCollection(ArrayList::new));
    }
}
