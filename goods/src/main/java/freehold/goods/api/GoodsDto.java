package freehold.goods.api;

import freehold.goods.domain.GoodsCategory;
import freehold.goods.domain.GoodsSubcategory;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
public class GoodsDto {
    private UUID id;
    private String name;
    private String description;
    private GoodsCategory category;
    private GoodsSubcategory subcategory;
    private UUID ownerId;
    private BigDecimal price;
    private int quantityAvailable;
    private int quantityForMarket;
    private BigDecimal weight;
    private String origin;
    private LocalDate harvestDate;
    private LocalDateTime createdAt;
}
