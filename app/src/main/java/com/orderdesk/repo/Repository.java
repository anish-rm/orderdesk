package com.orderdesk.repo;

import java.util.Optional;

public interface Repository<T extends Identifiable<ID>, ID>{
    void save(T entity);
    Optional<T> findById(ID id);
    boolean existsById(ID id);
    boolean deleteById(ID id);
    int count();
}
