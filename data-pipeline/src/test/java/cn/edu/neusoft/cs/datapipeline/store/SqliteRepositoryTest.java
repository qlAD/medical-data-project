package cn.edu.neusoft.cs.datapipeline.store;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.Types;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("SqliteRepository 存储层测试")
class SqliteRepositoryTest {

    record Item(long id, String slug, String name) {
    }

    private static final FieldMapping<Item> MAPPING = new FieldMapping<>() {
        @Override
        public List<Column<Item, ?>> columns() {
            return List.of(
                    FieldMapping.col("id", Item::id, Types.BIGINT, Long.class),
                    FieldMapping.col("slug", Item::slug, Types.VARCHAR, String.class),
                    FieldMapping.col("name", Item::name, Types.VARCHAR, String.class));
        }

        @Override
        public Class<Item> entityClass() {
            return Item.class;
        }
    };

    private SqliteRepository<Item> repo;

    @BeforeEach
    void setUp(@TempDir Path dir) {
        repo = new SqliteRepository<>(dir.resolve("test.db").toFile(), "item", MAPPING);
    }

    @Test
    @DisplayName("新库初始为空")
    void emptyInitially() {
        assertEquals(0, repo.count());
        assertTrue(repo.findAll().isEmpty());
    }

    @Test
    @DisplayName("insertAll → findAll 往返")
    void roundTrip() {
        repo.insertAll(List.of(new Item(1, "a", "Alpha"), new Item(2, "b", "Beta")));
        assertEquals(2, repo.count());
        var all = repo.findAll();
        assertEquals(2, all.size());
        assertTrue(all.contains(new Item(1, "a", "Alpha")));
        assertTrue(all.contains(new Item(2, "b", "Beta")));
    }

    @Test
    @DisplayName("重复 slug 走 INSERT OR REPLACE，不崩溃且不重复")
    void reinsertReplacesBySlug() {
        repo.insertAll(List.of(new Item(1, "a", "Alpha")));
        repo.insertAll(List.of(new Item(2, "a", "Alpha v2")));
        assertEquals(1, repo.count());
        assertEquals("Alpha v2", repo.findAll().get(0).name());
    }

    @Test
    @DisplayName("deleteAll 清空")
    void deleteAll() {
        repo.insertAll(List.of(new Item(1, "a", "Alpha"), new Item(2, "b", "Beta")));
        repo.deleteAll();
        assertEquals(0, repo.count());
        assertTrue(repo.findAll().isEmpty());
    }

    @Test
    @DisplayName("deleteAll + insertAll 模拟重跑：全量替换无残留")
    void rerunReplacesFully() {
        repo.insertAll(List.of(new Item(1, "a", "Alpha"), new Item(2, "b", "Beta")));
        repo.deleteAll();
        repo.insertAll(List.of(new Item(1, "a", "Alpha")));
        assertEquals(1, repo.count());
        assertEquals("a", repo.findAll().get(0).slug());
    }

    @Test
    @DisplayName("insertAll 空列表安全")
    void insertEmpty() {
        repo.insertAll(List.of());
        assertEquals(0, repo.count());
    }
}
