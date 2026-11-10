package freehold.marketplace.trading.domain;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UpdateTimestamp;

import java.sql.Timestamp;
import java.util.UUID;

// One listing per production good, so each keeps its own seller and price.
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class MarketGoods {
    @Id
    private UUID goodsId;

    @Column(nullable = false)
    private UUID sellerId;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private GoodsSubcategory goodsType;

    @UpdateTimestamp
    private Timestamp updateTimestamp;

    private double price;
    private int quantity;
}
