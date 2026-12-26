package ru.sfedu.chesssuccess.lab04;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.Collections;
import java.util.List;

public class MongoHistoryRepository {

    private final Path fallbackFile;
    private final String mongoUri;

    public MongoHistoryRepository() {
        this(Paths.get("logs", "history_content.jsonl"), System.getenv("MONGO_URI"));
    }

    public MongoHistoryRepository(Path fallbackFile, String mongoUri) {
        this.fallbackFile = fallbackFile;
        this.mongoUri = mongoUri;
    }

    public void save(String entity, String action, String details) {
        try {
            if (fallbackFile.getParent() != null) {
                Files.createDirectories(fallbackFile.getParent());
            }
            String safeEntity = entity == null ? "" : entity.replace("\"", "'");
            String safeAction = action == null ? "" : action.replace("\"", "'");
            String safeDetails = details == null ? "" : details.replace("\"", "'");
            String mode = (mongoUri != null && !mongoUri.isBlank())
                    ? "mongo-uri-configured-local-fallback"
                    : "local-jsonl";

            String line = String.format(
                    "{\"ts\":\"%s\",\"entity\":\"%s\",\"action\":\"%s\",\"details\":\"%s\",\"mode\":\"%s\"}%n",
                    Instant.now().toString(), safeEntity, safeAction, safeDetails, mode
            );
            OpenOption option = Files.exists(fallbackFile)
                    ? StandardOpenOption.APPEND
                    : StandardOpenOption.CREATE;
            Files.write(fallbackFile, line.getBytes(StandardCharsets.UTF_8), option);
        } catch (Exception e) {
            throw new IllegalStateException("Ошибка сохранения истории: " + e.getMessage(), e);
        }
    }

    public List<String> readAll() {
        try {
            if (!Files.exists(fallbackFile)) {
                return Collections.emptyList();
            }
            return Files.readAllLines(fallbackFile, StandardCharsets.UTF_8);
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }
}
