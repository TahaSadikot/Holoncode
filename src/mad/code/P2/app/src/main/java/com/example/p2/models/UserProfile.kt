package com.example.p2.models

import kotlinx.serialization.Serializable

@Serializable
data class UserProfile(
    val name: String,
    val email: String
)
