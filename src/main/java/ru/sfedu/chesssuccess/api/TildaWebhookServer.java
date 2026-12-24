package ru.sfedu.chesssuccess.api;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.apache.log4j.Logger;
import ru.sfedu.chesssuccess.constants.Constants;
import ru.sfedu.chesssuccess.dto.TournamentRegistrationRequest;
import ru.sfedu.chesssuccess.model.Achievement;
import ru.sfedu.chesssuccess.model.Feedback;
import ru.sfedu.chesssuccess.model.PsychologistNote;
import ru.sfedu.chesssuccess.model.Registration;
import ru.sfedu.chesssuccess.security.Role;
import ru.sfedu.chesssuccess.utils.JsonUtils;
import ru.sfedu.chesssuccess.utils.SecurityUtils;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * HTTP-сервер экосистемы «Шах к успеху»: отдача портала, приём заявок и ролевой API.
 */
public class TildaWebhookServer {

    private static final Logger log = Logger.getLogger(TildaWebhookServer.class);

    private final HttpServer server;
    private final TournamentRegistrationService registrationService;
    private final ClubEcosystemService ecosystemService;

    public TildaWebhookServer(int port, TournamentRegistrationService registrationService) throws IOException {
        this(port, registrationService, new ClubEcosystemService());
    }

    public TildaWebhookServer(int port,
                              TournamentRegistrationService registrationService,
                              ClubEcosystemService ecosystemService) throws IOException {
        this.registrationService = registrationService;
        this.ecosystemService = ecosystemService;
        this.server = HttpServer.create(new InetSocketAddress(port), 0);
        this.server.createContext("/", this::handleIndexPage);
        this.server.createContext("/api/auth/role", this::handleAuthCheck);
        this.server.createContext("/api/register-tournament", this::handleRegisterTournament);
        this.server.createContext("/api/registrations", this::handleGetRegistrations);
        this.server.createContext("/api/achievements", this::handleAchievements);
        this.server.createContext("/api/psychologist-notes", this::handlePsychologistNotes);
        this.server.createContext("/api/feedbacks", this::handleFeedbacks);
        this.server.setExecutor(null);
    }

    public void start() {
        log.debug("start[0]: запуск HTTP-сервера экосистемы");
        server.start();
        log.info("start[1]: портал и API доступны на http://localhost:" + server.getAddress().getPort());
    }

    public void stop(int delaySeconds) {
        log.debug("stop[0]: остановка HTTP-сервера");
        server.stop(delaySeconds);
        log.info("stop[1]: сервер остановлен");
    }

