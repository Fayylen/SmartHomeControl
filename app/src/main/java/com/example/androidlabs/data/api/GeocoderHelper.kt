package com.example.androidlabs.data.api
import kotlinx.serialization.json.jsonArray
import android.util.Log
import com.example.androidlabs.BuildConfig
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.OkHttpClient
import okhttp3.Request

object GeocoderHelper {

    private val client = OkHttpClient()

    fun getCoordinatesFromAddress(address: String): Pair<Double, Double>? {
        try {
            val url =
                "https://geocode-maps.yandex.ru/1.x/?apikey=${BuildConfig.YANDEX_GEOCODER_API_KEY}&geocode=${address}&format=json"

            Log.d("GeocoderHelper", "Requesting: $url")

            val request = Request.Builder().url(url).build()
            val response = client.newCall(request).execute()
            val body = response.body?.string() ?: return null

            val json = Json.parseToJsonElement(body)
            val pos = json.jsonObject["response"]
                ?.jsonObject?.get("GeoObjectCollection")
                ?.jsonObject?.get("featureMember")
                ?.jsonArray?.firstOrNull()
                ?.jsonObject?.get("GeoObject")
                ?.jsonObject?.get("Point")
                ?.jsonObject?.get("pos")
                ?.jsonPrimitive?.content

            if (pos != null) {
                val parts = pos.split(" ")
                val lon = parts[0].toDouble()
                val lat = parts[1].toDouble()
                Log.d("GeocoderHelper", "Parsed coords: $lat, $lon")
                return Pair(lat, lon)
            }
        } catch (e: Exception) {
            Log.e("GeocoderHelper", "Error: ${e.message}")
        }
        return null
    }
}
