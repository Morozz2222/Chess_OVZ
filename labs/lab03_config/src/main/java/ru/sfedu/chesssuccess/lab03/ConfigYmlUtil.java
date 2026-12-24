package ru.sfedu.chesssuccess.lab03;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import org.apache.log4j.Logger;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.Optional;

// Чтение YAML-конфига через Jackson YAMLFactory
public final class ConfigYmlUtil {

    private static final Logger log = Logger.getLogger(ConfigYmlUtil.class);
    private static final ObjectMapper MAPPER = new ObjectMapper(new YAMLFactory());

    private ConfigYmlUtil() {
    }

    public static Optional<String> getValue(String key) {
        log.debug("getValue[0]: key=" + key);
        try {
            Path path = resolvePath();
            Map<String, Object> data = MAPPER.readValue(path.toFile(), new TypeReference<>() {});
            Object val = data.get(key);
            return val == null ? Optional.empty() : Optional.of(String.valueOf(val));
        } catch (Exception e) {
            log.error("getValue[1]: failed to read yml", e);
            return Optional.empty();
        }
    }

    private static Path resolvePath() {
        String custom = System.getProperty(ConfigConstants.YML_CONFIG_PATH);
        String target = (custom == null || custom.isBlank()) ? ConfigConstants.DEFAULT_YML_PATH : custom.trim();
        return Paths.get(target);
    }
}
