package org.example.agrinepal.util;

import java.util.List;

public interface GenericDAO<T> {
    void save(T obj);
    List<T> loadAll();
    void update(List<T> list);
}