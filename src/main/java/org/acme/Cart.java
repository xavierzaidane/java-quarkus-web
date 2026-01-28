package org.acme;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "carts")
public class Cart extends PanacheEntity {

    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    public List<CartItem> items = new ArrayList<>();

    @Column(nullable = false, updatable = false)
    public java.time.LocalDateTime createdAt = java.time.LocalDateTime.now();

    public Double total() {
        return items.stream()
                .mapToDouble(item -> item.unitPrice * item.quantity)
                .sum();
    }

    public CartItem findItemByProductId(Long productId) {
        return items.stream()
                .filter(item -> item.product.id.equals(productId))
                .findFirst()
                .orElse(null);
    }

    public int getItemCount() {
        return items.size();
    }
}