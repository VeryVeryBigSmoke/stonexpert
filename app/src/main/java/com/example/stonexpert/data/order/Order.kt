package com.example.stonexpert.data.order

import android.os.Parcelable
import com.example.stonexpert.data.Address
import com.example.stonexpert.data.CartProduct
import kotlinx.parcelize.Parcelize
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random.Default.nextLong

@Parcelize
data class Order(
    val orderStatus: String = "",
    val totalPrice: Float = 0f,
    val products: List<CartProduct> = emptyList(),
    val address: Address = Address(),
    val date: String = SimpleDateFormat("dd-MM-yyyy", Locale.ENGLISH).format(Date()),
    val orderId: Long = nextLong(0, 1000000000000000000) + totalPrice.toLong(),
    val userId: String = "",
    val userEmail: String = ""
): Parcelable {
}
