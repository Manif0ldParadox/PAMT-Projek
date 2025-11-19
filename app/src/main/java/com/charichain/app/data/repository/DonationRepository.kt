package com.charichain.app.data.repository

import com.charichain.app.domain.model.CreateDonationReq
import com.charichain.app.domain.model.Donation

interface DonationRepository {
    suspend fun listMine(): List<Donation>
    suspend fun listByCampaign(campaignId: Int): List<Donation>
    suspend fun create(req: CreateDonationReq): Donation
}
