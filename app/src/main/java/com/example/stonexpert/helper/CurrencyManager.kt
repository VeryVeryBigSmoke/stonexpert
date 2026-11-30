package com.example.stonexpert.helper

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.math.BigDecimal
import java.math.RoundingMode
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

/**
 * Frankfurter API anlık döviz kurlarını çekme
 * kurları önbelleğe alma, fiyat dönüşümlerini yöneten class
 */
object CurrencyManager {
    private const val PREFS_NAME = "app_prefs"
    private const val KEY_CURRENCY = "selected_currency"
    private const val KEY_RATES_JSON = "cached_rates_json"

    /**
     * Kullanıcının tercih ettiği para birimi kodunu döndürür
     */
    fun getSelectedCurrency(context: Context): String {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_CURRENCY, "TRY") ?: "TRY"
    }

    /**
     * Kullanıcının seçtiği yeni para birimi kodunu SharedPreferences içerisine kaydeder.
     */
    fun setSelectedCurrency(context: Context, code: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_CURRENCY, code)
            .apply()
    }

    /**
     * Verilen para birimi koduna karşılık gelen sembolü döndürür
     */
    fun getCurrencySymbol(code: String): String {
        return when (code) {
            "USD" -> "$"
            "EUR" -> "€"
            "GBP" -> "£"
            "SAR" -> "﷼"
            else -> "₺"
        }
    }

    /**
     * Frankfurter API üzerinden canlı TL bazlı döviz kurlarını çeker ve yerel SharedPreferences önbelleğine kaydeder
     * İnternet bağlantısı olmaması veya sunucu hatası durumında false döndürür
     */
    suspend fun fetchAndCacheRates(context: Context): Boolean = withContext(Dispatchers.IO) {
        try {
            val url = URL("https://api.frankfurter.app/latest?from=TRY")
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 5000
            connection.readTimeout = 5000

            if (connection.responseCode == 200) {
                val jsonString = connection.inputStream.bufferedReader().use { it.readText() }
                context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putString(KEY_RATES_JSON, jsonString)
                    .apply()
                return@withContext true
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return@withContext false
    }

    /**
     * Önbelleğe alınmış JSON verisinden belirtilen para birimine ait döviz kurunu okur
     * Suudi Arabistan Riyali için USD çapraz kuru üzerinden hesaplama yapar
     */
    fun getExchangeRate(context: Context, currencyCode: String): Double {
        if (currencyCode == "TRY") return 1.0

        val jsonString = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_RATES_JSON, null)

        if (!jsonString.isNullOrBlank()) {
            try {
                val json = JSONObject(jsonString)
                val rates = json.optJSONObject("rates")
                if (rates != null) {
                    when (currencyCode) {
                        "USD" -> return rates.optDouble("USD", 0.0)
                        "EUR" -> return rates.optDouble("EUR", 0.0)
                        "GBP" -> return rates.optDouble("GBP", 0.0)
                        "SAR" -> {
                            val usdRate = rates.optDouble("USD", 0.0)
                            if (usdRate > 0) {
                                val usdRateBD = BigDecimal.valueOf(usdRate)
                                val sarFactorBD = BigDecimal("3.75")
                                return usdRateBD.multiply(sarFactorBD).toDouble()
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return 0.0
    }

    /**
     * TL cinsinden verilen fiyatı seçili para birimine dönüştürür
     */
    fun convertPrice(priceInTRY: Double, context: Context): Pair<Double, String> {
        val selectedCode = getSelectedCurrency(context)
        val rate = getExchangeRate(context, selectedCode)

        return if (rate > 0.0) {
            val priceBD = BigDecimal.valueOf(priceInTRY)
            val rateBD = BigDecimal.valueOf(rate)
            val convertedBD = priceBD.multiply(rateBD).setScale(2, RoundingMode.HALF_UP)
            val symbol = getCurrencySymbol(selectedCode)
            Pair(convertedBD.toDouble(), symbol)
        } else {
            val priceBD = BigDecimal.valueOf(priceInTRY).setScale(2, RoundingMode.HALF_UP)
            Pair(priceBD.toDouble(), "₺")
        }
    }

    /**
     * TL cinsinden fiyatı dönüştürüp para birimi sembolüyle birlikte formatlanmış String olarak döndürür
     * showDecimals false ise küsuratları yuvarlayarak tam sayı gösterir
     */
    fun formatPrice(priceInTRY: Double, context: Context, showDecimals: Boolean = true): String {
        val (convertedPrice, symbol) = convertPrice(priceInTRY, context)
        return if (showDecimals) {
            String.format(Locale.US, "%s %.2f", symbol, convertedPrice)
        } else {
            val roundedPrice = BigDecimal.valueOf(convertedPrice).setScale(0, RoundingMode.HALF_UP).toLong()
            String.format(Locale.US, "%s %d", symbol, roundedPrice)
        }
    }

    /**
     * Metreküp fiyatını formatlar formatPrice fonksiyonu ile aynı mantık
     */
    fun formatPricePerM3(priceInTRY: Double, context: Context): String {
        val (convertedPrice, symbol) = convertPrice(priceInTRY, context)
        return String.format(Locale.US, "%s %.2f / m³", symbol, convertedPrice)
    }
}
