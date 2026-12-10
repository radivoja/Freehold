package freehold.marketplace.trading.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface MarketGoodsRepository extends JpaRepository<MarketGoods, UUID> {
    List<MarketGoods> findByGoodsType(GoodsSubcategory goodsType);

    Page<MarketGoods> findByNameContainingIgnoreCase(String name, Pageable pageable);

    Page<MarketGoods> findAll(Pageable pageable);
}
