package com.orderdesk.repo;

public interface Repository<T extends Identifiable<ID>, ID>{
    void save(T entity);
    T findById(ID id);
    boolean existsById(ID id);
    boolean deleteById(ID id);
    int count();
}
