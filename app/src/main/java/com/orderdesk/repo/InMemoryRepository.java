package com.orderdesk.repo;

import java.util.*;

public final class InMemoryRepository<T extends Identifiable<ID>, ID> implements Repository<T, ID>{

    private final Map<ID, T> store = new HashMap<>();
    @Override
    public void save(T entity) {
        if(entity == null) throw new IllegalArgumentException("entity is required");
        store.put(entity.id(), entity);
    }

    @Override
    public T findById(ID id) {
        return store.get(id);
    }

    @Override
    public boolean existsById(ID id) {
        return store.containsKey(id);
    }

    @Override
    public boolean deleteById(ID id) {
        T value =  store.remove(id);
        return value != null;
    }

    @Override
    public int count() {
        return store.size();
    }
}
