package com.shop.web.db.entity;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Document(collection = "product")
@Getter
@Setter
public class Product {

    @Id
    private String id;
    private String name;
    private String imagePath;
    private String description;
    private BigDecimal price;
    private BigDecimal discountedPrice;
    private boolean isAvailable;
    private String brand;
    private int availableQuantity;
    private String unit;
    private LocalDateTime lastUpdatedDateTime;

}
