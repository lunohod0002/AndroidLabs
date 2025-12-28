package com.example.myapplication.network

import android.util.Log
import com.example.myapplication.model.Character
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.mobile.vedroid.kt.extensions.debugging
import kotlinx.serialization.json.Json
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

private const val NETWORK_BASE_URL = "https://www.anapioficeandfire.com/"

class RetrofitService : RetrofitNetworkApi {

    private val networkApi: RetrofitNetworkApi by lazy {
        Retrofit.Builder()
            .baseUrl(NETWORK_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(RetrofitNetworkApi::class.java)
    }

    override suspend fun getCharacters(page:Int?): Response<List<Character>> {

        networkApi.getCharacters(page).let { response ->
            if (response.code() == 200 && response.body() != null) {
                return response
            } else {
                Log.e("Error", response.toString())
                return response

            }
        }
    }

    override suspend fun getCharacterById(id: Int): Response<Character> =
        networkApi.getCharacterById(id)
}

