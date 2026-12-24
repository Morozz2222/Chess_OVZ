package ru.sfedu.chesssuccess.utils;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.log4j.Logger;

import java.util.Optional;

/**
 * Утилита сериализации и десериализации JSON на базе Jackson.
 */
public final class JsonUtils {

    private static final Logger log = Logger.getLogger(JsonUtils.class);
    private static final ObjectMapper MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private JsonUtils() {
        // Утилитарный класс
    }

    /**
     * Преобразует JSON-строку в Java-объект указанного типа.
     */
    public static <T> Optional<T> fromJson(String json, Class<T> clazz) {
        log.debug("fromJson[0]: разбор JSON в класс " + (clazz != null ? clazz.getSimpleName() : "null"));
        try {
            if (json == null || json.trim().isEmpty() || clazz == null) {
                log.error("fromJson[1]: пустой JSON или не указан целевой класс");
                return Optional.empty();
            }
            return Optional.ofNullable(MAPPER.readValue(json, clazz));
        } catch (Exception e) {
            log.error("fromJson[2]: ошибка десериализации JSON", e);
            return Optional.empty();
        }
    }

    /**
     * Преобразует Java-объект в JSON-строку.
     */
    public static Optional<String> toJson(Object value) {
        log.debug("toJson[0]: сериализация объекта в JSON");
        try {
            if (value == null) {
                log.error("toJson[1]: передан null для сериализации");
                return Optional.empty();
            }
            return Optional.of(MAPPER.writeValueAsString(value));
        } catch (Exception e) {
            log.error("toJson[2]: ошибка сериализации в JSON", e);
            return Optional.empty();
        }
    }
}