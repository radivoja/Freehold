package freehold.marketplace.messaging.event;

import freehold.marketplace.trading.domain.GoodsSubcategory;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
public class GoodsListedEvent {
    private UUID goodsId;
    private UUID sellerId;
    private String name;
    private GoodsSubcategory goodsType;
    private int quantity;
    private double price;
}
