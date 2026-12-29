package com.berzaplasticara.srbije.data.model

data class Review(
    val id: String = "",
    val reviewerId: String = "",
    val reviewerName: String = "",
    val targetUserId: String = "",
    val oglasId: String = "",
    val oglasTitle: String = "",
    val rating: Int = 5,
    val isPositive: Boolean = true,
    val comment: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
