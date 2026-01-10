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
            // merge returnează entitatea gestionată, o folosim pe aceea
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

    public void replaceMenu(List<Product> newProducts) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            // PASUL A: Rupem legătura dintre comenzile vechi și produse
            // (Setăm product_id = NULL în order_items, ca să nu primim eroare de Foreign Key)
            em.createQuery("UPDATE OrderItem o SET o.product = NULL").executeUpdate();

            // PASUL B: Acum putem șterge liniștit produsele, pentru că nimic nu mai depinde de ele
            em.createQuery("DELETE FROM Product").executeUpdate();

            // PASUL C: Inserăm produsele noi
            for (Product p : newProducts) {
                // Dacă în JSON ai ID-uri, merge le va folosi.
                // Dacă vrei ID-uri noi generate de bază, poți face p.setId(null); înainte.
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
            // JPQL Query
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
            // Stergem toate inregistrarile din tabelul Product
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
            // Trebuie să facem "merge" pentru a atașa obiectul dacă nu e în context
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