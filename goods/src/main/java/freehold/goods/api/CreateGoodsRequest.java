package freehold.goods.api;

import freehold.goods.domain.GoodsSubcategory;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class CreateGoodsRequest {
    private String name;
    private String description;
    private GoodsSubcategory subcategory;
    private BigDecimal price;
    private int quantityAvailable;
    private BigDecimal weight;
    private String origin;
    private LocalDate harvestDate;
}
