package freehold.order.api

import freehold.order.domain.CartItem
import java.math.BigDecimal
import java.util.UUID

data class AddToCartRequest(
    val customerId: UUID,
    val goodsId: UUID,
    val goodsName: String,
    val sellerId: UUID,
    val unitPrice: BigDecimal
)

data class CartItemResponse(
    val id: UUID,
    val goodsId: UUID,
    val goodsName: String,
    val sellerId: UUID,
    val unitPrice: BigDecimal,
    val quantity: Int
)

fun CartItem.toResponse() = CartItemResponse(
    id = id!!,
    goodsId = goodsId,
    goodsName = goodsName,
    sellerId = sellerId,
    unitPrice = unitPrice,
    quantity = quantity
)
