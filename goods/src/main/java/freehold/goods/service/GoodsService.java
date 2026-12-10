package freehold.goods.service;

import freehold.goods.api.CreateGoodsRequest;
import freehold.goods.api.GoodsDto;
import freehold.goods.api.ReserveRequest;
import freehold.goods.api.ReserveResponse;
import freehold.goods.domain.Goods;
import freehold.goods.domain.GoodsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class GoodsService {
    private final GoodsRepository goodsRepository;
    private final ModelMapper modelMapper;

    public GoodsDto getGoods(UUID id) {
        Optional<Goods> goods = goodsRepository.findById(id);
        if (goods.isPresent()) {
            return modelMapper.map(goods.get(), GoodsDto.class);
        }
        return new GoodsDto();
    }

    public List<GoodsDto> getAllGoods() {
        Type listType = new TypeToken<List<GoodsDto>>() {}.getType();
        return modelMapper.map(goodsRepository.findAll(), listType);
    }

    public List<GoodsDto> getGoodsByOwner(UUID ownerId) {
        Type listType = new TypeToken<List<GoodsDto>>() {}.getType();
        return modelMapper.map(goodsRepository.findByOwnerId(ownerId), listType);
    }

    public Page<GoodsDto> searchAll(String search, int page, int size, String sort, String direction) {
        Pageable pageable = buildPageable(page, size, sort, direction);
        Page<Goods> result = (search == null || search.isBlank())
                ? goodsRepository.findAll(pageable)
                : goodsRepository.findByNameContainingIgnoreCase(search, pageable);
        return result.map(g -> modelMapper.map(g, GoodsDto.class));
    }

    public Page<GoodsDto> searchByOwner(UUID ownerId, String search, int page, int size, String sort, String direction) {
        Pageable pageable = buildPageable(page, size, sort, direction);
        Page<Goods> result = (search == null || search.isBlank())
                ? goodsRepository.findByOwnerId(ownerId, pageable)
                : goodsRepository.findByOwnerIdAndNameContainingIgnoreCase(ownerId, search, pageable);
        return result.map(g -> modelMapper.map(g, GoodsDto.class));
    }

    private Pageable buildPageable(int page, int size, String sort, String direction) {
        Sort.Direction dir = "asc".equalsIgnoreCase(direction) ? Sort.Direction.ASC : Sort.Direction.DESC;
        return PageRequest.of(page, size, Sort.by(dir, sort).and(Sort.by(Sort.Direction.ASC, "id")));
    }

    public GoodsDto createGoods(CreateGoodsRequest request, UUID ownerId) {
        Goods goods = Goods.builder()
                .name(request.getName())
                .description(request.getDescription())
                .category(request.getSubcategory().getCategory())
                .subcategory(request.getSubcategory())
                .ownerId(ownerId)
                .price(request.getPrice())
                .quantityAvailable(request.getQuantityAvailable())
                .weight(request.getWeight())
                .origin(request.getOrigin())
                .harvestDate(request.getHarvestDate())
                .build();
        Goods saved = goodsRepository.save(goods);
        return modelMapper.map(saved, GoodsDto.class);
    }

    public GoodsDto updateGoods(UUID id, CreateGoodsRequest request, String userSub, boolean isAdmin) {
        Goods goods = goodsRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Goods not found"));
        checkOwnership(goods, userSub, isAdmin);

        goods.setName(request.getName());
        goods.setDescription(request.getDescription());
        goods.setCategory(request.getSubcategory().getCategory());
        goods.setSubcategory(request.getSubcategory());
        goods.setPrice(request.getPrice());
        goods.setQuantityAvailable(request.getQuantityAvailable());
        goods.setWeight(request.getWeight());
        goods.setOrigin(request.getOrigin());
        goods.setHarvestDate(request.getHarvestDate());

        Goods saved = goodsRepository.save(goods);
        return modelMapper.map(saved, GoodsDto.class);
    }

    public void deleteGoods(UUID id, String userSub, boolean isAdmin) {
        Goods goods = goodsRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Goods not found"));
        checkOwnership(goods, userSub, isAdmin);
        goodsRepository.delete(goods);
    }

    public void produce(UUID id, int amount, String userSub, boolean isAdmin) {
        Optional<Goods> goods = goodsRepository.findById(id);
        if (goods.isPresent()) {
            checkOwnership(goods.get(), userSub, isAdmin);
            goods.get().setQuantityAvailable(goods.get().getQuantityAvailable() + amount);
            goodsRepository.save(goods.get());
        }
    }

    public Optional<GoodsDto> supply(UUID id, int quantity) {
        return supply(id, quantity, null, true);
    }

    public Optional<GoodsDto> supply(UUID id, int quantity, String userSub, boolean isAdmin) {
        Optional<Goods> goods = goodsRepository.findById(id);
        if (goods.isPresent()) {
            checkOwnership(goods.get(), userSub, isAdmin);
            if (goods.get().getQuantityAvailable() >= quantity && quantity > 0) {
                goods.get().setQuantityAvailable(goods.get().getQuantityAvailable() - quantity);
                goodsRepository.save(goods.get());
                return Optional.of(modelMapper.map(goods.get(), GoodsDto.class));
            }
        }
        return Optional.empty();
    }

    @Transactional
    public GoodsDto sell(UUID id, int amount, String userSub, boolean isAdmin) {
        Goods goods = goodsRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Goods not found"));
        checkOwnership(goods, userSub, isAdmin);

        if (amount <= 0 || goods.getQuantityAvailable() < amount) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid quantity");
        }

        goods.setQuantityAvailable(goods.getQuantityAvailable() - amount);
        goods.setQuantityForMarket(goods.getQuantityForMarket() + amount);
        goodsRepository.save(goods);

        return modelMapper.map(goods, GoodsDto.class);
    }

    @Transactional
    public ReserveResponse reserve(ReserveRequest request) {
        for (ReserveRequest.ReserveItem item : request.getItems()) {
            int updated = goodsRepository.reduceQuantityForMarket(item.getGoodsId(), item.getQuantity());
            if (updated == 0) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        buildReserveFailureMessage(item.getGoodsId(), item.getQuantity()));
            }
        }
        return new ReserveResponse(true, null, null, 0);
    }

    @Transactional
    public void restore(ReserveRequest request) {
        for (ReserveRequest.ReserveItem item : request.getItems()) {
            goodsRepository.restoreQuantityForMarket(item.getGoodsId(), item.getQuantity());
        }
    }

    private String buildReserveFailureMessage(UUID goodsId, int requested) {
        Goods goods = goodsRepository.findById(goodsId).orElse(null);
        if (goods == null) {
            return "Goods not found: " + goodsId;
        }
        return goods.getName() + " — only " + goods.getQuantityForMarket() + " available, requested " + requested;
    }

    private void checkOwnership(Goods goods, String userSub, boolean isAdmin) {
        if (isAdmin) return;
        if (!goods.getOwnerId().toString().equals(userSub)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only modify your own goods");
        }
    }
}
