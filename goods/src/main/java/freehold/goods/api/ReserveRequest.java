package freehold.goods.api;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
public class ReserveRequest {

    private List<ReserveItem> items;

    @Data
    @NoArgsConstructor
    public static class ReserveItem {
        private UUID goodsId;
        private int quantity;
    }
}
