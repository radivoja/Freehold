package freehold.marketplace.service;

import freehold.marketplace.domain.GoodsSubcategory;
import freehold.marketplace.domain.MarketGoods;
import freehold.marketplace.api.MarketGoodsDto;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MarketGoodsService {
    List<MarketGoodsDto> getGoodsByType(GoodsSubcategory type);

    List<MarketGoodsDto> getAllGoods();

    Page<MarketGoodsDto> searchAll(String search, int page, int size, String sort, String direction);

    MarketGoods stock(UUID goodsId, UUID sellerId, String name, GoodsSubcategory type, int quantity, double price);

    Optional<MarketGoodsDto> sell(UUID goodsId);

}
