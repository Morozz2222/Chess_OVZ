package ru.sfedu.chesssuccess.constants;

/**
 * Константы конфигурации, путей, статусов и ключей безопасности системы «Шах к успеху».
 */
public final class Constants {

    public static final String CONFIG_PROPERTIES_KEY = "ru.sfedu.chesssuccess.config";
    public static final String CONFIG_YML_KEY = "ru.sfedu.chesssuccess.config.yml";
    public static final String CONFIG_XML_KEY = "ru.sfedu.chesssuccess.config.xml";

    public static final String DEFAULT_PROPERTIES_PATH = "config/environment.properties";
    public static final String DEFAULT_YML_PATH = "config/environment.yml";
    public static final String DEFAULT_XML_PATH = "config/environment.xml";

    public static final String CSV_DATA_DIR_KEY = "ru.sfedu.chesssuccess.csv.dir";
    public static final String DEFAULT_CSV_DATA_DIR = "data/csv";

    public static final String SERVER_PORT_KEY = "ru.sfedu.chesssuccess.server.port";
    public static final int DEFAULT_SERVER_PORT = 8080;
    public static final int MAX_REQUEST_BODY_BYTES = 65536;

    // Ключи безопасности (передаются через -D при запуске JAR или берутся значения по умолчанию)
    public static final String COORDINATOR_API_KEY_PROP = "ru.sfedu.chesssuccess.api.key.coordinator";
    public static final String DEFAULT_COORDINATOR_API_KEY = "chess-coord-secret-2026";

    public static final String PSYCHOLOGIST_API_KEY_PROP = "ru.sfedu.chesssuccess.api.key.psychologist";
    public static final String DEFAULT_PSYCHOLOGIST_API_KEY = "chess-psych-secret-2026";

    public static final String COACH_API_KEY_PROP = "ru.sfedu.chesssuccess.api.key.coach";
    public static final String DEFAULT_COACH_API_KEY = "chess-coach-secret-2026";

    public static final String ADMIN_API_KEY_PROP = "ru.sfedu.chesssuccess.api.key.admin";
    public static final String DEFAULT_ADMIN_API_KEY = "chess-admin-secret-2026";

    public static final String API_KEY_HEADER = "X-Api-Key";
    public static final String DEFAULT_ACTOR = "system";

    public static final String STATUS_NEW = "NEW";
    public static final String DEFAULT_NO_SPECIAL_NEEDS = "Особых потребностей не указано";
    public static final String DEFAULT_DIETARY_RESTRICTIONS = "Не указано";

    private Constants() {
        // Утилитарный класс не должен инстанцироваться
    }

    public static final String ENV_CLUB_NAME = "ru.sfedu.chesssuccess.club.name";
    public static final String ENV_CSV_DIR = "ru.sfedu.chesssuccess.csv.dir";
    public static final String ENV_SERVER_PORT = "ru.sfedu.chesssuccess.server.port";
    public static final String ENV_EVENT_FORMATS = "ru.sfedu.chesssuccess.event.formats";
    public static final String ENV_EVENT_MAP = "ru.sfedu.chesssuccess.event.map";
}