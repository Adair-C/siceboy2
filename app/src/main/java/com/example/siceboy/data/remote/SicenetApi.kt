package com.example.siceboy.data.remote

import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface SicenetApi {

    @POST("wsalumnos.asmx")
    suspend fun callSoap(
        @Header("SOAPAction") soapAction: String,
        @Header("Content-Type") contentType: String = "text/xml; charset=utf-8",
        @Header("Accept") accept: String = "text/xml",
        @Body body: RequestBody
    ): Response<String>
}
