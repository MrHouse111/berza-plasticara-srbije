package com.berzaplasticara.srbije.data.model

data class ForumPost(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val title: String = "",
    val content: String = "",
    val category: String = "Opšte",
    val commentCount: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)

data class ForumComment(
    val id: String = "",
    val postId: String = "",
    val userId: String = "",
    val userName: String = "",
    val text: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
