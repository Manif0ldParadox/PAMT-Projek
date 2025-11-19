package com.charichain.app.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Donation(
    val id: Int,
    val amount: Long,
    val paymentStatus: String,
    val createdAt: String,
    val campaignId: Int? = null,
    val paymentMethod: String? = null,
    val chainTxHash: String? = null,   // penting untuk explorer
    val chainNetwork: String? = null
)
