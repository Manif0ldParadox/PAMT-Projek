package com.charichain.app.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class CreateDonationRes(
    val donationId: Int,
    val paymentMethod: String,
    val redirectUrl: String? = null,
    val qrisUrl: String? = null
)
