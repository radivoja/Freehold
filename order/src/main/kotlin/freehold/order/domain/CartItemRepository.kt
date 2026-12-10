package freehold.order.domain

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface CartItemRepository : JpaRepository<CartItem, UUID> {
    fun findByCustomerId(customerId: UUID): List<CartItem>
    fun findByCustomerIdAndGoodsId(customerId: UUID, goodsId: UUID): CartItem?
    fun deleteByCustomerId(customerId: UUID)
}
