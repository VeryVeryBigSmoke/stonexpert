package com.example.stonexpert.helper

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * offerPercentage alarak orijinal fiyat üzerinden indirimli fiyatı hesapla
 * Yüzde değerini otomatik algılar ve BigDecimal kullanarak küsurat korur
 */
fun Float?.getProductPrice(price: Double): Double {
    if (this == null || this <= 0f) {
        return price
    }
    val priceBD = BigDecimal.valueOf(price)
    val offerBD = BigDecimal.valueOf(this.toDouble())
    val hundred = BigDecimal("100")
    val percentage = if (this >= 1f) offerBD.divide(hundred, 4, RoundingMode.HALF_UP) else offerBD
    val remainingPercentage = BigDecimal.ONE.subtract(percentage)
    val priceAfterOffer = priceBD.multiply(remainingPercentage).setScale(2, RoundingMode.HALF_UP)
    return priceAfterOffer.toDouble()
}
