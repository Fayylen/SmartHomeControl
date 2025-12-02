package com.example.androidlabs.data.model

data class Device(
    val id: Int,
    val name: String,
    val type: String,
    val iconRes: Int,
    var isExpanded: Boolean = false
)
