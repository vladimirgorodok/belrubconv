package com.example.belrubconv.data

import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Path

interface NationalBankApiService {
    @GET("api/exrates/rates/{currency}")
    fun getExchangeRate(@Path("currency") currency: String): Call<NationalBankResponse>
}

data class NationalBankResponse(
    val Cur_ID: Int,
    val Cur_Code: String,
    val Cur_Abbreviation: String,
    val Cur_Name: String,
    val Cur_Name_Bel: String,
    val Cur_Name_Rus: String,
    val Cur_Scale: Int,
    val Cur_OfficialRate: Double,
    val Cur_Date: String
)