package ru.sfedu.chesssuccess.lab04;

import java.util.List;
import java.util.Optional;

public interface HistoryRepository {

    void save(HistoryContent record);

    Optional<HistoryContent> findById(String id);

    List<HistoryContent> findByClassName(String className);
}
