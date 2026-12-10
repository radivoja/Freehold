package freehold.goods.api;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReserveResponse {

    private boolean success;
    private UUID failedGoodsId;
    private String failedGoodsName;
    private int availableQuantity;
}
