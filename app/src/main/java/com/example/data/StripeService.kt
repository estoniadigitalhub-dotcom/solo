package com.example.data

import com.example.BuildConfig
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.Header
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class StripePaymentIntentResponse(
    val id: String,
    val client_secret: String?
)

interface StripeApiService {
    @FormUrlEncoded
    @POST("v1/payment_intents")
    suspend fun createPaymentIntent(
        @Header("Authorization") authorization: String,
        @Field("amount") amount: Int,
        @Field("currency") currency: String,
        @Field("automatic_payment_methods[enabled]") automaticPaymentMethodsEnabled: Boolean = true
    ): StripePaymentIntentResponse
}

object StripeClient {
    private const val BASE_URL = "https://api.stripe.com/"

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    private val service: StripeApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(StripeApiService::class.java)
    }

    suspend fun createPaymentIntent(amountCents: Int, currency: String = "usd"): String? {
        val secretKey = BuildConfig.STRIPE_SECRET_KEY
        if (secretKey.isEmpty() || secretKey == "sk_test_placeholder_key") {
            throw IllegalStateException("Stripe Secret Key is missing or default placeholder. Please configure your key in the Secrets panel.")
        }
        val authorizationHeader = "Bearer $secretKey"
        val response = service.createPaymentIntent(
            authorization = authorizationHeader,
            amount = amountCents,
            currency = currency
        )
        return response.client_secret
    }
}
