package ru.sfedu.chesssuccess.api;

import org.apache.log4j.Logger;
import ru.sfedu.chesssuccess.model.Achievement;
import ru.sfedu.chesssuccess.model.Feedback;
import ru.sfedu.chesssuccess.model.PsychologistNote;
import ru.sfedu.chesssuccess.security.Role;
import ru.sfedu.chesssuccess.utils.SecurityUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * Сервис экосистемы клуба: портфолио достижений, закрытый контур психолога и отзывы.
 */
public class ClubEcosystemService {

    private static final Logger log = Logger.getLogger(ClubEcosystemService.class);

    private final IDataProvider dataProvider;
    private final AtomicLong achId;
    private final AtomicLong noteId;
    private final AtomicLong fbId;

    public ClubEcosystemService() {
        this(new DataProviderCsv());
    }

    public ClubEcosystemService(IDataProvider dataProvider) {
        this.dataProvider = dataProvider;
        seedInitialDemoDataIfEmpty();
        long maxAch = dataProvider.findAllAchievements().stream().mapToLong(Achievement::getId).max().orElse(9L);
        long maxNote = dataProvider.findAllPsychologistNotes().stream().mapToLong(PsychologistNote::getId).max().orElse(9L);
        long maxFb = dataProvider.findAllFeedbacks().stream().mapToLong(Feedback::getId).max().orElse(9L);
        this.achId = new AtomicLong(Math.max(10L, maxAch + 1L));
        this.noteId = new AtomicLong(Math.max(10L, maxNote + 1L));
        this.fbId = new AtomicLong(Math.max(10L, maxFb + 1L));
    }

    /**
     * Добавляет новое достижение в портфолио (доступно ролям COACH, COORDINATOR, ADMIN).
     */
    public Optional<Achievement> addAchievement(Role callerRole,
                                                long childId,
                                                String type,
                                                String description,
                                                String level,
                                                String verifiedBy) {
        log.debug("addAchievement[0]: попытка добавления достижения ролью " + callerRole);
        try {
            if (!SecurityUtils.canManageAchievements(callerRole)) {
                log.error("addAchievement[1]: отказ доступа к изменению портфолио для роли " + callerRole);
                return Optional.empty();
            }
            if (isBlank(type) || isBlank(description)) {
                log.error("addAchievement[2]: не указан тип или описание достижения");
                return Optional.empty();
            }
            Achievement achievement = new Achievement();
            long newId = achId.getAndIncrement();
            achievement.setId(newId);
            achievement.setChildId(childId);
            achievement.setType(type.trim());
            achievement.setDescription(description.trim());
            achievement.setAchievementDate(LocalDate.now());
            achievement.setDocumentLink("https://chess-club-success.tilda.ws/cert/" + newId);
            achievement.setLevel(isBlank(level) ? "Клубный уровень" : level.trim());
            achievement.setVerifiedBy(isBlank(verifiedBy) ? "Судейская коллегия клуба" : verifiedBy.trim());

            if (!dataProvider.saveAchievement(achievement)) {
                return Optional.empty();
            }
            log.info("addAchievement[3]: достижение добавлено, id=" + achievement.getId());
            return Optional.of(achievement);
        } catch (Exception e) {
            log.error("addAchievement[4]: ошибка добавления достижения", e);
            return Optional.empty();
        }
    }

    public List<Achievement> getAllAchievements() {
        try {
            return dataProvider.findAllAchievements();
        } catch (Exception e) {
            log.error("getAllAchievements[0]: ошибка получения портфолио", e);
            return Collections.emptyList();
        }
    }

    /**
     * Сохраняет конфиденциальное наблюдение психолога (строго роль PSYCHOLOGIST).
     */
    public Optional<PsychologistNote> addPsychologistNote(Role callerRole,
                                                          long childId,
                                                          long psychologistId,
                                                          String noteText,
                                                          int moodLevel,
                                                          String recommendations,
                                                          String cognitiveTestResults,
                                                          String nextSessionPlan) {
        log.debug("addPsychologistNote[0]: попытка записи в контур психолога ролью " + callerRole);
        try {
            if (callerRole != Role.PSYCHOLOGIST) {
                log.error("addPsychologistNote[1]: отказ доступа (152-ФЗ), роль=" + callerRole);
                return Optional.empty();
            }
            if (isBlank(noteText)) {
                log.error("addPsychologistNote[2]: пустой текст наблюдения");
                return Optional.empty();
            }
            PsychologistNote note = new PsychologistNote();
            note.setId(noteId.getAndIncrement());
            note.setChildId(childId);
            note.setPsychologistId(psychologistId);
            note.setNoteDate(LocalDateTime.now());
            note.setNoteText(noteText.trim());
            note.setMoodLevel(Math.max(1, Math.min(10, moodLevel)));
            note.setRecommendations(isBlank(recommendations)
                    ? "Продолжать адаптивные занятия в щадящем темпе"
                    : recommendations.trim());
            note.setCognitiveTestResults(isBlank(cognitiveTestResults)
                    ? "Положительная динамика концентрации"
                    : cognitiveTestResults.trim());
            note.setNextSessionPlan(isBlank(nextSessionPlan)
                    ? "Тактические этюды 15 минут с визуальным таймером"
                    : nextSessionPlan.trim());
            note.setConfidential(true);

            if (!dataProvider.savePsychologistNote(note)) {
                return Optional.empty();
            }
            log.info("addPsychologistNote[3]: конфиденциальная запись сохранена, id=" + note.getId());
            return Optional.of(note);
        } catch (Exception e) {
            log.error("addPsychologistNote[4]: ошибка сохранения заметки психолога", e);
            return Optional.empty();
        }
    }

