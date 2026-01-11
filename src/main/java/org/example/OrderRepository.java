package org.example;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.util.List;

public class OrderRepository {
    private EntityManagerFactory emf;

    public OrderRepository() {
        this.emf = Persistence.createEntityManagerFactory("restaurantPU");
    }

    public void save(RestaurantOrder order) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            if (order.getId() == null) {
                em.persist(order);
            } else {
                em.merge(order);
            }
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    public List<RestaurantOrder> findAll() {
        try {
            Thread.sleep(1500); // 1.5 secunde pauza
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("SELECT o FROM RestaurantOrder o", RestaurantOrder.class).getResultList();
        } finally {
            em.close();
        }
    }

    public List<RestaurantOrder> findByUser(User user) {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("SELECT o FROM RestaurantOrder o WHERE o.user.id = :uid", RestaurantOrder.class)
                    .setParameter("uid", user.getId())
                    .getResultList();
        } finally {
            em.close();
        }
    }
}