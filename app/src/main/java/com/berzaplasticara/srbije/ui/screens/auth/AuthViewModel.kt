package com.berzaplasticara.srbije.ui.screens.auth

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.berzaplasticara.srbije.data.model.User
import com.berzaplasticara.srbije.data.repository.AuthRepository
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface AuthUiState {
    object Idle : AuthUiState
    object Loading : AuthUiState
    data class Success(val user: User) : AuthUiState
    data class Error(val message: String) : AuthUiState
    data class NoGoogleAccountError(val message: String) : AuthUiState
}

class AuthViewModel(
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    val isUserLoggedIn: Boolean get() = authRepository.currentUser != null

    init {
        viewModelScope.launch {
            authRepository.ensureTestAccountExists()
            if (isUserLoggedIn) {
                syncFcmToken()
            }
        }
    }

    fun syncFcmToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful && task.result != null) {
                val token = task.result
                viewModelScope.launch {
                    authRepository.updateFcmToken(token)
                }
            }
        }
    }

    fun login(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            _uiState.value = AuthUiState.Error("Molimo unesite e-mail i lozinku")
            return
        }
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val result = authRepository.login(email, pass)
            result.fold(
                onSuccess = { user ->
                    syncFcmToken()
                    _uiState.value = AuthUiState.Success(user)
                },
                onFailure = { e -> _uiState.value = AuthUiState.Error(mapAuthError(e)) }
            )
        }
    }

    fun register(email: String, pass: String, name: String, phone: String, company: String) {
        if (email.isBlank() || pass.isBlank() || name.isBlank()) {
            _uiState.value = AuthUiState.Error("Popunite obavezna polja (ime, email, lozinka)")
            return
        }
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val result = authRepository.register(email, pass, name, phone, company)
            result.fold(
                onSuccess = { user ->
                    syncFcmToken()
                    _uiState.value = AuthUiState.Success(user)
                },
                onFailure = { e -> _uiState.value = AuthUiState.Error(mapAuthError(e)) }
            )
        }
    }

    fun loginWithGoogle(context: Context, webClientId: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            try {
                val credentialManager = CredentialManager.create(context)
                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(webClientId)
                    .setAutoSelectEnabled(false)
                    .build()

                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()

                val result = credentialManager.getCredential(
                    request = request,
                    context = context
                )

                val credential = result.credential
                if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                    val idToken = googleIdTokenCredential.idToken

                    val authResult = authRepository.signInWithGoogleCredential(idToken)
                    authResult.fold(
                        onSuccess = { user ->
                            syncFcmToken()
                            _uiState.value = AuthUiState.Success(user)
                        },
                        onFailure = { e -> _uiState.value = AuthUiState.Error(mapAuthError(e)) }
                    )
                } else {
                    _uiState.value = AuthUiState.Error("Nepodržan tip kredencijala za prijavu")
                }
            } catch (e: GetCredentialCancellationException) {
                _uiState.value = AuthUiState.Idle
            } catch (e: NoCredentialException) {
                _uiState.value = AuthUiState.NoGoogleAccountError(
                    "Na vašem uređaju nije pronađen nijedan aktivan Google nalog. Dodajte Google nalog u podešavanjima uređaja ili se registrujte putem e-mail adrese."
                )
            } catch (e: Exception) {
                if (e.javaClass.simpleName.contains("NoCredential") || e.message?.contains("No credentials", ignoreCase = true) == true) {
                    _uiState.value = AuthUiState.NoGoogleAccountError(
                        "Na vašem uređaju nije pronađen nijedan aktivan Google nalog. Dodajte Google nalog u podešavanjima uređaja ili se registrujte putem e-mail adrese."
                    )
                } else {
                    _uiState.value = AuthUiState.Error(mapAuthError(e))
                }
            }
        }
    }

    private fun mapAuthError(e: Throwable): String {
        val msg = e.localizedMessage ?: ""
        return when {
            msg.contains("operation is not allowed", ignoreCase = true) || msg.contains("disabled", ignoreCase = true) ->
                "Prijava e-mailom trenutno nije omogućena u Firebase konzoli. Potrebno je omogućiti 'Email/Password' u Firebase Authentication podešavanjima."
            msg.contains("invalid-credential", ignoreCase = true) || msg.contains("wrong password", ignoreCase = true) || msg.contains("INVALID_LOGIN_CREDENTIALS", ignoreCase = true) ->
                "Pogrešna e-mail adresa ili lozinka. Proverite unete podatke."
            msg.contains("user-not-found", ignoreCase = true) ->
                "Korisnik sa ovom e-mail adresom ne postoji. Registrujte se besplatno."
            msg.contains("email-already-in-use", ignoreCase = true) ->
                "Ova e-mail adresa je već registrovana na sistemu."
            else -> msg.ifBlank { "Došlo je do neočekivane greške. Pokušajte ponovo." }
        }
    }

    fun logout() {
        authRepository.logout()
        _uiState.value = AuthUiState.Idle
    }

    fun resetState() {
        _uiState.value = AuthUiState.Idle
    }
}
