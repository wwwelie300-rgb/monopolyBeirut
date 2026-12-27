package com.example.monopolibeirut

data class Property(
    var position: Int,
    var name: String,
    var price: Int,
    var rent: Int,
    var type: String,
    var owner: String? = null
)