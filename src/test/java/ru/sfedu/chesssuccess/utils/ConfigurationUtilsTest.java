package ru.sfedu.chesssuccess.utils;

import org.junit.Test;
import ru.sfedu.chesssuccess.constants.Constants;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Тесты лабораторной работы «Настройка переменных окружения библиотеки»
 * для форматов .properties, .yml и .xml (включая List<String> и Map<Integer, String>).
 */
public class ConfigurationUtilsTest {

    @Test
    public void testPropertiesConfigurationPositive() {
        Optional<String> port = ConfigurationUtilProperties.getConfigurationEntry(Constants.ENV_SERVER_PORT);
        List<String> formats = ConfigurationUtilProperties.getListEntry(Constants.ENV_EVENT_FORMATS);
        Map<Integer, String> eventMap = ConfigurationUtilProperties.getMapEntry(Constants.ENV_EVENT_MAP);

        assertTrue(port.isPresent());
        assertEquals("8080", port.get());
        assertEquals(4, formats.size());
        assertTrue(formats.contains("Инклюзивный турнир"));
        assertEquals("Инклюзивный турнир", eventMap.get(101));
    }

    @Test
    public void testYmlConfigurationPositive() {
        Optional<String> port = ConfigurationUtilYml.getConfigurationEntry(Constants.ENV_SERVER_PORT);
        List<String> formats = ConfigurationUtilYml.getListEntry(Constants.ENV_EVENT_FORMATS);
        Map<Integer, String> eventMap = ConfigurationUtilYml.getMapEntry(Constants.ENV_EVENT_MAP);

        assertTrue(port.isPresent());
        assertEquals("8080", port.get());
        assertEquals(4, formats.size());
        assertEquals("Семейный шахматный турнир", eventMap.get(102));
    }

    @Test
    public void testXmlConfigurationPositive() {
        Optional<String> port = ConfigurationUtilXml.getConfigurationEntry("serverPort");
        List<String> formats = ConfigurationUtilXml.getListEntry("eventFormats");
        Map<Integer, String> eventMap = ConfigurationUtilXml.getMapEntry("eventMap");

        assertTrue(port.isPresent());
        assertEquals("8080", port.get());
        assertEquals(4, formats.size());
        assertEquals("Дистанционные соревнования", eventMap.get(103));
    }

    @Test
    public void testMissingKeyNegative() {
        assertFalse(ConfigurationUtilProperties.getConfigurationEntry("non.existent.key").isPresent());
        assertFalse(ConfigurationUtilYml.getConfigurationEntry("non.existent.key").isPresent());
        assertFalse(ConfigurationUtilXml.getConfigurationEntry("nonExistentTag").isPresent());
    }
}