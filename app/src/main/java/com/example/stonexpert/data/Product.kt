package com.example.stonexpert.data

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Product(
    val id: String,
    val name: String,
    val category: String,
    val price: Double,
    val offerPercentage: Float? = null,
    val description: String? = null,
    val colors: List<Int>? = null,
    val sizes: List<String>? = null,
    val images: List<String>,
    val stockInM3: Double = 0.0
): Parcelable {
    constructor() : this("0", "", "", 0.0, images = emptyList(), stockInM3 = 0.0)
}
