package com.charichain.app.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class CreateDonationReq(
    val amount: Long,
    val method: String,      // "qris" | "ewallet" | "va"
    val campaignId: Int,
    val donorName: String,
    val donorEmail: String
)
