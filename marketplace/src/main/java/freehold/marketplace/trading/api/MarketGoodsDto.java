package freehold.marketplace.trading.api;

import freehold.marketplace.trading.domain.GoodsSubcategory;
import lombok.Data;

import java.sql.Timestamp;
import java.util.UUID;

@Data
public class MarketGoodsDto {

    private UUID goodsId;

    private UUID sellerId;

    private String name;

    private GoodsSubcategory goodsType;

    private Timestamp updateTimestamp;

    private double price;
    private int quantity;
}
