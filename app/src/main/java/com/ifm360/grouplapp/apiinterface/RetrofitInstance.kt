package com.ifm360.grouplapp.apiinterface

import com.google.gson.GsonBuilder
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

const val BASE_URL = "https://ifm360.in/GroupL/webservices/GroupLApp.asmx/"
const val Other_Base_Url = "https://app.dexgo.co:3000/api/"
const val web_page_url = "https://groupllettermodule.maxus.co.in/api/"

object RetrofitInstance {

    private val retrofit:Retrofit by lazy {
        Retrofit.Builder().baseUrl(BASE_URL).addConverterFactory(GsonConverterFactory.create (
            GsonBuilder().setLenient().create())).client(provideClient()).build()
    }

    val apiInstance :ApiInterface by lazy {
        retrofit.create(ApiInterface::class.java)
    }

    private fun provideClient(): OkHttpClient {
        val interceptor = HttpLoggingInterceptor()
        interceptor.level = HttpLoggingInterceptor.Level.BODY
        /*return OkHttpClient.Builder().addInterceptor(interceptor)
            .connectTimeout(5000,TimeUnit.SECONDS)
            .readTimeout(5000,TimeUnit.SECONDS)
            .build()*/
        return OkHttpClient.Builder()
            .addInterceptor(interceptor)
            .readTimeout(180,TimeUnit.SECONDS)
            .connectTimeout(60,TimeUnit.SECONDS)
            .build()
    }
}

object RetrofitInstanceB {
    private val retrofit:Retrofit by lazy {
        Retrofit.Builder().baseUrl(Other_Base_Url).addConverterFactory(GsonConverterFactory.create (
            GsonBuilder().setLenient().create())).client(provideClient()).build()
    }

    val apiInstance :ApiInterface by lazy {
        retrofit.create(ApiInterface::class.java)
    }

    private fun provideClient(): OkHttpClient {
        val interceptor = HttpLoggingInterceptor()
        interceptor.level = HttpLoggingInterceptor.Level.BODY
        /*return OkHttpClient.Builder().addInterceptor(interceptor)
            .connectTimeout(5000,TimeUnit.SECONDS)
            .readTimeout(5000,TimeUnit.SECONDS)
            .build()*/
        return OkHttpClient.Builder()
            .addInterceptor(interceptor)
            .readTimeout(180,TimeUnit.SECONDS)
            .connectTimeout(60,TimeUnit.SECONDS)
            .build()
    }


}

object RetrofitInstanceC {
    private val retrofit:Retrofit by lazy {
        Retrofit.Builder().baseUrl(web_page_url).addConverterFactory(GsonConverterFactory.create (
            GsonBuilder().setLenient().create())).client(provideClient()).build()
    }

    val apiInstance :ApiInterface by lazy {
        retrofit.create(ApiInterface::class.java)
    }

    private fun provideClient(): OkHttpClient {
        val interceptor = HttpLoggingInterceptor()
        interceptor.level = HttpLoggingInterceptor.Level.BODY
        /*return OkHttpClient.Builder().addInterceptor(interceptor)
            .connectTimeout(5000,TimeUnit.SECONDS)
            .readTimeout(5000,TimeUnit.SECONDS)
            .build()*/
        return OkHttpClient.Builder()
            .addInterceptor(interceptor)
            .readTimeout(180,TimeUnit.SECONDS)
            .connectTimeout(60,TimeUnit.SECONDS)
            .build()
    }

}