package ru.sfedu.chesssuccess.lab07;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.nio.file.Path;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class JdbcEventDaoTest {

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    @Test
    public void testH2CrudLifecycle() throws Exception {
        Path dbFile = folder.newFile("chess_test.mv.db").toPath();
        // H2 сам добавит .mv.db, поэтому передаём путь без расширения.
        String basePath = dbFile.toString().replace(".mv.db", "");
        String url = "jdbc:h2:" + basePath;

        DatabaseEventDao dao = new JdbcEventDao(url, "sa", "");
        dao.initSchema();
        dao.insert(10L, "Adaptive Cup", "Offline");

        Optional<String> title = dao.findTitleById(10L);
        assertTrue(title.isPresent());
        assertEquals("Adaptive Cup", title.get());

        assertEquals(1, dao.updateFormat(10L, "Hybrid"));
        assertEquals(1, dao.findAllFormatted().size());

        assertEquals(1, dao.deleteById(10L));
        assertFalse(dao.findTitleById(10L).isPresent());
    }
}
