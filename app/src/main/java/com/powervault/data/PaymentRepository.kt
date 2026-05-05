package com.powervault.data

import android.annotation.SuppressLint
import android.content.Context
import android.provider.Settings
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.powervault.domain.*
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.tasks.await
import java.security.SecureRandom
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PaymentRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    @ApplicationContext private val context: Context
) {

    @SuppressLint("HardwareIds")
    fun getDeviceId(): String {
        return Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ANDROID_ID
        ) ?: UUID.randomUUID().toString()
    }

    suspend fun initiatePayment(
        userId: String,
        plan: PowerPlan,
        method: PaymentMethod,
        phoneOrCard: String
    ): Result<Payment> = try {
        delay(2500)
        val paymentId = UUID.randomUUID().toString()
        val payment = Payment(
            paymentId = paymentId,
            userId    = userId,
            planId    = plan.planId,
            amount    = plan.price,
            method    = method.name,
            status    = PaymentStatus.SUCCESS.name,
            reference = generateReference(method)
        )
        firestore.collection("payments").document(paymentId).set(payment).await()
        Result.Success(payment)
    } catch (e: Exception) {
        Result.Error(e.message ?: "Payment failed", e)
    }

    suspend fun generateToken(
        userId: String,
        payment: Payment,
        plan: PowerPlan
    ): Result<PowerToken> {
        return try {
            val deviceId = getDeviceId()

            // Check: active token on this device for this user
            val deviceQuery = firestore.collection("tokens")
                .whereEqualTo("userId", userId)
                .whereEqualTo("deviceId", deviceId)
                .whereEqualTo("status", TokenStatus.ACTIVE.name)
                .get().await()

            if (!deviceQuery.isEmpty) {
                return Result.Error(
                    "An active token is already bound to this device. " +
                            "Revoke the existing token before generating a new one."
                )
            }

            // Check: active token on any device for this user
            val userQuery = firestore.collection("tokens")
                .whereEqualTo("userId", userId)
                .whereEqualTo("status", TokenStatus.ACTIVE.name)
                .get().await()

            if (!userQuery.isEmpty) {
                return Result.Error(
                    "You have an active token on another device. " +
                            "Each token is bound to a single device."
                )
            }

            val tokenId = UUID.randomUUID().toString()
            val now = Timestamp.now()
            val expiresAt = Timestamp(
                Date(System.currentTimeMillis() + plan.validityDays.toLong() * 86_400_000L)
            )

            val powerToken = PowerToken(
                tokenId = tokenId,
                userId = userId,
                paymentId = payment.paymentId,
                token = generateSecureToken(),
                units = plan.units,
                planId = plan.planId,
                status = TokenStatus.ACTIVE.name,
                deviceId = deviceId,
                activatedAt = now,
                expiresAt = expiresAt,
                createdAt = now
            )

            firestore.collection("tokens").document(tokenId).set(powerToken).await()
            Result.Success(powerToken)
        } catch (e: Exception) {
            Result.Error(e.message ?: "Token generation failed", e)
        }
    }

    suspend fun revokeToken(tokenId: String): Result<Unit> = try {
        firestore.collection("tokens").document(tokenId)
            .update("status", TokenStatus.REVOKED.name).await()
        Result.Success(Unit)
    } catch (e: Exception) {
        Result.Error(e.message ?: "Failed to revoke token", e)
    }

    fun getUserTokens(userId: String): Flow<List<PowerToken>> = callbackFlow {
        val listener = firestore.collection("tokens")
            .whereEqualTo("userId", userId)
            // Removed orderBy to prevent crash if index is missing. Sorting will be done in memory.
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    // Send empty list instead of closing with error to prevent app crash
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val tokens = snapshot?.documents?.mapNotNull {
                    it.toObject(PowerToken::class.java)
                }?.sortedByDescending { it.createdAt } ?: emptyList()
                trySend(tokens)
            }
        awaitClose { listener.remove() }
    }

    fun getUserPayments(userId: String): Flow<List<Payment>> = callbackFlow {
        val listener = firestore.collection("payments")
            .whereEqualTo("userId", userId)
            // Removed orderBy to prevent crash if index is missing. Sorting will be done in memory.
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    // Send empty list instead of closing with error to prevent app crash
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val payments = snapshot?.documents?.mapNotNull {
                    it.toObject(Payment::class.java)
                }?.sortedByDescending { it.createdAt } ?: emptyList()
                trySend(payments)
            }
        awaitClose { listener.remove() }
    }

    private fun generateSecureToken(): String {
        val rng = SecureRandom()
        return (0 until 16)
            .map { rng.nextInt(10) }
            .chunked(4)
            .joinToString("-") { it.joinToString("") }
    }

    private fun generateReference(method: PaymentMethod): String {
        val prefix = when (method) {
            PaymentMethod.MPESA   -> "MPE"
            PaymentMethod.CARD    -> "CRD"
            PaymentMethod.VOUCHER -> "VCH"
        }
        return "$prefix${(100_000_000..999_999_999).random()}"
    }
}
