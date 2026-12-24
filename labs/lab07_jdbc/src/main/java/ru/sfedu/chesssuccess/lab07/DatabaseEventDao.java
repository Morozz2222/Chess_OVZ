package ru.sfedu.chesssuccess.lab07;

import java.util.List;
import java.util.Optional;

public interface DatabaseEventDao {

    void initSchema() throws Exception;

    void insert(long id, String title, String format) throws Exception;

    Optional<String> findTitleById(long id) throws Exception;

    List<String> findAllFormatted() throws Exception;

    int updateFormat(long id, String newFormat) throws Exception;

    int deleteById(long id) throws Exception;
}
