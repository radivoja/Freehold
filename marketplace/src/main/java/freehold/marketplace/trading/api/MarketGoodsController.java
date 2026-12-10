package freehold.marketplace.trading.api;

import freehold.marketplace.trading.domain.GoodsSubcategory;
import freehold.marketplace.trading.service.MarketGoodsService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/market")
public class MarketGoodsController {
    private final MarketGoodsService marketGoodsService;

    @GetMapping("/{type}")
    public ResponseEntity<List<MarketGoodsDto>> getGoodsByType(@PathVariable GoodsSubcategory type){
        return new ResponseEntity(marketGoodsService.getGoodsByType(type), HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<Page<MarketGoodsDto>> getAllGoods(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "updateTimestamp") String sort,
            @RequestParam(defaultValue = "desc") String direction,
            @RequestParam(required = false) String search){
        return new ResponseEntity<>(marketGoodsService.searchAll(search, page, size, sort, direction), HttpStatus.OK);
    }

    @PutMapping("/sell/{goodsId}")
    public ResponseEntity<MarketGoodsDto> sellGoods(@PathVariable UUID goodsId){
        Optional<MarketGoodsDto> marketGoodsDto = marketGoodsService.sell(goodsId);

        if(marketGoodsDto.isPresent()) {
            return new ResponseEntity(marketGoodsDto, HttpStatus.OK);
        }
        else{
            return new ResponseEntity(marketGoodsDto, HttpStatus.NO_CONTENT);

        }
    }


}
