package ru.sfedu.chesssuccess.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import org.apache.log4j.Logger;
import ru.sfedu.chesssuccess.constants.Constants;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Утилита загрузки переменных окружения из .yml файла (с поддержкой -D).
 */
public final class ConfigurationUtilYml {

    private static final Logger log = Logger.getLogger(ConfigurationUtilYml.class);
    private static final ObjectMapper YAML_MAPPER = new ObjectMapper(new YAMLFactory());

    private ConfigurationUtilYml() {
    }

    public static Optional<String> getConfigurationEntry(String key) {
        log.debug("getConfigurationEntry[0]: чтение параметра '" + key + "' из .yml");
        try {
            Map<String, Object> root = loadYamlMap();
            Object val = root.get(key);
            if (val == null) {
                log.error("getConfigurationEntry[1]: ключ '" + key + "' не найден в .yml");
                return Optional.empty();
            }
            return Optional.of(String.valueOf(val).trim());
        } catch (Exception e) {
            log.error("getConfigurationEntry[2]: ошибка чтения .yml", e);
            return Optional.empty();
        }
    }

    public static List<String> getListEntry(String key) {
        log.debug("getListEntry[0]: чтение списка '" + key + "' из .yml");
        try {
            Map<String, Object> root = loadYamlMap();
            Object raw = root.get(key);
            if (raw instanceof List<?>) {
                return ((List<?>) raw).stream()
                        .map(item -> String.valueOf(item).trim())
                        .collect(Collectors.toList());
            }
            return Collections.emptyList();
        } catch (Exception e) {
            log.error("getListEntry[1]: ошибка чтения списка из .yml", e);
            return Collections.emptyList();
        }
    }

    public static Map<Integer, String> getMapEntry(String key) {
        log.debug("getMapEntry[0]: чтение Map<Integer, String> '" + key + "' из .yml");
        Map<Integer, String> result = new LinkedHashMap<>();
        try {
            Map<String, Object> root = loadYamlMap();
            Object raw = root.get(key);
            if (raw instanceof Map<?, ?>) {
                for (Map.Entry<?, ?> entry : ((Map<?, ?>) raw).entrySet()) {
                    Integer mapKey = Integer.parseInt(String.valueOf(entry.getKey()).trim());
                    result.put(mapKey, String.valueOf(entry.getValue()).trim());
                }
            }
        } catch (Exception e) {
            log.error("getMapEntry[1]: ошибка чтения Map из .yml", e);
        }
        return result;
    }

    private static Map<String, Object> loadYamlMap() throws Exception {
        String customPath = System.getProperty(Constants.CONFIG_YML_KEY);
        String resolvedPath = (customPath == null || customPath.trim().isEmpty())
                ? Constants.DEFAULT_YML_PATH
                : customPath.trim();

        Path filePath = Paths.get(resolvedPath);
        if (Files.exists(filePath)) {
            try (InputStream is = Files.newInputStream(filePath)) {
                return YAML_MAPPER.readValue(is, new TypeReference<Map<String, Object>>() {});
            }
        }

        try (InputStream cpStream = ConfigurationUtilYml.class.getClassLoader()
                .getResourceAsStream(resolvedPath)) {
            if (cpStream != null) {
                return YAML_MAPPER.readValue(cpStream, new TypeReference<Map<String, Object>>() {});
            }
        }
        throw new IllegalStateException("Файл YAML-конфигурации не найден: " + resolvedPath);
    }
}