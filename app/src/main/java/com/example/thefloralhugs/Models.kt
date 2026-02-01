package com.example.thefloralhugs
data class Product(
    val id: String,
    val title: String,
    val price: Int,
    val category: String,
    val imageRes: Int
)

data class BookingFormState(
    val name: String = "",
    val location: String = "",
    val occasion: String = "",
    val phone: String = "",
    val eventDate: String = "", // "YYYY-MM-DD"
    val selectedItems: List<Product> = emptyList()
)


