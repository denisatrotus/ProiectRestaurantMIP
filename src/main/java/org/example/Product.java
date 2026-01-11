package org.example;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import jakarta.persistence.*;

@Entity
@Table(name = "products")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "product_type", discriminatorType = DiscriminatorType.STRING)
@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = Food.class, name = "food"),
        @JsonSubTypes.Type(value = Drink.class, name = "drink")
})
// AM SCOS "abstract sealed" si "permits" -> a ramas doar "abstract"
public abstract class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    protected Long id;

    protected String category;
    protected String name;
    protected float price;
    protected boolean isVegetarian;

    protected Product() {}

    public Product(String category, String name, float price, boolean isVegetarian) {
        this.category = category;
        this.name = name;
        this.price = price;
        this.isVegetarian = isVegetarian;
    }

    // Getteri
    public String getCategory() { return category; }
    public String getName() { return name; }
    public float getPrice() { return price; }
    public boolean isVegetarian() { return isVegetarian; }

    // Setteri
    public void setPrice(float price) { this.price = price; }

    public void setVegetarian(boolean vegetarian) {
        this.isVegetarian = vegetarian;
    }

    @Override
    public String toString() {
        return String.format("%s (%s) - %.2f RON", name, category, price);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id=id;
    }
}