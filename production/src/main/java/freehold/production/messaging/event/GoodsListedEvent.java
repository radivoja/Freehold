package freehold.production.messaging.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GoodsListedEvent {
    private String goodsType;
    private int quantity;
    private BigDecimal price;
}
