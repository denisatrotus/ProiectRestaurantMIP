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
            if (product.getId() == null) {
                em.persist(product);
            } else {
                em.merge(product);
            }
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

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

    public void replaceMenu(List<Product> newProducts) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            em.createQuery("UPDATE OrderItem o SET o.product = NULL").executeUpdate();

            em.createQuery("DELETE FROM Product").executeUpdate();

            for (Product p : newProducts) {
                em.merge(p);
            }

            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            e.printStackTrace();
            throw e;
        } finally {
            em.close();
        }
    }

    public List<Product> findAll() {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("SELECT p FROM Product p", Product.class).getResultList();
        } finally {
            em.close();
        }
    }

    public void close() {
        emf.close();
    }

    public void deleteAll() {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.createQuery("DELETE FROM Product").executeUpdate();
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    public void delete(Product product) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            Product managed = em.find(Product.class, product.getId());
            if (managed != null) {
                em.remove(managed);
            }
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

}