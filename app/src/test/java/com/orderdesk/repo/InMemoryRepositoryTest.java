package com.orderdesk.repo;

import com.orderdesk.catalog.Product;
import com.orderdesk.catalog.Sku;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class InMemoryRepositoryTest {

    @Test
    void saveThenFindById(){
        Repository<Product, Sku> repo = new InMemoryRepository<>();
        repo.save(new Product("a-1","Pen",100));
        assertEquals("Pen", repo.findById(Sku.of("A-1")).orElseThrow().name());
    }

    @Test
    void findMissingIsNull() {
        Repository<Product, Sku> repo = new InMemoryRepository<>();
        repo.save(new Product("a-1","Pen",100));
        assertTrue(repo.findById(Sku.of("ZZZ")).isEmpty());
    }

    @Test
    void saveSameIdReplaces() {
        Repository<Product, Sku> repo = new InMemoryRepository<>();
        repo.save(new Product("a-1","Pen",100));
        repo.save(new Product("a-1","Pencil",50));
        assertEquals(1, repo.count());
        assertEquals("Pencil", repo.findById(Sku.of("A-1")).orElseThrow().name());
    }

    @Test
    void lookupUsesSkuEquality() {
        Repository<Product, Sku> repo = new InMemoryRepository<>();
        repo.save(new Product("a-1","Pen",100));
        assertEquals(true, repo.existsById(Sku.of("  a-1 ")));
    }

    @Test
    void deleteReportsWhetherItRemoved() {
        Repository<Product, Sku> repo = new InMemoryRepository<>();
        repo.save(new Product("a-1","Pen",100));
        assertEquals(true, repo.deleteById(Sku.of("A-1")));
        assertEquals(false, repo.deleteById(Sku.of("A-1")));
        assertEquals(0, repo.count());
    }

    @Test
    void erasureMeansOneClass() {
        Repository<Product, Sku> a = new InMemoryRepository<>();
        assertEquals(2, a.getClass().getTypeParameters().length);   // how many type parameters does the CLASS declare?
        assertEquals("com.orderdesk.repo.InMemoryRepository", a.getClass().getName());                      // the runtime class name — does <Product, Sku> appear in it?
    }

    @Test
    void saveNullThrows() {
        Repository<Product, Sku> repo = new InMemoryRepository<>();
        assertThrows(IllegalArgumentException.class, () -> repo.save(null));
//        Type parameter 'java.lang.String' is not within its bound; should implement 'com.orderdesk.repo.Identifiable<com.orderdesk.catalog.Sku>'
//        Repository<String, Sku> bad;
    }
}
