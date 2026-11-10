package freehold.production.messaging.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GoodsListedEvent {
    private UUID goodsId;
    private UUID sellerId;
    private String name;
    private String goodsType;
    private int quantity;
    private BigDecimal price;
}
