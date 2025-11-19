package com.charichain.app.data.repository

import android.content.Context
import com.charichain.app.data.local.TokenDataStore
import com.charichain.app.data.remote.ApiClient
import com.charichain.app.domain.model.Campaign
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class CampaignRepository(context: Context) {
    private val store = TokenDataStore(context)
    private val api by lazy {
        ApiClient.create { runBlocking { store.token.first() } }
    }

    suspend fun getActiveCampaigns(): List<Campaign> = api.getCampaigns()
    suspend fun getById(id: Int): Campaign = api.getCampaign(id)
    suspend fun create(c: Campaign): Campaign = api.createCampaign(c)
    suspend fun update(id: Int, c: Campaign): Campaign = api.updateCampaign(id, c)
    suspend fun delete(id: Int) = api.deleteCampaign(id)
}
