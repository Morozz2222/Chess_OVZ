package ru.sfedu.chesssuccess.utils;

import org.apache.log4j.Logger;
import ru.sfedu.chesssuccess.constants.Constants;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;
import java.util.stream.Collectors;

/**
 * Утилита загрузки переменных окружения из .properties файла (с поддержкой -D).
 */
public final class ConfigurationUtilProperties {

    private static final Logger log = Logger.getLogger(ConfigurationUtilProperties.class);

    private ConfigurationUtilProperties() {
    }

    public static Optional<String> getConfigurationEntry(String key) {
        log.debug("getConfigurationEntry[0]: чтение параметра '" + key + "' из .properties");
        try {
            Properties props = loadProperties();
            String value = props.getProperty(key);
            if (value == null) {
                log.error("getConfigurationEntry[1]: ключ '" + key + "' не найден");
                return Optional.empty();
            }
            return Optional.of(value.trim());
        } catch (Exception e) {
            log.error("getConfigurationEntry[2]: ошибка чтения .properties", e);
            return Optional.empty();
        }
    }

    public static List<String> getListEntry(String key) {
        log.debug("getListEntry[0]: чтение списка '" + key + "' из .properties");
        try {
            Optional<String> raw = getConfigurationEntry(key);
            if (raw.isEmpty() || raw.get().isEmpty()) {
                return Collections.emptyList();
            }
            return Arrays.stream(raw.get().split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("getListEntry[1]: ошибка разбора списка из .properties", e);
            return Collections.emptyList();
        }
    }

    public static Map<Integer, String> getMapEntry(String key) {
        log.debug("getMapEntry[0]: чтение Map<Integer, String> '" + key + "' из .properties");
        Map<Integer, String> result = new LinkedHashMap<>();
        try {
            Optional<String> raw = getConfigurationEntry(key);
            if (raw.isEmpty() || raw.get().isEmpty()) {
                return result;
            }
            for (String pair : raw.get().split(",")) {
                String[] parts = pair.split(":", 2);
                if (parts.length == 2) {
                    result.put(Integer.parseInt(parts[0].trim()), parts[1].trim());
                }
            }
        } catch (Exception e) {
            log.error("getMapEntry[1]: ошибка разбора Map из .properties", e);
        }
        return result;
    }

    private static Properties loadProperties() throws Exception {
        String customPath = System.getProperty(Constants.CONFIG_PROPERTIES_KEY);
        String resolvedPath = (customPath == null || customPath.trim().isEmpty())
                ? Constants.DEFAULT_PROPERTIES_PATH
                : customPath.trim();

        Properties properties = new Properties();
        Path filePath = Paths.get(resolvedPath);
        if (Files.exists(filePath)) {
            try (InputStreamReader reader = new InputStreamReader(
                    Files.newInputStream(filePath), StandardCharsets.UTF_8)) {
                properties.load(reader);
                return properties;
            }
        }

        try (InputStream cpStream = ConfigurationUtilProperties.class.getClassLoader()
                .getResourceAsStream(resolvedPath)) {
            if (cpStream != null) {
                try (InputStreamReader reader = new InputStreamReader(cpStream, StandardCharsets.UTF_8)) {
                    properties.load(reader);
                    return properties;
                }
            }
        }
        throw new IllegalStateException("Файл конфигурации не найден: " + resolvedPath);
    }
}