package com.example.stonexpert.helper

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * OpenStreetMap Nominatim API
 */
data class NominatimResult(
    val displayName: String,
    val road: String,
    val district: String,
    val city: String,
    val lat: Double,
    val lon: Double
)

/**
 * OpenStreetMap Nominatim adres arama
 */
object NominatimManager {

    /**
     * canlı adres araması
     */
    suspend fun searchAddress(query: String): List<NominatimResult> = withContext(Dispatchers.IO) {
        if (query.length < 3) return@withContext emptyList()

        try {
            val encodedQuery = URLEncoder.encode(query, "UTF-8")
            val urlString = "https://nominatim.openstreetmap.org/search?q=$encodedQuery&format=json&addressdetails=1&accept-language=tr&countrycodes=tr&limit=5"
            val url = URL(urlString)
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.setRequestProperty("User-Agent", "StoneXpert-AndroidApp/1.0")
            connection.connectTimeout = 5000
            connection.readTimeout = 5000

            if (connection.responseCode == 200) {
                val jsonString = connection.inputStream.bufferedReader().use { it.readText() }
                val jsonArray = JSONArray(jsonString)
                val results = mutableListOf<NominatimResult>()

                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    val result = parseJsonObject(obj)
                    if (result != null) {
                        results.add(result)
                    }
                }
                return@withContext results
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return@withContext emptyList()
    }

    /**
     * Verilen GPS koordinatlarını Türkçe açık adrese dönüştür
     * Mantık olarak searchAddress
     * parseJsonObject ile işle
     */
    suspend fun reverseGeocode(lat: Double, lon: Double): NominatimResult? = withContext(Dispatchers.IO) {
        try {
            val urlString = "https://nominatim.openstreetmap.org/reverse?lat=$lat&lon=$lon&format=json&addressdetails=1&accept-language=tr"
            val url = URL(urlString)
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.setRequestProperty("User-Agent", "StoneXpert-AndroidApp/1.0")
            connection.connectTimeout = 5000
            connection.readTimeout = 5000

            if (connection.responseCode == 200) {
                val jsonString = connection.inputStream.bufferedReader().use { it.readText() }
                val obj = JSONObject(jsonString)
                return@withContext parseJsonObject(obj)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return@withContext null
    }

    /**
     * Nominatim API yanıtındaki JSON nesnesini NominatimResult veri modeline dönüştür
     */
    private fun parseJsonObject(obj: JSONObject): NominatimResult? {
        try {
            val displayName = obj.optString("display_name", "")
            val lat = obj.optDouble("lat", 0.0)
            val lon = obj.optDouble("lon", 0.0)
            val address = obj.optJSONObject("address")

            var road = ""
            var district = ""
            var city = ""

            if (address != null) {
                val r = address.optString("road", "")
                val pedestrian = address.optString("pedestrian", "")
                val suburb = address.optString("suburb", "")
                val neighbourhood = address.optString("neighbourhood", "")

                road = listOf(r, pedestrian, neighbourhood, suburb).firstOrNull { it.isNotBlank() } ?: ""

                val cityDistrict = address.optString("city_district", "")
                val dist = address.optString("district", "")
                val county = address.optString("county", "")
                val town = address.optString("town", "")

                district = listOf(cityDistrict, dist, county, town).firstOrNull { it.isNotBlank() } ?: ""

                val c = address.optString("city", "")
                val province = address.optString("province", "")
                val state = address.optString("state", "")

                city = listOf(c, province, state).firstOrNull { it.isNotBlank() } ?: ""
            }

            return NominatimResult(
                displayName = displayName,
                road = road,
                district = district,
                city = city,
                lat = lat,
                lon = lon
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return null
    }
}
