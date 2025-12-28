package com.example.myapplication.network

import com.example.myapplication.model.Character
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface RetrofitNetworkApi {
    @GET("api/characters?pageSize=50")
    suspend fun getCharacters(@Query("page") page:Int?): Response<List<Character>>

    @GET(value = "api/characters/{id}")
    suspend fun getCharacterById(@Path("id") id: Int): Response<Character>
}


