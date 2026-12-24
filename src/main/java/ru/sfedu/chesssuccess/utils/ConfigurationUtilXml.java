package ru.sfedu.chesssuccess.utils;

import org.apache.log4j.Logger;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import ru.sfedu.chesssuccess.constants.Constants;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Утилита загрузки переменных окружения из .xml файла (с поддержкой -D).
 */
public final class ConfigurationUtilXml {

    private static final Logger log = Logger.getLogger(ConfigurationUtilXml.class);

    private ConfigurationUtilXml() {
    }

    public static Optional<String> getConfigurationEntry(String tagName) {
        log.debug("getConfigurationEntry[0]: чтение тега '" + tagName + "' из .xml");
        try {
            Document doc = loadXmlDocument();
            NodeList nodes = doc.getElementsByTagName(tagName);
            if (nodes.getLength() == 0) {
                log.error("getConfigurationEntry[1]: тег '" + tagName + "' не найден в .xml");
                return Optional.empty();
            }
            String text = nodes.item(0).getTextContent();
            return text != null ? Optional.of(text.trim()) : Optional.empty();
        } catch (Exception e) {
            log.error("getConfigurationEntry[2]: ошибка чтения .xml", e);
            return Optional.empty();
        }
    }

    public static List<String> getListEntry(String parentTagName) {
        log.debug("getListEntry[0]: чтение списка из тега '" + parentTagName + "' в .xml");
        List<String> result = new ArrayList<>();
        try {
            Document doc = loadXmlDocument();
            NodeList parents = doc.getElementsByTagName(parentTagName);
            if (parents.getLength() > 0 && parents.item(0) instanceof Element) {
                Element parent = (Element) parents.item(0);
                NodeList items = parent.getElementsByTagName("item");
                for (int i = 0; i < items.getLength(); i++) {
                    String val = items.item(i).getTextContent();
                    if (val != null && !val.trim().isEmpty()) {
                        result.add(val.trim());
                    }
                }
            }
        } catch (Exception e) {
            log.error("getListEntry[1]: ошибка чтения списка из .xml", e);
        }
        return result;
    }

    public static Map<Integer, String> getMapEntry(String parentTagName) {
        log.debug("getMapEntry[0]: чтение Map<Integer, String> из тега '" + parentTagName + "' в .xml");
        Map<Integer, String> result = new LinkedHashMap<>();
        try {
            Document doc = loadXmlDocument();
            NodeList parents = doc.getElementsByTagName(parentTagName);
            if (parents.getLength() > 0 && parents.item(0) instanceof Element) {
                Element parent = (Element) parents.item(0);
                NodeList entries = parent.getElementsByTagName("entry");
                for (int i = 0; i < entries.getLength(); i++) {
                    if (entries.item(i) instanceof Element) {
                        Element entryEl = (Element) entries.item(i);
                        String k = entryEl.getAttribute("key");
                        String v = entryEl.getTextContent();
                        if (!k.isEmpty() && v != null) {
                            result.put(Integer.parseInt(k.trim()), v.trim());
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("getMapEntry[1]: ошибка чтения Map из .xml", e);
        }
        return result;
    }

    private static Document loadXmlDocument() throws Exception {
        String customPath = System.getProperty(Constants.CONFIG_XML_KEY);
        String resolvedPath = (customPath == null || customPath.trim().isEmpty())
                ? Constants.DEFAULT_XML_PATH
                : customPath.trim();

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();

        Path filePath = Paths.get(resolvedPath);
        if (Files.exists(filePath)) {
            try (InputStream is = Files.newInputStream(filePath)) {
                return builder.parse(is);
            }
        }

        try (InputStream cpStream = ConfigurationUtilXml.class.getClassLoader()
                .getResourceAsStream(resolvedPath)) {
            if (cpStream != null) {
                return builder.parse(cpStream);
            }
        }
        throw new IllegalStateException("Файл XML-конфигурации не найден: " + resolvedPath);
    }
}