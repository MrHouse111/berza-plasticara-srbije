package com.berzaplasticara.srbije.data.repository

import android.net.Uri
import com.berzaplasticara.srbije.data.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await

class AuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val storage: FirebaseStorage = FirebaseStorage.getInstance()
) {
    val currentUser get() = auth.currentUser

    fun formatSerbianPhoneNumber(phoneStr: String): String {
        val cleaned = phoneStr.trim().replace(Regex("[\\s\\-/\\(\\)]"), "")
        return when {
            cleaned.startsWith("0") -> "+381" + cleaned.substring(1)
            cleaned.startsWith("381") -> "+$cleaned"
            !cleaned.startsWith("+") -> "+381$cleaned"
            else -> cleaned
        }
    }

    suspend fun uploadProfilePicture(imageUri: Uri): Result<String> {
        val uid = currentUser?.uid ?: return Result.failure(Exception("Korisnik nije prijavljen"))
        return try {
            val storageRef = storage.reference.child("profile_images/$uid.jpg")
            storageRef.putFile(imageUri).await()
            val downloadUrl = storageRef.downloadUrl.await().toString()

            db.collection("users").document(uid).set(
                mapOf("profileImageUrl" to downloadUrl),
                SetOptions.merge()
            ).await()

            val profileUpdates = UserProfileChangeRequest.Builder()
                .setPhotoUri(imageUri)
                .build()
            currentUser?.updateProfile(profileUpdates)?.await()

            Result.success(downloadUrl)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun login(email: String, pass: String): Result<User> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, pass).await()
            val uid = result.user?.uid ?: throw Exception("Neuspela prijava")
            val userSnapshot = db.collection("users").document(uid).get().await()
            val user = userSnapshot.toObject(User::class.java) ?: User(uid = uid, email = email)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun register(email: String, pass: String, name: String, phone: String, company: String): Result<User> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, pass).await()
            val uid = result.user?.uid ?: throw Exception("Neuspela registracija")
            val newUser = User(
                uid = uid,
                displayName = name,
                email = email,
                phoneNumber = phone,
                companyName = company
            )
            db.collection("users").document(uid).set(newUser).await()
            Result.success(newUser)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signInWithPhoneCredential(credential: PhoneAuthCredential): Result<User> {
        return try {
            val authResult = auth.signInWithCredential(credential).await()
            val firebaseUser = authResult.user ?: throw Exception("SMS prijava nije uspela")

            val docRef = db.collection("users").document(firebaseUser.uid)
            val docSnapshot = docRef.get().await()

            val user = if (docSnapshot.exists()) {
                docSnapshot.toObject(User::class.java) ?: User(
                    uid = firebaseUser.uid,
                    phoneNumber = firebaseUser.phoneNumber ?: ""
                )
            } else {
                val newUser = User(
                    uid = firebaseUser.uid,
                    displayName = firebaseUser.phoneNumber ?: "Telefon korisnik",
                    phoneNumber = firebaseUser.phoneNumber ?: ""
                )
                docRef.set(newUser).await()
                newUser
            }
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateFcmToken(token: String) {
        val uid = currentUser?.uid ?: return
        try {
            db.collection("users").document(uid).set(
                mapOf("fcmToken" to token),
                SetOptions.merge()
            ).await()
        } catch (ignored: Exception) {}
    }

    suspend fun ensureTestAccountExists() {
        if (currentUser != null) return

        val testEmail = "test@berzaplasticara.rs"
        val testPass = "TestPassword123!"
        val testName = "Test Plastika DOO"
        val testPhone = "0641234567"
        val testCompany = "Test Plastika DOO"

        try {
            auth.signInWithEmailAndPassword(testEmail, testPass).await()
            auth.signOut()
        } catch (e: Exception) {
            try {
                register(testEmail, testPass, testName, testPhone, testCompany)
                auth.signOut()
            } catch (ignored: Exception) {}
        }
    }

    suspend fun signInWithGoogleCredential(idToken: String): Result<User> {
        return try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val authResult = auth.signInWithCredential(credential).await()
            val firebaseUser = authResult.user ?: throw Exception("Google prijava nije uspela")

            val docRef = db.collection("users").document(firebaseUser.uid)
            val docSnapshot = docRef.get().await()

            val user = if (docSnapshot.exists()) {
                docSnapshot.toObject(User::class.java) ?: User(
                    uid = firebaseUser.uid,
                    displayName = firebaseUser.displayName ?: "",
                    email = firebaseUser.email ?: ""
                )
            } else {
                val newUser = User(
                    uid = firebaseUser.uid,
                    displayName = firebaseUser.displayName ?: "",
                    email = firebaseUser.email ?: "",
                    phoneNumber = firebaseUser.phoneNumber ?: ""
                )
                docRef.set(newUser).await()
                newUser
            }
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getCurrentUserData(): User? {
        val uid = currentUser?.uid ?: return null
        return try {
            val snapshot = db.collection("users").document(uid).get().await()
            snapshot.toObject(User::class.java)
        } catch (e: Exception) {
            null
        }
    }

    fun logout() {
        auth.signOut()
    }
}
