package com.berzaplasticara.srbije.ui.screens.forum

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.berzaplasticara.srbije.data.model.ForumComment
import com.berzaplasticara.srbije.data.model.ForumPost
import com.berzaplasticara.srbije.data.repository.AuthRepository
import com.berzaplasticara.srbije.data.repository.ForumRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ForumViewModel(
    private val forumRepository: ForumRepository = ForumRepository(),
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _posts = MutableStateFlow<List<ForumPost>>(emptyList())
    val posts: StateFlow<List<ForumPost>> = _posts.asStateFlow()

    private val _comments = MutableStateFlow<List<ForumComment>>(emptyList())
    val comments: StateFlow<List<ForumComment>> = _comments.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _selectedCategory = MutableStateFlow("Sve teme")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    val categories = listOf("Sve teme", "Tehnologija brizganja", "Reciklaža", "Tržište i Cene", "Opšte")
    val isLoggedIn get() = authRepository.currentUser != null

    init {
        loadPosts()
    }

    fun setCategory(category: String) {
        _selectedCategory.value = category
        loadPosts()
    }

    fun loadPosts() {
        viewModelScope.launch {
            _isLoading.value = true
            forumRepository.getForumPostsFlow(_selectedCategory.value).collect { list ->
                _posts.value = list
                _isLoading.value = false
            }
        }
    }

    fun createPost(title: String, content: String, category: String, onSuccess: () -> Unit) {
        val user = authRepository.currentUser ?: return
        if (title.isBlank() || content.isBlank()) return

        viewModelScope.launch {
            val userData = authRepository.getCurrentUserData()
            val name = userData?.displayName ?: user.email ?: "Korisnik"

            val newPost = ForumPost(
                userId = user.uid,
                userName = name,
                title = title,
                content = content,
                category = category
            )

            val result = forumRepository.createForumPost(newPost)
            if (result.isSuccess) {
                onSuccess()
            }
        }
    }

    fun loadComments(postId: String) {
        viewModelScope.launch {
            forumRepository.getForumCommentsFlow(postId).collect { list ->
                _comments.value = list
            }
        }
    }

    fun addComment(postId: String, text: String, onSuccess: () -> Unit) {
        val user = authRepository.currentUser ?: return
        if (text.isBlank()) return

        viewModelScope.launch {
            val userData = authRepository.getCurrentUserData()
            val name = userData?.displayName ?: user.email ?: "Korisnik"

            val comment = ForumComment(
                postId = postId,
                userId = user.uid,
                userName = name,
                text = text
            )

            val result = forumRepository.addForumComment(comment)
            if (result.isSuccess) {
                onSuccess()
            }
        }
    }
}
