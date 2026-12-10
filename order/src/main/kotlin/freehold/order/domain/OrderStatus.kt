package freehold.order.domain

enum class OrderStatus {
    PENDING,
    PLACED,
    CONFIRMED,
    SHIPPED,
    DELIVERED,
    CANCELLING,
    CANCELLED,
    FAILED
}
