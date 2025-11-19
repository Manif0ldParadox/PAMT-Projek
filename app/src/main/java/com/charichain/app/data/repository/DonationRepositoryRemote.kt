package com.charichain.app.data.repository

import android.content.Context
import com.charichain.app.data.local.TokenDataStore
import com.charichain.app.data.remote.ApiClient
import com.charichain.app.domain.model.Donation
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class DonationRepositoryRemote(context: Context) {
    private val store = TokenDataStore(context)
    private val api by lazy {
        ApiClient.create { runBlocking { store.token.first() } }
    }

    suspend fun mine(): List<Donation> = api.myDonations()
    suspend fun listByCampaign(campaignId: Int): List<Donation> =
        api.getDonationsByCampaign(campaignId)
}
