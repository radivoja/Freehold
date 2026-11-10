package freehold.marketplace.trading.service;

import freehold.marketplace.trading.domain.GoodsSubcategory;
import freehold.marketplace.trading.domain.MarketGoods;
import freehold.marketplace.trading.api.MarketGoodsDto;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MarketGoodsService {
    List<MarketGoodsDto> getGoodsByType(GoodsSubcategory type);

    List<MarketGoodsDto> getAllGoods();

    MarketGoods stock(UUID goodsId, UUID sellerId, String name, GoodsSubcategory type, int quantity, double price);

    Optional<MarketGoodsDto> sell(UUID goodsId);

}
