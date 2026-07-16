package cn.edu.neusoft.cs.datapipeline.store;

import java.util.List;

public interface Repository<T> {
    List<T> findAll();

    void insertAll(List<T> list);

    void deleteAll();

    long count();
}