    private void handleIndexPage(HttpExchange exchange) {
        try {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendJsonResponse(exchange, 405, createResponseMap("error", "Разрешён только метод GET"));
                return;
            }
            try (InputStream htmlStream = getClass().getClassLoader().getResourceAsStream("web/index.html")) {
                if (htmlStream == null) {
                    log.error("handleIndexPage[0]: файл web/index.html не найден в classpath");
                    sendJsonResponse(exchange, 404, createResponseMap("error", "Страница web/index.html не найдена"));
                    return;
                }
                byte[] htmlBytes = htmlStream.readAllBytes();
                exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
                exchange.sendResponseHeaders(200, htmlBytes.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(htmlBytes);
                }
            }
        } catch (Exception e) {
            log.error("handleIndexPage[1]: ошибка отдачи страницы", e);
            sendSafe500(exchange);
        }
    }

    private void handleAuthCheck(HttpExchange exchange) {
        try {
            applyCorsHeaders(exchange);
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                exchange.close();
                return;
            }
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendJsonResponse(exchange, 405, createResponseMap("error", "Разрешён только метод GET"));
                return;
            }
            Role callerRole = authenticateRole(exchange);
            if (callerRole == Role.PUBLIC) {
                log.error("handleAuthCheck[0]: неверный ключ доступа");
                sendJsonResponse(exchange, 401, createResponseMap("error", "Неверный ключ доступа"));
                return;
            }
            Map<String, Object> response = new HashMap<>();
            response.put("status", "OK");
            response.put("role", callerRole.name());
            sendJsonResponse(exchange, 200, response);
        } catch (Exception e) {
            log.error("handleAuthCheck[1]: ошибка проверки роли", e);
            sendSafe500(exchange);
        }
    }

    private void handleRegisterTournament(HttpExchange exchange) {
        try {
            applyCorsHeaders(exchange);
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                exchange.close();
                return;
            }
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendJsonResponse(exchange, 405, createResponseMap("error", "Разрешён только метод POST"));
                return;
            }

            String bodyText = readRequestBody(exchange);
            Optional<TournamentRegistrationRequest> parsedOpt =
                    JsonUtils.fromJson(bodyText, TournamentRegistrationRequest.class);
            if (parsedOpt.isEmpty()) {
                sendJsonResponse(exchange, 400, createResponseMap("error", "Некорректный формат JSON"));
                return;
            }

            TournamentRegistrationRequest req = parsedOpt.get();
            log.debug("handleRegisterTournament[0]: заявка от child="
                    + SecurityUtils.maskFullName(req.getChildFullName())
                    + ", phone=" + SecurityUtils.maskPhone(req.getParentPhone()));

            long childId = registrationService.nextChildId();
            long eventId = resolveEventId(req.getEventTitle());
            Optional<Registration> created = registrationService.createRegistration(req, childId, eventId);

            if (created.isPresent()) {
                Registration reg = created.get();
                Map<String, Object> response = new HashMap<>();
                response.put("status", "OK");
                response.put("registrationId", reg.getId());
                response.put("childId", reg.getChildId());
                response.put("eventId", reg.getEventId());
                response.put("message", "Заявка принята и карта доступности сохранена");
                sendJsonResponse(exchange, 200, response);
            } else {
                sendJsonResponse(exchange, 400, createResponseMap("error",
                        "Проверьте ФИО ребёнка и корректный номер телефона (от 7 цифр)"));
            }
        } catch (IllegalArgumentException sizeEx) {
            log.error("handleRegisterTournament[1]: превышен размер запроса", sizeEx);
            sendSafeError(exchange, 413, "Превышен допустимый размер запроса");
        } catch (Exception e) {
            log.error("handleRegisterTournament[2]: ошибка обработки заявки", e);
            sendSafe500(exchange);
        }
    }

    private void handleGetRegistrations(HttpExchange exchange) {
        try {
            applyCorsHeaders(exchange);
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                exchange.close();
                return;
            }
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendJsonResponse(exchange, 405, createResponseMap("error", "Разрешён только метод GET"));
                return;
            }

            Role callerRole = authenticateRole(exchange);
            if (callerRole != Role.COORDINATOR && callerRole != Role.ADMIN) {
                log.error("handleGetRegistrations[0]: отказ доступа для роли " + callerRole);
                sendJsonResponse(exchange, 401, createResponseMap("error",
                        "Доступ запрещён. Требуется ключ координатора НКО"));
                return;
            }

            List<Registration> registrations = registrationService.getAllRegistrations();
            long accompanimentCount = registrationService.countAccompanimentRequired();
            List<Object> items = new ArrayList<>();
            for (Registration reg : registrations) {
                Map<String, Object> item = new HashMap<>();
                item.put("id", reg.getId());
                item.put("childId", reg.getChildId());
                item.put("eventId", reg.getEventId());
                item.put("specialNeeds", reg.getSpecialNeeds());
                item.put("needsAccompaniment", reg.isNeedsAccompaniment());
                item.put("status", reg.getStatus());
                item.put("createdAt", reg.getCreatedAt() != null ? reg.getCreatedAt().toString() : "");
                items.add(item);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("status", "OK");
            response.put("totalRegistrations", registrations.size());
            response.put("accompanimentRequiredCount", accompanimentCount);
            response.put("registrations", items);
            sendJsonResponse(exchange, 200, response);
        } catch (Exception e) {
            log.error("handleGetRegistrations[1]: ошибка сводки заявок", e);
            sendSafe500(exchange);
        }
    }

    private void handleAchievements(HttpExchange exchange) {
        try {
            applyCorsHeaders(exchange);
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                exchange.close();
                return;
            }

            if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                List<Achievement> list = ecosystemService.getAllAchievements();
                List<Object> items = new ArrayList<>();
                for (Achievement a : list) {
                    Map<String, Object> m = new HashMap<>();
                    m.put("id", a.getId());
                    m.put("childId", a.getChildId());
                    m.put("type", a.getType());
                    m.put("description", a.getDescription());
                    m.put("achievementDate", a.getAchievementDate() != null ? a.getAchievementDate().toString() : "");
                    m.put("level", a.getLevel());
                    m.put("verifiedBy", a.getVerifiedBy());
                    items.add(m);
                }
                Map<String, Object> resp = new HashMap<>();
                resp.put("status", "OK");
                resp.put("achievements", items);
                sendJsonResponse(exchange, 200, resp);
                return;
            }

            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                Role callerRole = authenticateRole(exchange);
                if (!SecurityUtils.canManageAchievements(callerRole)) {
                    log.error("handleAchievements[0]: попытка записи достижения без прав, роль=" + callerRole);
                    sendJsonResponse(exchange, 403, createResponseMap("error",
                            "Добавление и верификация достижений доступны только тренеру или координатору"));
                    return;
                }

                String body = readRequestBody(exchange);
                @SuppressWarnings("unchecked")
                Map<String, Object> data = JsonUtils.fromJson(body, Map.class).orElse(new HashMap<>());
                long childId = parseLongSafe(data.get("childId"), 1001L);
                String type = String.valueOf(data.getOrDefault("type", ""));
                String description = String.valueOf(data.getOrDefault("description", ""));
                String level = String.valueOf(data.getOrDefault("level", "Клубный уровень"));
                String verifiedBy = String.valueOf(data.getOrDefault("verifiedBy", "Судейская коллегия"));

                Optional<Achievement> created = ecosystemService.addAchievement(
                        callerRole, childId, type, description, level, verifiedBy
                );
                if (created.isPresent()) {
                    sendJsonResponse(exchange, 200, createResponseMap("OK", "Достижение верифицировано и добавлено"));
                } else {
                    sendJsonResponse(exchange, 400, createResponseMap("error", "Укажите категорию и описание достижения"));
                }
                return;
            }

            sendJsonResponse(exchange, 405, createResponseMap("error", "Метод не поддерживается"));
        } catch (Exception e) {
            log.error("handleAchievements[1]: ошибка в портфолио", e);
            sendSafe500(exchange);
        }
    }

    private void handlePsychologistNotes(HttpExchange exchange) {
        try {
            applyCorsHeaders(exchange);
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                exchange.close();
                return;
            }

            Role callerRole = authenticateRole(exchange);
            if (callerRole != Role.PSYCHOLOGIST) {
                log.error("handlePsychologistNotes[0]: блокировка доступа к закрытому контуру, роль=" + callerRole);
                sendJsonResponse(exchange, 403, createResponseMap("error",
                        "152-ФЗ: Доступ к медико-психологическим записям разрешён только психологу"));
                return;
            }

            if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                List<PsychologistNote> notes = ecosystemService.getPsychologistNotesForRole(callerRole);
                List<Object> items = new ArrayList<>();
                for (PsychologistNote n : notes) {
                    Map<String, Object> m = new HashMap<>();
                    m.put("id", n.getId());
                    m.put("childId", n.getChildId());
                    m.put("moodLevel", n.getMoodLevel());
                    m.put("noteText", n.getNoteText());
                    m.put("recommendations", n.getRecommendations());
                    m.put("cognitiveTestResults", n.getCognitiveTestResults());
                    m.put("nextSessionPlan", n.getNextSessionPlan());
                    items.add(m);
                }
                Map<String, Object> resp = new HashMap<>();
                resp.put("status", "OK");
                resp.put("notes", items);
                sendJsonResponse(exchange, 200, resp);
                return;
            }

            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                String body = readRequestBody(exchange);
                @SuppressWarnings("unchecked")
                Map<String, Object> data = JsonUtils.fromJson(body, Map.class).orElse(new HashMap<>());
                long childId = parseLongSafe(data.get("childId"), 1001L);
                int moodLevel = (int) parseLongSafe(data.get("moodLevel"), 8L);
                String noteText = String.valueOf(data.getOrDefault("noteText", ""));
                String recommendations = String.valueOf(data.getOrDefault("recommendations", ""));
                String cognitiveTestResults = String.valueOf(data.getOrDefault("cognitiveTestResults", ""));
                String nextSessionPlan = String.valueOf(data.getOrDefault("nextSessionPlan", ""));

                Optional<PsychologistNote> created = ecosystemService.addPsychologistNote(
                        callerRole, childId, 501L, noteText, moodLevel,
                        recommendations, cognitiveTestResults, nextSessionPlan
                );
                if (created.isPresent()) {
                    sendJsonResponse(exchange, 200, createResponseMap("OK", "Конфиденциальная запись сохранена"));
                } else {
                    sendJsonResponse(exchange, 400, createResponseMap("error", "Заполните текст наблюдения"));
                }
                return;
            }

            sendJsonResponse(exchange, 405, createResponseMap("error", "Метод не поддерживается"));
        } catch (Exception e) {
            log.error("handlePsychologistNotes[1]: ошибка контура психолога", e);
            sendSafe500(exchange);
        }
    }

    private void handleFeedbacks(HttpExchange exchange) {
        try {
            applyCorsHeaders(exchange);
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                exchange.close();
                return;
            }

            if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                List<Feedback> list = ecosystemService.getAllFeedbacks();
                List<Object> items = new ArrayList<>();
                for (Feedback f : list) {
                    Map<String, Object> m = new HashMap<>();
                    m.put("id", f.getId());
                    m.put("authorName", f.isAnonymous() ? "Анонимный пользователь" : f.getAuthorName());
                    m.put("reviewText", f.getReviewText());
                    m.put("rating", f.getRating());
                    m.put("isAnonymous", f.isAnonymous());
                    m.put("sourcePlatform", f.getSourcePlatform());
                    items.add(m);
                }
                Map<String, Object> resp = new HashMap<>();
                resp.put("status", "OK");
                resp.put("feedbacks", items);
                sendJsonResponse(exchange, 200, resp);
                return;
            }

            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                String body = readRequestBody(exchange);
                @SuppressWarnings("unchecked")
                Map<String, Object> data = JsonUtils.fromJson(body, Map.class).orElse(new HashMap<>());
                String authorName = String.valueOf(data.getOrDefault("authorName", ""));
                String reviewText = String.valueOf(data.getOrDefault("reviewText", ""));
                int rating = (int) parseLongSafe(data.get("rating"), 5L);
                boolean isAnonymous = Boolean.parseBoolean(String.valueOf(data.getOrDefault("isAnonymous", false)));

                Optional<Feedback> created = ecosystemService.addFeedback(authorName, reviewText, rating, isAnonymous);
                if (created.isPresent()) {
                    sendJsonResponse(exchange, 200, createResponseMap("OK", "Спасибо за отзыв!"));
                } else {
                    sendJsonResponse(exchange, 400, createResponseMap("error", "Напишите текст отзыва"));
                }
                return;
            }

            sendJsonResponse(exchange, 405, createResponseMap("error", "Метод не поддерживается"));
        } catch (Exception e) {
            log.error("handleFeedbacks[0]: ошибка обработки отзывов", e);
            sendSafe500(exchange);
        }
    }

    private String readRequestBody(HttpExchange exchange) throws IOException {
        try (InputStream requestBody = exchange.getRequestBody()) {
            byte[] bytes = requestBody.readNBytes(Constants.MAX_REQUEST_BODY_BYTES + 1);
            if (bytes.length > Constants.MAX_REQUEST_BODY_BYTES) {
                throw new IllegalArgumentException("Request body exceeds limit");
            }
            return new String(bytes, StandardCharsets.UTF_8);
        }
    }

    private long parseLongSafe(Object raw, long defaultValue) {
        if (raw == null) {
            return defaultValue;
        }
        try {
            return Long.parseLong(String.valueOf(raw).trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private void applyCorsHeaders(HttpExchange exchange) {
        Headers headers = exchange.getResponseHeaders();
        headers.set("Access-Control-Allow-Origin", "*");
        headers.set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        headers.set("Access-Control-Allow-Headers", "Content-Type, X-Api-Key");
    }

    private Role authenticateRole(HttpExchange exchange) {
        String providedKey = exchange.getRequestHeaders().getFirst(Constants.API_KEY_HEADER);
        if (providedKey == null || providedKey.trim().isEmpty()) {
            return Role.PUBLIC;
        }
        String trimmedKey = providedKey.trim();

        String coordKey = System.getProperty(Constants.COORDINATOR_API_KEY_PROP, Constants.DEFAULT_COORDINATOR_API_KEY);
        String psychKey = System.getProperty(Constants.PSYCHOLOGIST_API_KEY_PROP, Constants.DEFAULT_PSYCHOLOGIST_API_KEY);
        String coachKey = System.getProperty(Constants.COACH_API_KEY_PROP, Constants.DEFAULT_COACH_API_KEY);
        String adminKey = System.getProperty(Constants.ADMIN_API_KEY_PROP, Constants.DEFAULT_ADMIN_API_KEY);

        if (SecurityUtils.constantTimeEquals(coordKey, trimmedKey)) {
            return Role.COORDINATOR;
        }
        if (SecurityUtils.constantTimeEquals(psychKey, trimmedKey)) {
            return Role.PSYCHOLOGIST;
        }
        if (SecurityUtils.constantTimeEquals(coachKey, trimmedKey)) {
            return Role.COACH;
        }
        if (SecurityUtils.constantTimeEquals(adminKey, trimmedKey)) {
            return Role.ADMIN;
        }
        return Role.PUBLIC;
    }

    private long resolveEventId(String eventTitle) {
        if (eventTitle == null) {
            return 100L;
        }
        String normalized = eventTitle.trim().toLowerCase(Locale.ROOT);
        if (normalized.contains("инклюзив")) {
            return 101L;
        }
        if (normalized.contains("семейн")) {
            return 102L;
        }
        if (normalized.contains("дистанц")) {
            return 103L;
        }
        return 100L;
    }

    private void sendJsonResponse(HttpExchange exchange, int statusCode, Map<String, Object> payload) throws IOException {
        String json = JsonUtils.toJson(payload).orElse("{\"status\":\"error\"}");
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private void sendSafe500(HttpExchange exchange) {
        sendSafeError(exchange, 500, "Внутренняя ошибка сервера");
    }

    private void sendSafeError(HttpExchange exchange, int statusCode, String message) {
        try {
            sendJsonResponse(exchange, statusCode, createResponseMap("error", message));
        } catch (IOException ioEx) {
            log.error("sendSafeError[0]: ошибка отправки ответа " + statusCode, ioEx);
        }
    }

    private Map<String, Object> createResponseMap(String status, String message) {
        Map<String, Object> map = new HashMap<>();
        map.put("status", status);
        map.put("message", message);
        return map;
    }
}