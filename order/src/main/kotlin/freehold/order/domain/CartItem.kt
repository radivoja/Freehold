package freehold.order.domain

import jakarta.persistence.*
import java.math.BigDecimal
import java.util.UUID

@Entity
@Table(name = "cart_items")
class CartItem(

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,

    @Column(name = "customer_id", nullable = false)
    var customerId: UUID = UUID.randomUUID(),

    @Column(name = "goods_id", nullable = false)
    var goodsId: UUID = UUID.randomUUID(),

    @Column(nullable = false, length = 30)
    var goodsName: String = "",

    @Column(name = "seller_id", nullable = false)
    var sellerId: UUID = UUID.randomUUID(),

    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    var unitPrice: BigDecimal = BigDecimal.ZERO,

    @Column(nullable = false)
    var quantity: Int = 0
)