    public List<PsychologistNote> getPsychologistNotesForRole(Role callerRole) {
        log.debug("getPsychologistNotesForRole[0]: запрос заметок для роли " + callerRole);
        try {
            return dataProvider.findAllPsychologistNotes()
                    .stream()
                    .map(note -> SecurityUtils.filterNoteByRole(note, callerRole))
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("getPsychologistNotesForRole[1]: ошибка чтения заметок психолога", e);
            return Collections.emptyList();
        }
    }

    public Optional<Feedback> addFeedback(String authorName, String reviewText, int rating, boolean isAnonymous) {
        log.debug("addFeedback[0]: публикация отзыва, isAnonymous=" + isAnonymous);
        try {
            if (isBlank(reviewText)) {
                log.error("addFeedback[1]: пустой текст отзыва");
                return Optional.empty();
            }
            Feedback fb = new Feedback();
            fb.setId(fbId.getAndIncrement());
            fb.setTargetPersonId(1L);
            fb.setAnonymous(isAnonymous);
            fb.setAuthorName(isAnonymous || isBlank(authorName) ? "Анонимный пользователь" : authorName.trim());
            fb.setReviewText(reviewText.trim());
            fb.setRating(Math.max(1, Math.min(5, rating)));
            fb.setFeedbackDate(LocalDateTime.now());
            fb.setSourcePlatform("Web-портал Шах к успеху");

            if (!dataProvider.saveFeedback(fb)) {
                return Optional.empty();
            }
            log.info("addFeedback[2]: отзыв сохранён, id=" + fb.getId());
            return Optional.of(fb);
        } catch (Exception e) {
            log.error("addFeedback[3]: ошибка сохранения отзыва", e);
            return Optional.empty();
        }
    }

    public List<Feedback> getAllFeedbacks() {
        try {
            return dataProvider.findAllFeedbacks();
        } catch (Exception e) {
            log.error("getAllFeedbacks[0]: ошибка получения отзывов", e);
            return Collections.emptyList();
        }
    }

    private void seedInitialDemoDataIfEmpty() {
        try {
            if (dataProvider.findAllAchievements().isEmpty()) {
                Achievement a1 = new Achievement();
                a1.setId(1L);
                a1.setChildId(1001L);
                a1.setType("Турнирная награда");
                a1.setDescription("1 место в инклюзивном турнире Ростовской области (категория А)");
                a1.setAchievementDate(LocalDate.now().minusDays(12));
                a1.setDocumentLink("https://chess-club-success.tilda.ws/cert/1");
                a1.setLevel("Региональный уровень");
                a1.setVerifiedBy("Главный судья Александр");
                dataProvider.saveAchievement(a1);

                Achievement a2 = new Achievement();
                a2.setId(2L);
                a2.setChildId(1002L);
                a2.setType("Когнитивный прогресс");
                a2.setDescription("Устойчивое удержание концентрации 35 минут, освоение базовых матовых конструкций");
                a2.setAchievementDate(LocalDate.now().minusDays(5));
                a2.setDocumentLink("https://chess-club-success.tilda.ws/cert/2");
                a2.setLevel("Клубная аттестация");
                a2.setVerifiedBy("Клинический психолог Виктория");
                dataProvider.saveAchievement(a2);
            }

            if (dataProvider.findAllPsychologistNotes().isEmpty()) {
                PsychologistNote note = new PsychologistNote();
                note.setId(1L);
                note.setChildId(1001L);
                note.setPsychologistId(501L);
                note.setNoteDate(LocalDateTime.now().minusDays(2));
                note.setNoteText("Снижение тревожности при смене соперника, уверенно использует карточки подсказок");
                note.setMoodLevel(9);
                note.setRecommendations("Сохранить тихую зону перед партией и 5-минутный перерыв между турами");
                note.setCognitiveTestResults("Объём произвольного внимания +22% за 2 месяца");
                note.setNextSessionPlan("Парная командная задача с тьютором");
                note.setConfidential(true);
                dataProvider.savePsychologistNote(note);
            }

            if (dataProvider.findAllFeedbacks().isEmpty()) {
                Feedback fb = new Feedback();
                fb.setId(1L);
                fb.setTargetPersonId(1L);
                fb.setAnonymous(false);
                fb.setAuthorName("Елена, мама участника");
                fb.setReviewText("Очень бережная атмосфера! Сын впервые спокойно отыграл все 4 тура без перегрузки.");
                fb.setRating(5);
                fb.setFeedbackDate(LocalDateTime.now().minusDays(3));
                fb.setSourcePlatform("ВКонтакте / Сайт клуба");
                dataProvider.saveFeedback(fb);
            }
        } catch (Exception e) {
            log.error("seedInitialDemoDataIfEmpty[0]: ошибка инициализации стартовых данных", e);
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}