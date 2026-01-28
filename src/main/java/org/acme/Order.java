package org.acme;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
public class Order extends PanacheEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = true)
    public User user;

    @Column(nullable = false)
    public Double totalAmount = 0.0;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    public List<OrderItem> items = new ArrayList<>();

    public Double getTotal() {
        return items.stream()
                .mapToDouble(item -> item.price * item.quantity)
                .sum();
    }

    @PrePersist
    public void prePersist() {
        if (totalAmount == null || totalAmount == 0.0) {
            totalAmount = getTotal();
        }
    }
}