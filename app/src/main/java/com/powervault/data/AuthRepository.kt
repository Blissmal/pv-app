package com.powervault.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.powervault.domain.PVUser
import com.powervault.domain.Result
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {

    val currentUser: FirebaseUser? get() = auth.currentUser

    val authState: Flow<FirebaseUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { trySend(it.currentUser) }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    suspend fun signUp(
        email: String,
        password: String,
        displayName: String,
        phone: String
    ): Result<PVUser> = try {
        val result = auth.createUserWithEmailAndPassword(email, password).await()
        val uid = result.user!!.uid
        val accountNumber = generateAccountNumber()
        val user = PVUser(
            uid = uid,
            email = email,
            displayName = displayName,
            accountNumber = accountNumber,
            phone = phone
        )
        firestore.collection("users").document(uid).set(user).await()
        Result.Success(user)
    } catch (e: Exception) {
        Result.Error(e.message ?: "Sign up failed", e)
    }

    suspend fun signIn(email: String, password: String): Result<FirebaseUser> = try {
        val result = auth.signInWithEmailAndPassword(email, password).await()
        Result.Success(result.user!!)
    } catch (e: Exception) {
        Result.Error(e.message ?: "Sign in failed", e)
    }

    suspend fun getUser(uid: String): Result<PVUser> = try {
        val doc = firestore.collection("users").document(uid).get().await()
        val user = doc.toObject(PVUser::class.java)
        if (user != null) Result.Success(user)
        else Result.Error("User profile not found")
    } catch (e: Exception) {
        Result.Error(e.message ?: "Failed to load user", e)
    }

    fun signOut() = auth.signOut()

    private fun generateAccountNumber(): String {
        val year = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
        val rand = (10000..99999).random()
        return "PV-$year-$rand"
    }
}
