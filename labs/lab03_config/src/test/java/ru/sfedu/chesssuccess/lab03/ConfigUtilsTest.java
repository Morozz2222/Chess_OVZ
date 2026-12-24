package ru.sfedu.chesssuccess.lab03;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class ConfigUtilsTest {

    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();

    @Test
    public void testPropertiesAndXmlAndYmlPositive() throws Exception {
        Path propFile = tempFolder.newFile("env.properties").toPath();
        Files.writeString(propFile, "db.name=chess_db\n", StandardCharsets.UTF_8);
        System.setProperty(ConfigConstants.PROP_CONFIG_PATH, propFile.toString());
        assertEquals(Optional.of("chess_db"), ConfigPropertiesUtil.getValue("db.name"));

        Path ymlFile = tempFolder.newFile("env.yml").toPath();
        Files.writeString(ymlFile, "db_name: chess_db\n", StandardCharsets.UTF_8);
        System.setProperty(ConfigConstants.YML_CONFIG_PATH, ymlFile.toString());
        assertEquals(Optional.of("chess_db"), ConfigYmlUtil.getValue("db_name"));

        Path xmlFile = tempFolder.newFile("env.xml").toPath();
        Files.writeString(
                xmlFile,
                "<?xml version=\"1.0\" encoding=\"UTF-8\"?><!DOCTYPE properties SYSTEM \"http://java.sun.com/dtd/properties.dtd\"><properties><entry key=\"db.name\">chess_db</entry></properties>",
                StandardCharsets.UTF_8
        );
        System.setProperty(ConfigConstants.XML_CONFIG_PATH, xmlFile.toString());
        assertEquals(Optional.of("chess_db"), ConfigXmlUtil.getValue("db.name"));
    }

    @Test
    public void testPlanetsListAndMonthsMap() {
        List<String> planets = List.of("Земля", "Сатурн", "Марс", "Венера");
        Map<Integer, String> months = Map.of(1, "Январь", 2, "Февраль", 3, "Март");
        assertEquals(4, planets.size());
        assertTrue(months.containsKey(1));
    }
}
