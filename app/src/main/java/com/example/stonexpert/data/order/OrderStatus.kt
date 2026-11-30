package com.example.stonexpert.data.order

sealed class OrderStatus(val status: String) {
    object Ordered : OrderStatus("Sipariş Verildi")
    object Canceled : OrderStatus("İptal Edildi")
    object Confirmed : OrderStatus("Onaylandı")
    object Shipped : OrderStatus("Yola Çıktı")
    object Delivered : OrderStatus("Ulaştırıldı")
    object Returned : OrderStatus("İade Edildi")
}

fun getOrderStatus(status: String): OrderStatus{
    return when(status){
        "Ordered", "Sipariş Verildi" -> {
            OrderStatus.Ordered
        }
        "Canceled", "İptal Edildi" -> {
            OrderStatus.Canceled
        }
        "Confirmed", "Onaylandı" -> {
            OrderStatus.Confirmed
        }
        "Shipped", "Yola Çıktı" -> {
            OrderStatus.Shipped
        }
        "Delivered", "Ulaştırıldı" -> {
            OrderStatus.Delivered
        }
        "Returned", "İade Edildi" -> {
            OrderStatus.Returned
        }
        else -> OrderStatus.Ordered
    }
}
