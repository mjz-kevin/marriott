package com.marriott.mrt.v10.features.booking.sub_features.payment_info.scan.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.bonvoy_components.core.MarriottBaseComposeViewModel
import com.marriott.mrt.core.extensions.removeWhitespace
import com.marriott.mrt.v10.core.util.payments.CreditCard
import com.marriott.mrt.v10.core.util.payments.ScanPaymentCardProcessor
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ScanPaymentCardViewModel @Inject constructor() :
    MarriottBaseComposeViewModel<ScanPaymentCardState, ScanPaymentCardEvents, ScanPaymentCardIntent>() {

    private val scanResultFlow = MutableStateFlow("")

    override fun buildInitialState(): ScanPaymentCardState = ScanPaymentCardState(
        resultFlow = scanResultFlow,
    )

    /**
     * Used to observe the scan results string coming back from the TextAnalyzer which is then
     * consumed by [analyzeResults].
     */
    val result: MutableStateFlow<String>
        get() = scanResultFlow

    init {
        viewModelScope.launch {
            scanResultFlow.collect { results ->
                analyzeResults(results.lines())
            }
        }
    }

    override fun processIntent(intent: ScanPaymentCardIntent) {
        when (intent) {
            ScanPaymentCardIntent.OnCancelClick -> sendEvent(ScanPaymentCardEvents.NavigateBack)
        }
    }

    private var isCardNumberDetected = false
    private var isExpiryDetected = false
    private val card = CreditCard()

    /**
     * Analyzes the line by line of text scanned [results] that come back from the scan to determine if the data has
     * a valid credit card and expiration date.
     *
     * @param results - list of strings read by ML
     */
    private fun analyzeResults(results: List<String>) {
        results.forEach { line ->
            val lineText = line.cleanCardText()
            if (lineText.length >= 15 && !isCardNumberDetected && ScanPaymentCardProcessor.isCreditCardNumber(lineText)) {
                val creditCardProvider = ScanPaymentCardProcessor.getCreditCardProvider(lineText)
                card.cardNumber = lineText
                card.type = creditCardProvider.code
                isCardNumberDetected = true
            } else if (!isExpiryDetected && lineText.length == 5) {
                val creditCardExpiryDate = ScanPaymentCardProcessor.getCreditCardExpiryDate(lineText)
                if (creditCardExpiryDate != null) {
                    card.expirationDate = creditCardExpiryDate
                    isExpiryDetected = true
                }
            }
        }

        if (isCardNumberDetected) {
            sendEvent(ScanPaymentCardEvents.OnResultsAcquired(card))
        }
    }

    /**
     * Utility to replace commonly mistaken alpha values with their numeric counterpart.
     */
    private fun String.cleanCardText() =
        removeWhitespace()
            .replace("b", "6")
            .replace("G", "6")
            .replace("B", "8")
            .replace("s", "5")
            .replace("S", "5")
            .replace("o", "0")
            .replace("O", "0")
            .replace("I", "1")
            .replace("L", "1")
            .replace("l", "1")
}
