package ru.sfedu.chesssuccess.lab04;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.type.CollectionType;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.apache.log4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class HistoryConverter {

    private static final Logger log = Logger.getLogger(HistoryConverter.class);
    private static final ObjectMapper MAPPER = createMapper();

    private HistoryConverter() {
    }

    private static ObjectMapper createMapper() {
        ObjectMapper mapper = new ObjectMapper();
        // Подключаем JavaTimeModule, чтобы Instant корректно уходил в JSON
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return mapper;
    }

    // Метод из методички: преобразуем список JSON-мап обратно в типизированный список объектов
    public static <T> List<T> jsonArrayToObjectList(List> map, Class<T> tClass) {
        try {
            CollectionType listType = MAPPER.getTypeFactory()
                    .constructCollectionType(ArrayList.class, tClass);
            return MAPPER.convertValue(map, listType);
        } catch (Exception ex) {
            log.error("jsonArrayToObjectList failed", ex);
            throw new ClassCastException(ex.getMessage());
        }
    }

    // Обратное преобразование: сущность -> Map для записи в документ MongoDB/JSON
    @SuppressWarnings("unchecked")
    public static Map<String, Object> objectToJsonMap(Object entity) {
        try {
            return MAPPER.convertValue(entity, Map.class);
        } catch (Exception ex) {
            log.error("objectToJsonMap failed", ex);
            throw new IllegalStateException("Cannot serialize entity to JSON map", ex);
        }
    }

    public static String toJsonLine(HistoryContent record) throws Exception {
        return MAPPER.writeValueAsString(record);
    }
}
