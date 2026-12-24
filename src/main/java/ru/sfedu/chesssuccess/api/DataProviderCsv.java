package ru.sfedu.chesssuccess.api;

import com.opencsv.CSVReader;
import com.opencsv.CSVWriter;
import org.apache.log4j.Logger;
import ru.sfedu.chesssuccess.constants.Constants;
import ru.sfedu.chesssuccess.model.Achievement;
import ru.sfedu.chesssuccess.model.Feedback;
import ru.sfedu.chesssuccess.model.PsychologistNote;
import ru.sfedu.chesssuccess.model.Registration;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Реализация IDataProvider с сохранением сущностей в CSV-файлы (UTF-8) через OpenCSV.
 */
public class DataProviderCsv implements IDataProvider {

    private static final Logger log = Logger.getLogger(DataProviderCsv.class);

    private static final String REGISTRATIONS_FILE = "registrations.csv";
    private static final String ACHIEVEMENTS_FILE = "achievements.csv";
    private static final String NOTES_FILE = "psychologist_notes.csv";
    private static final String FEEDBACKS_FILE = "feedbacks.csv";

    private static final String[] REG_HEADER = {
            "id", "childId", "eventId", "specialNeeds", "needsAccompaniment",
            "dietaryRestrictions", "status", "createdAt"
    };
    private static final String[] ACH_HEADER = {
            "id", "childId", "type", "description", "achievementDate",
            "documentLink", "level", "verifiedBy"
    };
    private static final String[] NOTE_HEADER = {
            "id", "childId", "psychologistId", "noteDate", "noteText", "moodLevel",
            "recommendations", "cognitiveTestResults", "nextSessionPlan", "confidential"
    };
    private static final String[] FB_HEADER = {
            "id", "targetPersonId", "authorName", "reviewText", "rating",
            "feedbackDate", "isAnonymous", "sourcePlatform"
    };

    private final Path baseDir;

    public DataProviderCsv() {
        this.baseDir = resolveBaseDir();
    }

    public DataProviderCsv(Path customCsvFilePath) {
        if (customCsvFilePath != null && customCsvFilePath.toString().endsWith(".csv")) {
            this.baseDir = customCsvFilePath.getParent() != null
                    ? customCsvFilePath.getParent()
                    : Paths.get(Constants.DEFAULT_CSV_DATA_DIR);
        } else if (customCsvFilePath != null) {
            this.baseDir = customCsvFilePath;
        } else {
            this.baseDir = resolveBaseDir();
        }
    }

    @Override
    public boolean saveRegistration(Registration registration) {
        log.debug("saveRegistration[0]: сохранение заявки в CSV");
        try {
            if (registration == null) {
                log.error("saveRegistration[1]: передана пустая заявка (null)");
                return false;
            }
            Path file = baseDir.resolve(REGISTRATIONS_FILE);
            ensureFileWithHeader(file, REG_HEADER);
            String[] row = new String[]{
                    String.valueOf(registration.getId()),
                    String.valueOf(registration.getChildId()),
                    String.valueOf(registration.getEventId()),
                    nullToEmpty(registration.getSpecialNeeds()),
                    String.valueOf(registration.isNeedsAccompaniment()),
                    nullToEmpty(registration.getDietaryRestrictions()),
                    nullToEmpty(registration.getStatus()),
                    registration.getCreatedAt() != null ? registration.getCreatedAt().toString() : ""
            };
            appendRow(file, row);
            log.info("saveRegistration[2]: заявка id=" + registration.getId() + " сохранена в CSV");
            return true;
        } catch (Exception e) {
            log.error("saveRegistration[3]: ошибка записи заявки в CSV", e);
            return false;
        }
    }

    @Override
    public List<Registration> findAllRegistrations() {
        log.debug("findAllRegistrations[0]: чтение заявок из CSV");
        List<Registration> result = new ArrayList<>();
        Path file = baseDir.resolve(REGISTRATIONS_FILE);
        if (!Files.exists(file)) {
            return result;
        }
        try (BufferedReader br = Files.newBufferedReader(file, StandardCharsets.UTF_8);
             CSVReader reader = new CSVReader(br)) {
            String[] line;
            boolean first = true;
            while ((line = reader.readNext()) != null) {
                if (first) {
                    first = false;
                    if (line.length > 0 && "id".equalsIgnoreCase(line[0].trim())) {
                        continue;
                    }
                }
                if (line.length < 8) {
                    continue;
                }
                Registration reg = new Registration();
                reg.setId(Long.parseLong(line[0].trim()));
                reg.setChildId(Long.parseLong(line[1].trim()));
                reg.setEventId(Long.parseLong(line[2].trim()));
                reg.setSpecialNeeds(line[3]);
                reg.setNeedsAccompaniment(Boolean.parseBoolean(line[4].trim()));
                reg.setDietaryRestrictions(line[5]);
                reg.setStatus(line[6]);
                if (!line[7].trim().isEmpty()) {
                    reg.setCreatedAt(LocalDateTime.parse(line[7].trim()));
                }
                result.add(reg);
            }
        } catch (Exception e) {
            log.error("findAllRegistrations[1]: ошибка чтения заявок из CSV", e);
        }
        return result;
    }

