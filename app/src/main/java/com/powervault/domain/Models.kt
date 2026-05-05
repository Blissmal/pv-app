package com.powervault.domain

import com.google.firebase.Timestamp

// ─── User ───────────────────────────────────────────────────────────────────

data class PVUser(
    val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val accountNumber: String = "",
    val phone: String = "",
    val createdAt: Timestamp = Timestamp(0, 0)
)

// ─── Payment Plans ──────────────────────────────────────────────────────────

enum class PowerPlan(
    val planId: String,
    val label: String,
    val units: Int,
    val price: Double,
    val validityDays: Int,
    val description: String
) {
    STARTER("starter", "Starter", 50, 500.0, 7, "Light usage — ideal for single rooms"),
    HOME("home", "Home", 200, 1800.0, 30, "Standard household — up to 3 rooms"),
    PREMIUM("premium", "Premium", 500, 4000.0, 30, "High usage — ideal for large homes"),
    BUSINESS("business", "Business", 1500, 10000.0, 30, "Commercial — small to mid businesses")
}

// ─── Payment ─────────────────────────────────────────────────────────────────

enum class PaymentMethod { MPESA, CARD, VOUCHER }
enum class PaymentStatus { PENDING, SUCCESS, FAILED }

// NOTE: Firestore stores enum fields as their .name string. Deserialization works
// because Firestore's toObject() uses reflection and matches string → enum name.
data class Payment(
    val paymentId: String = "",
    val userId: String = "",
    val planId: String = "",
    val amount: Double = 0.0,
    val method: String = PaymentMethod.MPESA.name,   // stored as String for Firestore compat
    val status: String = PaymentStatus.PENDING.name,
    val reference: String = "",
    val createdAt: Timestamp = Timestamp(0, 0)
) {
    fun paymentMethod() = PaymentMethod.valueOf(method)
    fun paymentStatus() = PaymentStatus.valueOf(status)
}

// ─── Power Token ─────────────────────────────────────────────────────────────

enum class TokenStatus { ACTIVE, USED, EXPIRED, REVOKED }

data class PowerToken(
    val tokenId: String = "",
    val userId: String = "",
    val paymentId: String = "",
    val token: String = "",
    val units: Int = 0,
    val planId: String = "",
    val status: String = TokenStatus.ACTIVE.name,    // stored as String for Firestore compat
    val deviceId: String = "",
    val activatedAt: Timestamp? = null,
    val expiresAt: Timestamp = Timestamp(0, 0),
    val usedAt: Timestamp? = null,
    val createdAt: Timestamp = Timestamp(0, 0)
) {
    fun tokenStatus() = TokenStatus.valueOf(status)
}

// ─── UI State wrappers ───────────────────────────────────────────────────────

sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val message: String, val cause: Throwable? = null) : Result<Nothing>()
    object Loading : Result<Nothing>()
    object Idle : Result<Nothing>()
}
