package ru.sfedu.chesssuccess.lab05;

import org.apache.log4j.Logger;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// CRUD поверх XML через DOM API JDK: читаемый формат для проверки на паре
public class XmlEventProvider implements FileDataProvider {

    private static final Logger log = Logger.getLogger(XmlEventProvider.class);
    private final Path xmlPath;

    public XmlEventProvider(Path xmlPath) {
        this.xmlPath = xmlPath;
    }

    @Override
    public void initDataSource() {
        try {
            if (xmlPath.getParent() != null) {
                Files.createDirectories(xmlPath.getParent());
            }
            if (!Files.exists(xmlPath)) {
                writeAll(List.of());
            }
        } catch (Exception e) {
            log.error("initDataSource failed for xml=" + xmlPath, e);
        }
    }

    @Override
    public void saveRecord(ClubEventRecord record) {
        initDataSource();
        List<ClubEventRecord> rows = findAll();
        rows.removeIf(r -> r.getId() == record.getId());
        rows.add(record);
        writeAll(rows);
    }

    @Override
    public Optional<ClubEventRecord> getRecordById(long id) {
        return findAll().stream().filter(r -> r.getId() == id).findFirst();
    }

    @Override
    public List<ClubEventRecord> findAll() {
        List<ClubEventRecord> result = new ArrayList<>();
        if (!Files.exists(xmlPath)) {
            return result;
        }
        try {
            Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xmlPath.toFile());
            NodeList nodes = doc.getElementsByTagName("event");
            for (int i = 0; i < nodes.getLength(); i++) {
                Element el = (Element) nodes.item(i);
                long id = Long.parseLong(tagText(el, "id"));
                String title = tagText(el, "title");
                String format = tagText(el, "format");
                result.add(new ClubEventRecord(id, title, format));
            }
        } catch (Exception e) {
            log.error("findAll failed for xml=" + xmlPath, e);
        }
        return result;
    }

    @Override
    public boolean updateRecord(ClubEventRecord record) {
        if (getRecordById(record.getId()).isEmpty()) {
            return false;
        }
        saveRecord(record);
        return true;
    }

    @Override
    public boolean deleteRecord(long id) {
        List<ClubEventRecord> rows = findAll();
        boolean removed = rows.removeIf(r -> r.getId() == id);
        if (removed) {
            writeAll(rows);
        }
        return removed;
    }

    private String tagText(Element parent, String tag) {
        NodeList list = parent.getElementsByTagName(tag);
        return list.getLength() > 0 ? list.item(0).getTextContent() : "";
    }

    private void writeAll(List<ClubEventRecord> rows) {
        try {
            Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
            Element root = doc.createElement("events");
            doc.appendChild(root);
            for (ClubEventRecord r : rows) {
                Element eventEl = doc.createElement("event");
                appendChild(doc, eventEl, "id", String.valueOf(r.getId()));
                appendChild(doc, eventEl, "title", r.getTitle());
                appendChild(doc, eventEl, "format", r.getFormat());
                root.appendChild(eventEl);
            }
            Transformer transformer = TransformerFactory.newInstance().newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
            try (Writer writer = Files.newBufferedWriter(xmlPath, StandardCharsets.UTF_8)) {
                transformer.transform(new DOMSource(doc), new StreamResult(writer));
            }
        } catch (Exception e) {
            log.error("writeAll failed for xml=" + xmlPath, e);
        }
    }

    private void appendChild(Document doc, Element parent, String tag, String value) {
        Element el = doc.createElement(tag);
        el.setTextContent(value == null ? "" : value);
        parent.appendChild(el);
    }
}
