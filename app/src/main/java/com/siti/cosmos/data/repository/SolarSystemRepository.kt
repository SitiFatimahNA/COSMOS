package com.siti.cosmos.data.repository

import com.siti.cosmos.data.model.PLANET_API_IDS
import com.siti.cosmos.data.model.SolarBody
import com.siti.cosmos.data.remote.RetrofitClient

class SolarSystemRepository {
    private val api = RetrofitClient.solarApi

    /** Fetch live planet data for a given English planet name ("Mercury", "Mars", etc.) */
    suspend fun getPlanetData(nameEn: String): ApiResult<SolarBody> {
        val apiId = PLANET_API_IDS[nameEn]
            ?: return ApiResult.Error("Unknown planet: $nameEn")
        return try {
            ApiResult.Success(api.getBody(apiId))
        } catch (e: retrofit2.HttpException) {
            ApiResult.Error("Network error (${e.code()})", e.code())
        } catch (e: java.net.UnknownHostException) {
            ApiResult.Error("No internet connection.")
        } catch (e: java.net.SocketTimeoutException) {
            ApiResult.Error("Connection timed out.")
        } catch (e: Exception) {
            ApiResult.Error("Error: ${e.localizedMessage}")
        }
    }
}
