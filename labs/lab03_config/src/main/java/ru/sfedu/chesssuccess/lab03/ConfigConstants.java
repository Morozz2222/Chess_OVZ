package ru.sfedu.chesssuccess.lab03;

// Имена JVM-свойств (-D) и пути по умолчанию для трёх форматов конфигурации
public final class ConfigConstants {

    public static final String PROP_CONFIG_PATH = "ru.sfedu.chesssuccess.config.prop";
    public static final String YML_CONFIG_PATH = "ru.sfedu.chesssuccess.config.yml";
    public static final String XML_CONFIG_PATH = "ru.sfedu.chesssuccess.config.xml";

    public static final String DEFAULT_PROP_PATH = "config/env.properties";
    public static final String DEFAULT_YML_PATH = "config/env.yml";
    public static final String DEFAULT_XML_PATH = "config/env.xml";

    private ConfigConstants() {
    }
}
