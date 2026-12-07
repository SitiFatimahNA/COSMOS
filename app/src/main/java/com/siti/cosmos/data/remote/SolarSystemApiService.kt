package com.siti.cosmos.data.remote

import com.siti.cosmos.data.model.SolarBody
import retrofit2.http.GET
import retrofit2.http.Path

/**
 * Solar System OpenData API — https://api.le-systeme-solaire.net/en/
 * Free, no API key required. Returns real planetary data.
 */
interface SolarSystemApiService {

    /** Get data for a single body by its French/English id (e.g. "terre", "mars") */
    @GET("rest/bodies/{id}")
    suspend fun getBody(@Path("id") id: String): SolarBody
}
