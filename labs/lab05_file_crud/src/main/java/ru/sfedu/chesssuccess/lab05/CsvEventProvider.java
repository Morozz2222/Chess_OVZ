package ru.sfedu.chesssuccess.lab05;

import com.opencsv.CSVReader;
import com.opencsv.CSVWriter;
import org.apache.log4j.Logger;

import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// CRUD поверх CSV через OpenCSV; при сохранении перезаписываем файл целиком, чтобы избежать дублей по id
public class CsvEventProvider implements FileDataProvider {

    private static final Logger log = Logger.getLogger(CsvEventProvider.class);
    private final Path csvPath;

    public CsvEventProvider(Path csvPath) {
        this.csvPath = csvPath;
    }

    @Override
    public void initDataSource() {
        try {
            if (csvPath.getParent() != null) {
                Files.createDirectories(csvPath.getParent());
            }
            if (!Files.exists(csvPath)) {
                try (Writer writer = Files.newBufferedWriter(csvPath, StandardCharsets.UTF_8);
                     CSVWriter csv = new CSVWriter(writer)) {
                    csv.writeNext(new String[]{"id", "title", "format"});
                }
            }
        } catch (Exception e) {
            log.error("initDataSource failed for csv=" + csvPath, e);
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
        if (!Files.exists(csvPath)) {
            return result;
        }
        try (Reader reader = Files.newBufferedReader(csvPath, StandardCharsets.UTF_8);
             CSVReader csv = new CSVReader(reader)) {
            String[] line;
            boolean headerSkipped = false;
            while ((line = csv.readNext()) != null) {
                if (!headerSkipped) {
                    headerSkipped = true;
                    continue;
                }
                if (line.length >= 3) {
                    result.add(new ClubEventRecord(Long.parseLong(line[0]), line[1], line[2]));
                }
            }
        } catch (Exception e) {
            log.error("findAll failed for csv=" + csvPath, e);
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

    private void writeAll(List<ClubEventRecord> rows) {
        try (Writer writer = Files.newBufferedWriter(csvPath, StandardCharsets.UTF_8);
             CSVWriter csv = new CSVWriter(writer)) {
            csv.writeNext(new String[]{"id", "title", "format"});
            for (ClubEventRecord r : rows) {
                csv.writeNext(new String[]{String.valueOf(r.getId()), r.getTitle(), r.getFormat()});
            }
        } catch (Exception e) {
            log.error("writeAll failed for csv=" + csvPath, e);
        }
    }
}
