package com.example.stonexpert.data

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class CartProduct(
    val product: Product,
    val quantity: Int,
    val en: Double = 0.0,
    val boy: Double = 0.0,
    val kalinlik: Double = 0.0
): Parcelable{
    constructor() : this(Product(), 1, 0.0, 0.0, 0.0)
    constructor(product: Product, quantity: Int) : this(product, quantity, 0.0, 0.0, 0.0)
}
