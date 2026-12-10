package freehold.marketplace.trading.service;

import freehold.marketplace.metrics.MetricsService;
import freehold.marketplace.trading.domain.GoodsSubcategory;
import freehold.marketplace.trading.domain.MarketGoods;
import freehold.marketplace.trading.domain.MarketGoodsRepository;
import freehold.marketplace.trading.api.MarketGoodsDto;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MarketGoodsImpl implements MarketGoodsService {
    private final MarketGoodsRepository marketGoodsRepository;
    private final ModelMapper modelMapper;
    private final MetricsService metricsService;

    @Override
    public List<MarketGoodsDto> getGoodsByType(GoodsSubcategory type) {
        Type listType = new TypeToken<List<MarketGoodsDto>>(){}.getType();
        return modelMapper.map(marketGoodsRepository.findByGoodsType(type), listType);
    }

    @Override
    public List<MarketGoodsDto> getAllGoods() {
        Type listType = new TypeToken<List<MarketGoodsDto>>(){}.getType();
        return modelMapper.map(marketGoodsRepository.findAll(), listType);
    }

    @Override
    public Page<MarketGoodsDto> searchAll(String search, int page, int size, String sort, String direction) {
        Sort.Direction dir = "asc".equalsIgnoreCase(direction) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(dir, sort));
        Page<MarketGoods> result = (search == null || search.isBlank())
                ? marketGoodsRepository.findAll(pageable)
                : marketGoodsRepository.findByNameContainingIgnoreCase(search, pageable);
        return result.map(m -> modelMapper.map(m, MarketGoodsDto.class));
    }

    @Override
    public MarketGoods stock(UUID goodsId, UUID sellerId, String name, GoodsSubcategory type, int amount, double price) {
        Optional<MarketGoods> marketGoods = marketGoodsRepository.findById(goodsId);
        if(marketGoods.isPresent()){
            marketGoods.get().setQuantity(marketGoods.get().getQuantity() + amount);
            marketGoodsRepository.save(marketGoods.get());
            return marketGoods.get();
        } else {
            MarketGoods newMarketGoods  = MarketGoods.builder().
                    goodsId(goodsId).
                    sellerId(sellerId).
                    name(name).
                    goodsType(type).
                    price(price).
                    quantity(amount).
                    build();
            marketGoodsRepository.save(newMarketGoods);
            return newMarketGoods;
        }
    }

    @Override
    public Optional<MarketGoodsDto> sell(UUID goodsId) {
        Optional<MarketGoods> marketGoods = marketGoodsRepository.findById(goodsId);
        if(marketGoods.isPresent()){
            int amount = marketGoods.get().getQuantity();
            if(amount > 0) {
                marketGoods.get().setQuantity(amount-1);
                marketGoodsRepository.save(marketGoods.get());
                metricsService.recordSale(marketGoods.get().getGoodsType());
                MarketGoodsDto marketGoodsDto = modelMapper.map(marketGoods, MarketGoodsDto.class);
                return Optional.of(marketGoodsDto);
            }
        }

        return Optional.empty();
    }
}
