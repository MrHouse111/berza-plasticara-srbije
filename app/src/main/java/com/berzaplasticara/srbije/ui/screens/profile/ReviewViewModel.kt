package com.berzaplasticara.srbije.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.berzaplasticara.srbije.data.model.Review
import com.berzaplasticara.srbije.data.repository.AuthRepository
import com.berzaplasticara.srbije.data.repository.ReviewRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ReviewViewModel(
    private val reviewRepository: ReviewRepository = ReviewRepository(),
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _reviews = MutableStateFlow<List<Review>>(emptyList())
    val reviews: StateFlow<List<Review>> = _reviews.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun loadReviewsForUser(userId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            reviewRepository.getUserReviewsFlow(userId).collect { list ->
                _reviews.value = list
                _isLoading.value = false
            }
        }
    }

    fun addReview(
        targetUserId: String,
        oglasId: String,
        oglasTitle: String,
        isPositive: Boolean,
        comment: String,
        onSuccess: () -> Unit
    ) {
        val user = authRepository.currentUser ?: return
        viewModelScope.launch {
            val userData = authRepository.getCurrentUserData()
            val reviewerName = userData?.displayName ?: user.email ?: "Korisnik"

            val review = Review(
                reviewerId = user.uid,
                reviewerName = reviewerName,
                targetUserId = targetUserId,
                oglasId = oglasId,
                oglasTitle = oglasTitle,
                isPositive = isPositive,
                comment = comment
            )

            val result = reviewRepository.addReview(review)
            if (result.isSuccess) {
                onSuccess()
            }
        }
    }
}
