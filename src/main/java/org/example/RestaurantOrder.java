package org.example;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "restaurant_orders")
public class RestaurantOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int tableNumber;
    private LocalDateTime orderTime;

    // Total calculat final (dupa reduceri)
    private float finalTotal;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<OrderItem> items = new ArrayList<>();

    public RestaurantOrder() {}

    public RestaurantOrder(int tableNumber, User user) {
        this.tableNumber = tableNumber;
        this.user = user;
        this.orderTime = LocalDateTime.now();
    }

    public void addItem(OrderItem item) {
        items.add(item);
        item.setOrder(this);
    }

    public void removeItem(OrderItem item) {
        items.remove(item);
        item.setOrder(null);
    }

    // Getteri si Setteri
    public Long getId() { return id; }
    public int getTableNumber() { return tableNumber; }
    public User getUser() { return user; }
    public List<OrderItem> getItems() { return items; }
    public LocalDateTime getOrderTime() { return orderTime; }
    public float getFinalTotal() { return finalTotal; }
    public void setFinalTotal(float finalTotal) { this.finalTotal = finalTotal; }

    public String getProductsSummary() {
        if (items == null || items.isEmpty()) return "Fără produse";

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            OrderItem item = items.get(i);
            // Folosim toString-ul din OrderItem care gestionează și produsele șterse (Snapshot)
            sb.append(item.toString());

            // Adăugăm virgulă între produse, dar nu și la final
            if (i < items.size() - 1) {
                sb.append(", ");
            }
        }
        return sb.toString();
    }
}
