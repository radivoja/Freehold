package freehold.marketplace.messaging.event;

import freehold.marketplace.trading.domain.GoodsSubcategory;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class GoodsListedEvent {
    private GoodsSubcategory goodsType;
    private int quantity;
    private double price;
}
