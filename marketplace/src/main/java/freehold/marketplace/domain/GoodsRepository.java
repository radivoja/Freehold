package freehold.marketplace.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface GoodsRepository extends JpaRepository<Goods, UUID> {

    Page<Goods> findByQuantityForMarketGreaterThan(int quantity, Pageable pageable);

    Page<Goods> findByNameContainingIgnoreCaseAndQuantityForMarketGreaterThan(String name, int quantity, Pageable pageable);
}
