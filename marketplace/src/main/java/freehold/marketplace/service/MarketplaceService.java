package freehold.marketplace.service;

import freehold.marketplace.api.MarketplaceListingDto;
import freehold.marketplace.domain.Goods;
import freehold.marketplace.domain.GoodsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderClient;
import software.amazon.awssdk.services.cognitoidentityprovider.model.ListUsersRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.UserType;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MarketplaceService {

    private final GoodsRepository goodsRepository;
    private final CognitoIdentityProviderClient cognitoClient;

    @org.springframework.beans.factory.annotation.Value("${cognito.user-pool-id:}")
    private String userPoolId;

    public Page<MarketplaceListingDto> search(String search, int page, int size, String sort, String direction) {
        Sort.Direction dir = "asc".equalsIgnoreCase(direction) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(dir, sort));

        Page<Goods> result = (search == null || search.isBlank())
                ? goodsRepository.findByQuantityForMarketGreaterThan(0, pageable)
                : goodsRepository.findByNameContainingIgnoreCaseAndQuantityForMarketGreaterThan(search, 0, pageable);

        Set<UUID> ownerIds = result.getContent().stream()
                .map(Goods::getOwnerId)
                .collect(Collectors.toSet());

        Map<UUID, String> sellerNames = lookupSellerNames(ownerIds);

        return result.map(g -> toDto(g, sellerNames));
    }

    private MarketplaceListingDto toDto(Goods goods, Map<UUID, String> sellerNames) {
        MarketplaceListingDto dto = new MarketplaceListingDto();
        dto.setId(goods.getId());
        dto.setName(goods.getName());
        dto.setSubcategory(goods.getSubcategory().name());
        dto.setOwnerId(goods.getOwnerId());
        dto.setSellerName(sellerNames.getOrDefault(goods.getOwnerId(), goods.getOwnerId().toString()));
        dto.setPrice(goods.getPrice());
        dto.setQuantityForMarket(goods.getQuantityForMarket());
        return dto;
    }

    private Map<UUID, String> lookupSellerNames(Set<UUID> ownerIds) {
        if (ownerIds.isEmpty() || userPoolId == null || userPoolId.isBlank()) {
            return Map.of();
        }
        try {
            ListUsersRequest request = ListUsersRequest.builder()
                    .userPoolId(userPoolId)
                    .build();
            return cognitoClient.listUsers(request).users().stream()
                    .filter(u -> {
                        String sub = u.attributes().stream()
                                .filter(a -> a.name().equals("sub"))
                                .map(a -> a.value())
                                .findFirst().orElse("");
                        return ownerIds.contains(safeUuid(sub));
                    })
                    .collect(Collectors.toMap(
                            u -> safeUuid(u.attributes().stream()
                                    .filter(a -> a.name().equals("sub"))
                                    .map(a -> a.value())
                                    .findFirst().orElse("")),
                            u -> u.attributes().stream()
                                    .filter(a -> a.name().equals("email"))
                                    .map(a -> a.value())
                                    .findFirst().orElse(u.username()),
                            (a, b) -> a
                    ));
        } catch (Exception e) {
            return Map.of();
        }
    }

    private UUID safeUuid(String value) {
        try {
            return UUID.fromString(value);
        } catch (Exception e) {
            return new UUID(0, 0);
        }
    }
}
