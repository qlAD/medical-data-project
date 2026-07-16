package cn.edu.neusoft.cs.datapipeline.store;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

public interface FieldMapping<T> {

    record Column<T, V>(String name, Function<T, V> getter, int sqlType, Class<V> javaType) {
    }

    List<Column<T, ?>> columns();

    Class<T> entityClass();

    @SuppressWarnings("unchecked")
    default T fromRow(ResultSet rs) throws SQLException {
        var ctor = (java.lang.reflect.Constructor<T>) entityClass().getDeclaredConstructors()[0];
        var paramTypes = ctor.getParameterTypes();
        var cols = columns();
        var args = new Object[cols.size()];
        for (int i = 0; i < cols.size(); i++) {
            var col = cols.get(i);
            var value = readColumn(rs, i + 1, col.sqlType(), col.javaType());
            if (value instanceof Long lv && i < paramTypes.length) {
                var target = paramTypes[i];
                if (target == int.class || target == Integer.class) {
                    value = lv.intValue();
                }
            }
            args[i] = value;
        }
        try {
            return ctor.newInstance(args);
        } catch (Exception e) {
            throw new RuntimeException("Failed to construct " + entityClass().getName(), e);
        }
    }

    private static Object readColumn(ResultSet rs, int idx, int sqlType, Class<?> javaType) throws SQLException {
        return switch (sqlType) {
            case Types.INTEGER, Types.BIGINT -> {
                long v = rs.getLong(idx);
                if (rs.wasNull()) {
                    yield null;
                }
                yield javaType == Integer.class || javaType == int.class ? (int) v : v;
            }
            case Types.NUMERIC, Types.DECIMAL -> rs.getBigDecimal(idx);
            case Types.REAL, Types.DOUBLE -> {
                double v = rs.getDouble(idx);
                yield rs.wasNull() ? null : v;
            }
            default -> rs.getString(idx);
        };
    }

    default String insertSql(String tableName) {
        var cols = columns();
        var names = cols.stream().map(Column::name).collect(Collectors.joining(", "));
        var placeholders = cols.stream().map(c -> "?").collect(Collectors.joining(", "));
        return "INSERT OR REPLACE INTO " + tableName + " (" + names + ") VALUES (" + placeholders + ")";
    }

    default void bindInsert(PreparedStatement ps, T record) throws SQLException {
        var cols = columns();
        for (int i = 0; i < cols.size(); i++) {
            var col = cols.get(i);
            bindValue(ps, i + 1, col.getter().apply(record), col.sqlType());
        }
    }

    static void bindValue(PreparedStatement ps, int index, Object value, int sqlType) throws SQLException {
        if (value == null) {
            ps.setNull(index, sqlType);
            return;
        }
        switch (value) {
            case Long v -> ps.setLong(index, v);
            case Integer v -> ps.setInt(index, v);
            case BigDecimal v -> ps.setBigDecimal(index, v);
            case Double v -> ps.setDouble(index, v);
            default -> ps.setString(index, value.toString());
        }
    }

    static <T, V> Column<T, V> col(String name, Function<T, V> getter, int sqlType, Class<V> javaType) {
        return new Column<>(name, getter, sqlType, javaType);
    }
}
