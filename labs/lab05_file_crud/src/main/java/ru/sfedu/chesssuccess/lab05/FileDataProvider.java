package ru.sfedu.chesssuccess.lab05;

import java.util.List;
import java.util.Optional;

public interface FileDataProvider {

    void initDataSource();

    void saveRecord(ClubEventRecord record);

    Optional<ClubEventRecord> getRecordById(long id);

    List<ClubEventRecord> findAll();

    boolean updateRecord(ClubEventRecord record);

    boolean deleteRecord(long id);
}
