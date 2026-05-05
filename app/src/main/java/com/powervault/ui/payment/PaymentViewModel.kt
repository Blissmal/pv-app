package com.powervault.ui.payment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.powervault.data.PaymentRepository
import com.powervault.domain.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PaymentUiState(
    val selectedPlan: PowerPlan? = null,
    val selectedMethod: PaymentMethod = PaymentMethod.MPESA,
    val phoneOrCard: String = "",
    val paymentState: Result<Payment> = Result.Idle,
    val tokenState: Result<PowerToken> = Result.Idle,
    val tokens: List<PowerToken> = emptyList(),
    val payments: List<Payment> = emptyList()
)

@HiltViewModel
class PaymentViewModel @Inject constructor(
    private val repo: PaymentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PaymentUiState())
    val uiState: StateFlow<PaymentUiState> = _uiState.asStateFlow()

    // Track jobs so we don't launch duplicate collectors
    private var dataJob: Job? = null

    fun loadUserData(userId: String) {
        if (dataJob?.isActive == true) return   // already collecting
        dataJob = viewModelScope.launch {
            repo.getUserTokens(userId)
                .catch { _uiState.update { it.copy(tokens = emptyList()) } }
                .onEach { tokens ->
                    _uiState.update { it.copy(tokens = tokens) }
                }
                .launchIn(this)

            repo.getUserPayments(userId)
                .catch { _uiState.update { it.copy(payments = emptyList()) } }
                .onEach { payments ->
                    _uiState.update { it.copy(payments = payments) }
                }
                .launchIn(this)
        }
    }

    fun selectPlan(plan: PowerPlan)     = _uiState.update { it.copy(selectedPlan = plan) }
    fun selectMethod(method: PaymentMethod) = _uiState.update { it.copy(selectedMethod = method) }
    fun updatePhoneOrCard(v: String)    = _uiState.update { it.copy(phoneOrCard = v) }

    fun pay(userId: String) {
        val plan        = _uiState.value.selectedPlan ?: return
        val method      = _uiState.value.selectedMethod
        val phoneOrCard = _uiState.value.phoneOrCard

        viewModelScope.launch {
            _uiState.update { it.copy(paymentState = Result.Loading) }
            val payResult = repo.initiatePayment(userId, plan, method, phoneOrCard)
            _uiState.update { it.copy(paymentState = payResult) }

            if (payResult is Result.Success) {
                _uiState.update { it.copy(tokenState = Result.Loading) }
                val tokenResult = repo.generateToken(userId, payResult.data, plan)
                _uiState.update { it.copy(tokenState = tokenResult) }
            }
        }
    }

    fun revokeToken(tokenId: String) {
        viewModelScope.launch { repo.revokeToken(tokenId) }
    }

    fun resetPaymentFlow() {
        _uiState.update { it.copy(
            selectedPlan  = null,
            paymentState  = Result.Idle,
            tokenState    = Result.Idle,
            phoneOrCard   = ""
        )}
    }

    fun getDeviceId() = repo.getDeviceId()
}
