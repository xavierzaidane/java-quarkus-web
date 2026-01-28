package org.acme;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "cart_items")
public class CartItem extends PanacheEntity {

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "cart_id", nullable = false)
    public Cart cart;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id", nullable = false)
    public Product product;

    @Column(nullable = false)
    public Integer quantity = 1;

    @Column(nullable = false)
    public Double unitPrice = 0.0;

    public Double getSubtotal() {
        return unitPrice * quantity;
    }

    @PrePersist
    public void prePersist() {
        if (unitPrice == null || unitPrice == 0.0) {
            unitPrice = product.price;
        }
    }
}