    @Override
    public Optional<Registration> findRegistrationById(long id) {
        return findAllRegistrations().stream()
                .filter(r -> r.getId() == id)
                .findFirst();
    }

    @Override
    public boolean saveAchievement(Achievement achievement) {
        log.debug("saveAchievement[0]: сохранение достижения в CSV");
        try {
            if (achievement == null) {
                log.error("saveAchievement[1]: передан null");
                return false;
            }
            Path file = baseDir.resolve(ACHIEVEMENTS_FILE);
            ensureFileWithHeader(file, ACH_HEADER);
            String[] row = new String[]{
                    String.valueOf(achievement.getId()),
                    String.valueOf(achievement.getChildId()),
                    nullToEmpty(achievement.getType()),
                    nullToEmpty(achievement.getDescription()),
                    achievement.getAchievementDate() != null ? achievement.getAchievementDate().toString() : "",
                    nullToEmpty(achievement.getDocumentLink()),
                    nullToEmpty(achievement.getLevel()),
                    nullToEmpty(achievement.getVerifiedBy())
            };
            appendRow(file, row);
            log.info("saveAchievement[2]: достижение id=" + achievement.getId() + " сохранено");
            return true;
        } catch (Exception e) {
            log.error("saveAchievement[3]: ошибка записи достижения в CSV", e);
            return false;
        }
    }

    @Override
    public List<Achievement> findAllAchievements() {
        List<Achievement> result = new ArrayList<>();
        Path file = baseDir.resolve(ACHIEVEMENTS_FILE);
        if (!Files.exists(file)) {
            return result;
        }
        try (BufferedReader br = Files.newBufferedReader(file, StandardCharsets.UTF_8);
             CSVReader reader = new CSVReader(br)) {
            String[] line;
            boolean first = true;
            while ((line = reader.readNext()) != null) {
                if (first) {
                    first = false;
                    if (line.length > 0 && "id".equalsIgnoreCase(line[0].trim())) {
                        continue;
                    }
                }
                if (line.length < 8) {
                    continue;
                }
                Achievement a = new Achievement();
                a.setId(Long.parseLong(line[0].trim()));
                a.setChildId(Long.parseLong(line[1].trim()));
                a.setType(line[2]);
                a.setDescription(line[3]);
                if (!line[4].trim().isEmpty()) {
                    a.setAchievementDate(LocalDate.parse(line[4].trim()));
                }
                a.setDocumentLink(line[5]);
                a.setLevel(line[6]);
                a.setVerifiedBy(line[7]);
                result.add(a);
            }
        } catch (Exception e) {
            log.error("findAllAchievements[0]: ошибка чтения достижений из CSV", e);
        }
        return result;
    }

    @Override
    public boolean savePsychologistNote(PsychologistNote note) {
        log.debug("savePsychologistNote[0]: сохранение конфиденциальной записи психолога");
        try {
            if (note == null) {
                log.error("savePsychologistNote[1]: передан null");
                return false;
            }
            Path file = baseDir.resolve(NOTES_FILE);
            ensureFileWithHeader(file, NOTE_HEADER);
            String[] row = new String[]{
                    String.valueOf(note.getId()),
                    String.valueOf(note.getChildId()),
                    String.valueOf(note.getPsychologistId()),
                    note.getNoteDate() != null ? note.getNoteDate().toString() : "",
                    nullToEmpty(note.getNoteText()),
                    String.valueOf(note.getMoodLevel()),
                    nullToEmpty(note.getRecommendations()),
                    nullToEmpty(note.getCognitiveTestResults()),
                    nullToEmpty(note.getNextSessionPlan()),
                    String.valueOf(note.isConfidential())
            };
            appendRow(file, row);
            log.info("savePsychologistNote[2]: запись психолога id=" + note.getId() + " сохранена");
            return true;
        } catch (Exception e) {
            log.error("savePsychologistNote[3]: ошибка записи заметки психолога", e);
            return false;
        }
    }

