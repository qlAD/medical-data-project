package cn.edu.neusoft.cs.datapipeline.store;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.sql.*;
import java.util.List;
import java.util.stream.Collectors;

public class SqliteRepository<T> implements Repository<T>, AutoCloseable {
    private static final Logger log = LoggerFactory.getLogger(SqliteRepository.class);

    private final String jdbcUrl;
    private final String tableName;
    private final FieldMapping<T> mapping;
    private final String insertSql;
    private final java.util.concurrent.locks.ReadWriteLock lock =
            new java.util.concurrent.locks.ReentrantReadWriteLock();

    private Connection conn;

    public SqliteRepository(File dbFile, String tableName, FieldMapping<T> mapping) {
        var parent = dbFile.getParentFile();
        if (parent != null) {
            parent.mkdirs();
        }
        this.jdbcUrl = "jdbc:sqlite:" + dbFile.getAbsolutePath();
        this.tableName = tableName;
        this.mapping = mapping;
        this.insertSql = mapping.insertSql(tableName);
        ensureTable();
    }

    private Connection connection() throws SQLException {
        if (conn == null || conn.isClosed()) {
            conn = DriverManager.getConnection(jdbcUrl);
            try (var st = conn.createStatement()) {
                st.execute("PRAGMA journal_mode=WAL");
                st.execute("PRAGMA synchronous=NORMAL");
            }
        }
        return conn;
    }

    private void ensureTable() {
        var cols = mapping.columns();
        var colDefs = cols.stream()
                .map(c -> c.name() + " " + sqlType(c.sqlType()))
                .collect(Collectors.joining(", "));
        var ddl = "CREATE TABLE IF NOT EXISTS " + tableName + " (" + colDefs
                + ", create_time TEXT DEFAULT (datetime('now'))"
                + ", update_time TEXT DEFAULT (datetime('now'))"
                + ", is_deleted INTEGER DEFAULT 0)";

        var wl = lock.writeLock();
        wl.lock();
        try (var stmt = connection().createStatement()) {
            stmt.execute(ddl);
            var slugCol = cols.stream().filter(c -> "slug".equals(c.name())).findFirst();
            if (slugCol.isPresent()) {
                stmt.execute("CREATE UNIQUE INDEX IF NOT EXISTS uk_" + tableName
                        + "_slug ON " + tableName + "(slug)");
            }
            log.info("Table {} ensured", tableName);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to ensure table " + tableName, e);
        } finally {
            wl.unlock();
        }
    }

    private static String sqlType(int type) {
        return switch (type) {
            case java.sql.Types.INTEGER, java.sql.Types.BIGINT -> "INTEGER";
            case java.sql.Types.NUMERIC, java.sql.Types.DECIMAL -> "NUMERIC";
            case java.sql.Types.REAL, java.sql.Types.DOUBLE -> "REAL";
            default -> "TEXT";
        };
    }

    @Override
    public List<T> findAll() {
        var rl = lock.readLock();
        rl.lock();
        try {
            var result = new java.util.ArrayList<T>();
            try (var stmt = connection().createStatement();
                 var rs = stmt.executeQuery("SELECT * FROM " + tableName + " WHERE is_deleted = 0")) {
                while (rs.next()) {
                    result.add(mapping.fromRow(rs));
                }
            } catch (SQLException e) {
                throw new RuntimeException("Failed to read from " + tableName, e);
            }
            return result;
        } finally {
            rl.unlock();
        }
    }

    @Override
    public void insertAll(List<T> list) {
        if (list.isEmpty()) {
            return;
        }
        var wl = lock.writeLock();
        wl.lock();
        try {
            var c = connection();
            c.setAutoCommit(false);
            try (var ps = c.prepareStatement(insertSql)) {
                for (var record : list) {
                    mapping.bindInsert(ps, record);
                    ps.addBatch();
                }
                ps.executeBatch();
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
            log.info("Inserted {} rows into {}", list.size(), tableName);
        } catch (SQLException e) {
            throw new RuntimeException("Insert failed for " + tableName, e);
        } finally {
            wl.unlock();
        }
    }

    @Override
    public void deleteAll() {
        var wl = lock.writeLock();
        wl.lock();
        try {
            try (var stmt = connection().createStatement()) {
                stmt.execute("DELETE FROM " + tableName);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Delete failed for " + tableName, e);
        } finally {
            wl.unlock();
        }
    }

    @Override
    public long count() {
        var rl = lock.readLock();
        rl.lock();
        try {
            try (var stmt = connection().createStatement();
                 var rs = stmt.executeQuery(
                         "SELECT COUNT(*) FROM " + tableName + " WHERE is_deleted = 0")) {
                return rs.next() ? rs.getLong(1) : 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Count failed for " + tableName, e);
        } finally {
            rl.unlock();
        }
    }

    @Override
    public void close() throws SQLException {
        var wl = lock.writeLock();
        wl.lock();
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
            }
        } finally {
            wl.unlock();
        }
    }
}
