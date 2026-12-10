package freehold.order.api

import freehold.order.service.AdminService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/admin")
class AdminController(private val adminService: AdminService) {

    @GetMapping("/users")
    fun listUsers(): List<AdminUserResponse> = adminService.listUsers()
}
