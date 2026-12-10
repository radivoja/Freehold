package freehold.marketplace.api;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@NoArgsConstructor
public class MarketplaceListingDto {
    private UUID id;
    private String name;
    private String subcategory;
    private UUID ownerId;
    private String sellerName;
    private BigDecimal price;
    private int quantityForMarket;
}
