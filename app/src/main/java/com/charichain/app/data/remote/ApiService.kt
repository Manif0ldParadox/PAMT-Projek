package com.charichain.app.data.remote

import com.charichain.app.domain.model.*
import com.charichain.app.domain.model.auth.*
import okhttp3.MultipartBody
import retrofit2.http.*

interface ApiService {

    // ===== AUTH =====
    @POST("/auth/login")
    suspend fun login(@Body body: LoginReq): LoginRes

    @POST("/auth/register")
    suspend fun register(@Body body: RegisterReq): LoginRes  // backend-mu mengembalikan token + user setelah register

    @GET("/auth/me")
    suspend fun me(): User

    // ===== CAMPAIGN =====
    @GET("/campaigns")
    suspend fun getCampaigns(): List<Campaign>

    @GET("/campaigns/{id}")
    suspend fun getCampaign(@Path("id") id: Int): Campaign

    @POST("/campaigns")
    suspend fun createCampaign(@Body body: Campaign): Campaign

    @PUT("/campaigns/{id}")
    suspend fun updateCampaign(@Path("id") id: Int, @Body body: Campaign): Campaign

    @DELETE("/campaigns/{id}")
    suspend fun deleteCampaign(@Path("id") id: Int)

    // ===== DONATION =====
    @GET("/donations/mine")
    suspend fun myDonations(): List<Donation>

    @GET("/donations/campaign/{id}")
    suspend fun getDonationsByCampaign(@Path("id") campaignId: Int): List<Donation>

    // create payment / charge
    @POST("/payments/charge")
    suspend fun createDonation(@Body body: CreateDonationReq): CreateDonationRes

    // (opsional) upload
    @Multipart
    @POST("/upload/image")
    suspend fun uploadImage(@Part image: MultipartBody.Part): UploadResponse
}

@kotlinx.serialization.Serializable
data class UploadResponse(val url: String)
