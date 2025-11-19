package com.charichain.app.domain.model.auth

import com.charichain.app.domain.model.User
import kotlinx.serialization.Serializable

@Serializable
data class LoginRes(
    val token: String,
    val user: User
)
