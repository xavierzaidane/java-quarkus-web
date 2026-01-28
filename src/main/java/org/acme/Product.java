package org.acme;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "products")
public class Product extends PanacheEntity {
    
    @Column(nullable = false)
    public String name;
    
    @Column(columnDefinition = "TEXT")
    public String description;
    
    @Column(nullable = false)
    public Double price;
    
    @Column(nullable = false)
    public int stock = 0;
    
    @Column(nullable = true, length = 500)
    public String imagePath;
}
