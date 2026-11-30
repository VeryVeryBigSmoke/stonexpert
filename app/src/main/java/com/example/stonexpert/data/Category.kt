package com.example.stonexpert.data

sealed class Category(val category: String) {
    object Mermer: Category("mermer")
    object Granit: Category("granit")
    object Quartz: Category("quartz")
    object Porselen: Category("porselen")
}
