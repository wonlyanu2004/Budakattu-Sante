package com.example.budakattu_sante

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

// --- Data Models ---
data class LoginRequest(
    val username: String,
    val pin: String,
    val role: String? = null
)

data class LoginResponse(
    val success: Boolean,
    val message: String,
    val role: String?,
    val username: String?
)

data class ProductRequest(
    val name: String,
    val material: String = "",
    val description: String,
    val price: String,
    val quality: String,
    val sourceFamilyName: String,
    val villageName: String,
    val stockLimit: Int
)

// Shared product model for list responses
data class Product(
    val _id: String?,
    val name: String,
    val material: String = "",
    val description: String,
    val price: String,
    val quality: String,
    val sourceFamilyName: String,
    val villageName: String,
    val stockLimit: Int
)

data class ProductResponse(val success: Boolean, val message: String)

// --- API Interface ---
interface ApiService {
    @POST("api/auth/login")
    suspend fun loginUser(@Body request: LoginRequest): LoginResponse

    @POST("api/auth/register")
    suspend fun registerUser(@Body request: LoginRequest): ProductResponse

    @POST("api/auth/buyer-login")
    suspend fun loginBuyer(@Body request: LoginRequest): LoginResponse

    @POST("api/products/add")
    suspend fun addProduct(@Body request: ProductRequest): ProductResponse

    @GET("api/products")
    suspend fun getProducts(): List<Product>
}

// --- Retrofit Instance ---
object RetrofitClient {
    private const val BASE_URL = "http://10.0.2.2:5000/"

    val instance: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
