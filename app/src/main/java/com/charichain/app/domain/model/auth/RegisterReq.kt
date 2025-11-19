package com.charichain.app.domain.model.auth

import kotlinx.serialization.Serializable

@Serializable
data class RegisterReq(
    val name: String,
    val email: String,
    val password: String
)
