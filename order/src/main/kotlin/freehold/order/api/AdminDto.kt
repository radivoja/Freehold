package freehold.order.api

import java.time.Instant

data class AdminUserResponse(
    val sub: String,
    val email: String,
    val role: String?,
    val status: String,
    val createdAt: Instant?
)
