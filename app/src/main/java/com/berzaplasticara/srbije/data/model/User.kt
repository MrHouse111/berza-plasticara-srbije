package com.berzaplasticara.srbije.data.model

data class User(
    val uid: String = "",
    val displayName: String = "",
    val email: String = "",
    val phoneNumber: String = "",
    val companyName: String = "",
    val profileImageUrl: String = "",
    val pib: String = "",
    val maticniBroj: String = "",
    val isVerifiedCompany: Boolean = false,
    val positiveRatings: Int = 0,
    val negativeRatings: Int = 0,
    val fcmToken: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
