package com.example.androidlabs.data.model

data class User(
    val id: Long = 0,
    val login: String,
    val address: String,
    val password: String,
    val homeLat: Double = 0.0,
    val homeLon: Double = 0.0
)
