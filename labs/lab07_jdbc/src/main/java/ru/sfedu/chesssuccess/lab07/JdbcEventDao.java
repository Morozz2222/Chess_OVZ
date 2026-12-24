package ru.sfedu.chesssuccess.lab07;

import org.apache.log4j.Logger;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// Универсальный JDBC DAO: подходит для H2 (локальный файл для DBeaver) и PostgreSQL.
public class JdbcEventDao implements DatabaseEventDao {

    private static final Logger log = Logger.getLogger(JdbcEventDao.class);

    private final String jdbcUrl;
    private final String username;
    private final String password;

    public JdbcEventDao(String jdbcUrl, String username, String password) {
        this.jdbcUrl = jdbcUrl;
        this.username = username;
        this.password = password;
    }

    private Connection openConnection() throws Exception {
        log.debug("openConnection[0]: url=" + jdbcUrl);
        return DriverManager.getConnection(jdbcUrl, username, password);
    }

    @Override
    public void initSchema() throws Exception {
        String ddl = "CREATE TABLE IF NOT EXISTS club_events ("
                + "id BIGINT PRIMARY KEY, "
                + "title VARCHAR(255) NOT NULL, "
                + "format VARCHAR(100) NOT NULL"
                + ")";
        try (Connection conn = openConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute(ddl);
            log.info("initSchema[0]: table club_events is ready");
        } catch (Exception e) {
            log.error("initSchema[1]: failed to create table", e);
            throw e;
        }
    }

    @Override
    public void insert(long id, String title, String format) throws Exception {
        // MERGE/UPSERT для H2 удобен при повторных запусках демо; для чистого PostgreSQL можно использовать ON CONFLICT.
        String sql = "MERGE INTO club_events (id, title, format) KEY(id) VALUES (?, ?, ?)";
        try (Connection conn = openConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.setString(2, title);
            ps.setString(3, format);
            ps.executeUpdate();
            log.info("insert[0]: saved event id=" + id);
        } catch (Exception e) {
            log.error("insert[1]: failed for id=" + id, e);
            throw e;
        }
    }

    @Override
    public Optional<String> findTitleById(long id) throws Exception {
        String sql = "SELECT title FROM club_events WHERE id = ?";
        try (Connection conn = openConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.ofNullable(rs.getString("title"));
                }
                return Optional.empty();
            }
        } catch (Exception e) {
            log.error("findTitleById[0]: failed for id=" + id, e);
            throw e;
        }
    }

    @Override
    public List<String> findAllFormatted() throws Exception {
        String sql = "SELECT id, title, format FROM club_events ORDER BY id";
        List<String> rows = new ArrayList<>();
        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.add(rs.getLong("id") + " | " + rs.getString("title") + " | " + rs.getString("format"));
            }
        } catch (Exception e) {
            log.error("findAllFormatted[0]: query failed", e);
            throw e;
        }
        return rows;
    }

    @Override
    public int updateFormat(long id, String newFormat) throws Exception {
        String sql = "UPDATE club_events SET format = ? WHERE id = ?";
        try (Connection conn = openConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newFormat);
            ps.setLong(2, id);
            int updated = ps.executeUpdate();
            log.info("updateFormat[0]: updated rows=" + updated);
            return updated;
        } catch (Exception e) {
            log.error("updateFormat[1]: failed for id=" + id, e);
            throw e;
        }
    }

    @Override
    public int deleteById(long id) throws Exception {
        String sql = "DELETE FROM club_events WHERE id = ?";
        try (Connection conn = openConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            int deleted = ps.executeUpdate();
            log.info("deleteById[0]: deleted rows=" + deleted);
            return deleted;
        } catch (Exception e) {
            log.error("deleteById[1]: failed for id=" + id, e);
            throw e;
        }
    }
}
