package com.example.data

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

data class FirebaseApartment(
    val name: String?,
    val tenantPassword: String? = "0000",
    val status: String? = "No Update",
    val timestamp: Long? = 0L,
    val enabled: Boolean? = true
)

interface FirebaseApi {
    @GET("GateMate/apartments.json")
    suspend fun getGateMateApartments(): Map<String, FirebaseApartment>?

    @PUT("GateMate/apartments/{apartmentId}.json")
    suspend fun updateApartment(
        @Path("apartmentId") apartmentId: String,
        @Body apartment: FirebaseApartment
    ): FirebaseApartment

    @PUT("GateMate/apartments/{apartmentId}/status.json")
    suspend fun updateApartmentStatus(
        @Path("apartmentId") apartmentId: String,
        @Body status: String
    ): String

    @PUT("GateMate/apartments/{apartmentId}/tenantPassword.json")
    suspend fun updateApartmentPassword(
        @Path("apartmentId") apartmentId: String,
        @Body password: String
    ): String

    @PUT("GateMate/apartments/{apartmentId}/name.json")
    suspend fun updateApartmentName(
        @Path("apartmentId") apartmentId: String,
        @Body name: String
    ): String

    @DELETE("GateMate/apartments/{apartmentId}.json")
    suspend fun deleteApartment(
        @Path("apartmentId") apartmentId: String
    ): Any?
}

object RetrofitClient {
    private const val BASE_URL = "https://gatemate-3a216-default-rtdb.firebaseio.com/"

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(5, TimeUnit.SECONDS)
        .writeTimeout(5, TimeUnit.SECONDS)
        .build()

    val firebaseApi: FirebaseApi = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(FirebaseApi::class.java)
}
