package freehold.order.api

import freehold.order.service.CartService
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/cart")
class CartController(private val cartService: CartService) {

    @GetMapping("/{customerId}")
    fun getCart(@PathVariable customerId: UUID): List<CartItemResponse> =
        cartService.getCart(customerId)

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun addItem(@RequestBody request: AddToCartRequest): CartItemResponse =
        cartService.addItem(request)

    @PatchMapping("/{id}")
    fun updateQuantity(@PathVariable id: UUID, @RequestParam quantity: Int): CartItemResponse =
        cartService.updateQuantity(id, quantity)

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun removeItem(@PathVariable id: UUID) =
        cartService.removeItem(id)

    @DeleteMapping("/clear/{customerId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun clearCart(@PathVariable customerId: UUID) =
        cartService.clearCart(customerId)
}
