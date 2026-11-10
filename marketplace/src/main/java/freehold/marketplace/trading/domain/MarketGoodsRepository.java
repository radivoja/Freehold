package freehold.marketplace.trading.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface MarketGoodsRepository extends JpaRepository<MarketGoods, UUID> {
    List<MarketGoods> findByGoodsType(GoodsSubcategory goodsType);
}
