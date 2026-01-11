package org.example;

import jakarta.persistence.*;

@Entity
@Table(name = "order_items")
public class OrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "order_id")
    private RestaurantOrder order;

    @ManyToOne
    @JoinColumn(name = "product_id", nullable = true)
    private Product product;

    private int quantity;
    private float priceAtOrderTime;

    @Column(name = "saved_product_name")
    private String savedProductName;

    private boolean isDiscountLine;
    private String discountReason;

    public OrderItem() {}


    public OrderItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
        this.priceAtOrderTime = product.getPrice();
        this.isDiscountLine = false;

        this.savedProductName = product.getName();
    }


    public OrderItem(String reason, float negativeValue) {
        this.product = null;
        this.quantity = 1;
        this.priceAtOrderTime = negativeValue;
        this.isDiscountLine = true;
        this.discountReason = reason;
        this.savedProductName = reason;
    }

    public float getLineTotal() {
        return priceAtOrderTime * quantity;
    }

    @Override
    public String toString() {

        if (isDiscountLine) return discountReason + ": " + getLineTotal() + " RON";

        String nameDisplay = (savedProductName != null) ? savedProductName : "Produs Sters";

        return nameDisplay + " x" + quantity + ": " + getLineTotal() + " RON";
    }

    // Getteri
    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public float getPriceAtOrderTime() { return priceAtOrderTime; }
    public void setOrder(RestaurantOrder order) { this.order = order; }
    public boolean isDiscountLine() { return isDiscountLine; }
    public String getSavedProductName() { return savedProductName; }
}