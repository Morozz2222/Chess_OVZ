package ru.sfedu.chesssuccess.lab03;

import org.apache.log4j.Logger;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;
import java.util.Properties;

// Чтение XML в формате java.util.Properties (loadFromXML)
public final class ConfigXmlUtil {

    private static final Logger log = Logger.getLogger(ConfigXmlUtil.class);

    private ConfigXmlUtil() {
    }

    public static Optional<String> getValue(String key) {
        log.debug("getValue[0]: key=" + key);
        try {
            Path path = resolvePath();
            Properties props = new Properties();
            try (InputStream in = Files.newInputStream(path)) {
                props.loadFromXML(in);
            }
            return Optional.ofNullable(props.getProperty(key));
        } catch (Exception e) {
            log.error("getValue[1]: failed to read xml", e);
            return Optional.empty();
        }
    }

    private static Path resolvePath() {
        String custom = System.getProperty(ConfigConstants.XML_CONFIG_PATH);
        String target = (custom == null || custom.isBlank()) ? ConfigConstants.DEFAULT_XML_PATH : custom.trim();
        return Paths.get(target);
    }
}
