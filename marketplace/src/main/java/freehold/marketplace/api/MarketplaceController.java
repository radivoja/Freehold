package freehold.marketplace.api;

import freehold.marketplace.service.MarketplaceService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/market")
public class MarketplaceController {
    private final MarketplaceService marketplaceService;

    @GetMapping
    public ResponseEntity<Page<MarketplaceListingDto>> getListings(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sort,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(required = false) String search) {
        return new ResponseEntity<>(marketplaceService.search(search, page, size, sort, direction), HttpStatus.OK);
    }
}
