package ru.sfedu.chesssuccess.lab03;

import org.apache.log4j.Logger;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;
import java.util.Properties;

// Чтение параметров из классического .properties файла
public final class ConfigPropertiesUtil {

    private static final Logger log = Logger.getLogger(ConfigPropertiesUtil.class);

    private ConfigPropertiesUtil() {
    }

    public static Optional<String> getValue(String key) {
        log.debug("getValue[0]: key=" + key);
        try {
            Path path = resolvePath();
            Properties props = new Properties();
            // Закрываем поток через try-with-resources, чтобы не держать дескриптор файла
            try (InputStream in = Files.newInputStream(path)) {
                props.load(in);
            }
            return Optional.ofNullable(props.getProperty(key));
        } catch (Exception e) {
            log.error("getValue[1]: failed to read properties", e);
            return Optional.empty();
        }
    }

    private static Path resolvePath() {
        String custom = System.getProperty(ConfigConstants.PROP_CONFIG_PATH);
        String target = (custom == null || custom.isBlank()) ? ConfigConstants.DEFAULT_PROP_PATH : custom.trim();
        return Paths.get(target);
    }
}
