package com.marriott.mrt.v10.features.booking.sub_features.payment_info.scan

import android.text.TextUtils
import androidx.core.text.isDigitsOnly
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.v10.core.util.payments.CreditCard
import com.marriott.mrt.v10.core.util.payments.CreditCardType
import com.marriott.mrt.v10.core.util.payments.ScanPaymentCardProcessor
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.scan.view_model.ScanPaymentCardEvents
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.scan.view_model.ScanPaymentCardIntent
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.scan.view_model.ScanPaymentCardViewModel
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.verify
import io.mockk.verifyOrder
import kotlinx.coroutines.launch
import org.junit.Before
import org.junit.Test

class ScanPaymentCardViewModelTest : MarriottBaseTest() {

    private lateinit var viewModel: ScanPaymentCardViewModel
    private val eventObserver: (ScanPaymentCardEvents) -> Unit = mockk(relaxed = true)

    private fun setupViewModel() {
        viewModel = ScanPaymentCardViewModel()
        testScope.launch {
            viewModel.events.collect { eventObserver(it) }
        }
    }

    private fun verifyEvents(vararg events: ScanPaymentCardEvents) {
        verifyOrder {
            events.forEach { event ->
                eventObserver.invoke(event)
            }
        }
    }

    @Before
    override fun setup() {
        setupViewModel()
    }

    @Test
    fun `scan results are valid verify OnResultsAcquired event is invoked with correct data`() {
        val testCardNumberString = "4111111111111111"
        val testExpDateString = "01/25"
        val testScanResultString = "Foderal Credit Union\n" +
            "$testCardNumberString\n" +
            "DEBIT\n" +
            "$testExpDateString\n" +
            "Link\n" +
            "VISA"
        val creditCardProcessor: ScanPaymentCardProcessor = mockk(relaxed = true)
        mockkStatic(CharSequence::isDigitsOnly)
        mockkStatic(TextUtils::class)
        every { TextUtils.isDigitsOnly(any()) } returns true
        every { any<String>().isDigitsOnly() } returns true
        every { creditCardProcessor.isCreditCardNumber(testCardNumberString) } returns true
        every { creditCardProcessor.getCreditCardProvider(testCardNumberString) } returns CreditCardType.VISA
        every { creditCardProcessor.getCreditCardExpiryDate(testExpDateString) } returns testCardNumberString

        viewModel.result.value = testScanResultString

        verifyEvents(
            ScanPaymentCardEvents.OnResultsAcquired(
                CreditCard(
                    testCardNumberString,
                    testExpDateString,
                    CreditCardType.VISA.code,
                ),
            ),
        )
    }

    @Test
    fun `processIntent OnCancelClick sends NavigateBack event`() {
        viewModel.processIntent(ScanPaymentCardIntent.OnCancelClick)

        verify { eventObserver(ScanPaymentCardEvents.NavigateBack) }
    }
}
