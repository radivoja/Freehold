package freehold.order.service

import freehold.order.api.AdminUserResponse
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderClient
import software.amazon.awssdk.services.cognitoidentityprovider.model.AdminListGroupsForUserRequest
import software.amazon.awssdk.services.cognitoidentityprovider.model.ListUsersRequest

@Service
class AdminService(
    private val cognitoClient: CognitoIdentityProviderClient,
    @Value("\${cognito.user-pool-id:}") private val userPoolId: String
) {

    fun listUsers(): List<AdminUserResponse> {
        val response = cognitoClient.listUsers(
            ListUsersRequest.builder().userPoolId(userPoolId).build()
        )

        return response.users().map { user ->
            val attrs = user.attributes().associate { it.name() to it.value() }
            val groups = cognitoClient.adminListGroupsForUser(
                AdminListGroupsForUserRequest.builder()
                    .userPoolId(userPoolId)
                    .username(user.username())
                    .build()
            ).groups().map { it.groupName() }

            AdminUserResponse(
                sub = attrs["sub"] ?: "",
                email = attrs["email"] ?: user.username(),
                role = groups.firstOrNull(),
                status = user.userStatusAsString(),
                createdAt = user.userCreateDate()
            )
        }
    }
}