    @Override
    public List<PsychologistNote> findAllPsychologistNotes() {
        List<PsychologistNote> result = new ArrayList<>();
        Path file = baseDir.resolve(NOTES_FILE);
        if (!Files.exists(file)) {
            return result;
        }
        try (BufferedReader br = Files.newBufferedReader(file, StandardCharsets.UTF_8);
             CSVReader reader = new CSVReader(br)) {
            String[] line;
            boolean first = true;
            while ((line = reader.readNext()) != null) {
                if (first) {
                    first = false;
                    if (line.length > 0 && "id".equalsIgnoreCase(line[0].trim())) {
                        continue;
                    }
                }
                if (line.length < 10) {
                    continue;
                }
                PsychologistNote n = new PsychologistNote();
                n.setId(Long.parseLong(line[0].trim()));
                n.setChildId(Long.parseLong(line[1].trim()));
                n.setPsychologistId(Long.parseLong(line[2].trim()));
                if (!line[3].trim().isEmpty()) {
                    n.setNoteDate(LocalDateTime.parse(line[3].trim()));
                }
                n.setNoteText(line[4]);
                n.setMoodLevel(Integer.parseInt(line[5].trim()));
                n.setRecommendations(line[6]);
                n.setCognitiveTestResults(line[7]);
                n.setNextSessionPlan(line[8]);
                n.setConfidential(Boolean.parseBoolean(line[9].trim()));
                result.add(n);
            }
        } catch (Exception e) {
            log.error("findAllPsychologistNotes[0]: ошибка чтения заметок психолога", e);
        }
        return result;
    }

    @Override
    public boolean saveFeedback(Feedback feedback) {
        log.debug("saveFeedback[0]: сохранение отзыва в CSV");
        try {
            if (feedback == null) {
                log.error("saveFeedback[1]: передан null");
                return false;
            }
            Path file = baseDir.resolve(FEEDBACKS_FILE);
            ensureFileWithHeader(file, FB_HEADER);
            String[] row = new String[]{
                    String.valueOf(feedback.getId()),
                    String.valueOf(feedback.getTargetPersonId()),
                    nullToEmpty(feedback.getAuthorName()),
                    nullToEmpty(feedback.getReviewText()),
                    String.valueOf(feedback.getRating()),
                    feedback.getFeedbackDate() != null ? feedback.getFeedbackDate().toString() : "",
                    String.valueOf(feedback.isAnonymous()),
                    nullToEmpty(feedback.getSourcePlatform())
            };
            appendRow(file, row);
            log.info("saveFeedback[2]: отзыв id=" + feedback.getId() + " сохранён");
            return true;
        } catch (Exception e) {
            log.error("saveFeedback[3]: ошибка записи отзыва в CSV", e);
            return false;
        }
    }

    @Override
    public List<Feedback> findAllFeedbacks() {
        List<Feedback> result = new ArrayList<>();
        Path file = baseDir.resolve(FEEDBACKS_FILE);
        if (!Files.exists(file)) {
            return result;
        }
        try (BufferedReader br = Files.newBufferedReader(file, StandardCharsets.UTF_8);
             CSVReader reader = new CSVReader(br)) {
            String[] line;
            boolean first = true;
            while ((line = reader.readNext()) != null) {
                if (first) {
                    first = false;
                    if (line.length > 0 && "id".equalsIgnoreCase(line[0].trim())) {
                        continue;
                    }
                }
                if (line.length < 8) {
                    continue;
                }
                Feedback f = new Feedback();
                f.setId(Long.parseLong(line[0].trim()));
                f.setTargetPersonId(Long.parseLong(line[1].trim()));
                f.setAnonymous(Boolean.parseBoolean(line[6].trim()));
                f.setAuthorName(line[2]);
                f.setReviewText(line[3]);
                f.setRating(Integer.parseInt(line[4].trim()));
                if (!line[5].trim().isEmpty()) {
                    f.setFeedbackDate(LocalDateTime.parse(line[5].trim()));
                }
                f.setSourcePlatform(line[7]);
                result.add(f);
            }
        } catch (Exception e) {
            log.error("findAllFeedbacks[0]: ошибка чтения отзывов из CSV", e);
        }
        return result;
    }

    private Path resolveBaseDir() {
        String configuredDir = System.getProperty(Constants.CSV_DATA_DIR_KEY);
        String dir = (configuredDir == null || configuredDir.trim().isEmpty())
                ? Constants.DEFAULT_CSV_DATA_DIR
                : configuredDir.trim();
        return Paths.get(dir);
    }

    private void ensureFileWithHeader(Path file, String[] header) throws IOException {
        Path parent = file.getParent();
        if (parent != null && !Files.exists(parent)) {
            Files.createDirectories(parent);
        }
        if (!Files.exists(file)) {
            Files.createFile(file);
            appendRow(file, header);
        }
    }

    private void appendRow(Path file, String[] row) throws IOException {
        try (BufferedWriter bw = Files.newBufferedWriter(
                file,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND);
             CSVWriter writer = new CSVWriter(bw)) {
            writer.writeNext(row);
        }
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}