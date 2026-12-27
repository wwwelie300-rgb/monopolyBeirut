package com.example.monopolibeirut

data class Player(
    var name: String,
    var money: Int = 1500,
    var position: Int = 0,
    var inJail: Boolean = false,
    var properties: MutableList<Property> = mutableListOf<Property>()
)