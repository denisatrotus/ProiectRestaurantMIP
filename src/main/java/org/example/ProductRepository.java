package org.example;

import jakarta.persistence.*;
import java.util.List;

public class ProductRepository {
    private EntityManagerFactory emf;

    public ProductRepository() {
        // "restaurantPU" trebuie să fie identic cu numele din persistence.xml
        this.emf = Persistence.createEntityManagerFactory("restaurantPU");
    }

    public void save(Product product) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(product);
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    // Metoda pentru a salva o listă întreagă (pentru Import JSON)
    public void saveAll(List<Product> products) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            for (Product p : products) {
                em.persist(p);
            }
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    public List<Product> findAll() {
        EntityManager em = emf.createEntityManager();
        try {
            // JPQL Query
            return em.createQuery("SELECT p FROM Product p", Product.class).getResultList();
        } finally {
            em.close();
        }
    }

    public void close() {
        emf.close();
    }
}