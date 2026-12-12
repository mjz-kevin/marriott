package com.marriott.mrt.v10.features.web.cobrand.view_model

import android.net.Uri
import android.webkit.CookieManager
import android.webkit.HttpAuthHandler
import androidx.lifecycle.LifecycleCoroutineScope
import androidx.lifecycle.viewModelScope
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.AMEX_ERROR_LOG_MESSAGE
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.AMEX_FETCH_LOG_MESSAGE
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.CHASE_ERROR_LOG_MESSAGE
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.CHASE_FETCH_LOG_MESSAGE
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.MISSING_SPID_LOG_MESSAGE
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.MISSING_SPID_LOG_TITLE
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.SPID
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.carts.CartsRepository
import com.marriott.mrt.v10.core.repositories.cobrand.CoBrandRepository
import com.marriott.mrt.v10.features.web.base.view_model.BaseWebViewEvents
import com.marriott.mrt.v10.features.web.base.view_model.BaseWebViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CoBrandWebViewModel @Inject constructor(
        private val cartsRepository: CartsRepository,
        private val bookingRepository: BookingRepository,
        private val cobrandRepository: CoBrandRepository
) : BaseWebViewModel() {

    private val tag: String? by lazy { CoBrandWebViewModel::class.simpleName }

    companion object {
        private const val WEB_VIEW_CO_BRAND_EXIT_URL = "http://marriott//mobile"
        private const val WEB_VIEW_CO_BRAND_DAO_EXIT_URL = "marriott://mobile"

        // Auth Overriding Values
        private const val MARRIOTT_OVERRIDE_HOST = "marriott"
        private val MARRIOTT_KEYS by lazy { Pair("marriott", "!\$kD2bF7(f57#Y") }
        private const val DEV_OVERRIDE_HOST = "stage"
        private val DEV_KEYS by lazy { Pair("cccstage3", "Creditcards1") }
        private val CART_DURATION = 10 * 60 * 1000 //10 minutes
    }

    private var launchURL: String? = null
    private var cartJob: Job? = null

    private var chasePhoenixRequestComplete: Boolean = false

    init {
        //Clear the cookies before entering Chase website
        CookieManager.getInstance().removeAllCookies(null)
    }

    /**
     * Set the data coming from navArgs
     */
    fun init(url: String, cartId: String?) {
        launchURL = url
        setData(url = "", title = launchURL!!)
        cartId?.let {
            extendCart(cartId)
        }

        viewModelScope.launch {
            /*
              Here, we decide if we need to make the prefill API call via UXL by checking the
              destinationUrl for acquisition rpc/offerCodes. Prefill feature is specific to
              the credit card application and only acquisition offers will open a credit card
              application page.
             */

            if (amexRequest(url)) {
                getAmexPrefillUrl(url)
            } else if (url.contains(CoBrandRepository.CHASE_COMBO_APP, true)) {
                //Chase Combo app offers take the user directly to the credit card
                //application, so we make the prefill call right away
                url.extractChaseCode("SPID=\\.?(\\S{4})".toRegex()).apply {
                    getChasePrefillUrl(url, this)
                }
            } else {
                var formattedUrl = url
                if (isChaseAcquisitionOffer(url)) {
                    //For Chase acquisition offers that are not Combo app, an initial
                    //landing page with credit card offers will load. When an offer is
                    //selected, it redirects to a known error page and we have to call
                    //chasePrefill API instead of loading the error page.
                    if (!url.contains(CoBrandRepository.CHASE_PHOENIX_IDENTIFIER)) {
                        //This formatting is necessary so Chase/Capgemini backend
                        //will redirect to error.mi page
                        formattedUrl = StringBuilder(url).append(CoBrandRepository.CHASE_PHOENIX_IDENTIFIER).toString()
                    }
                }
                updateState { copy(url = formattedUrl) }
            }
        }
    }

    private val coBrandEventsChannel = Channel<CoBrandWebViewEvent>(Channel.UNLIMITED)

    private val coBrandEvents: Flow<CoBrandWebViewEvent>
        get() = coBrandEventsChannel.receiveAsFlow()

    private fun sendCoBrandEvent(event: CoBrandWebViewEvent) {
        coBrandEventsChannel.trySend(event)
    }

    fun observeCoBrandEvents(
            scope: LifecycleCoroutineScope,
            eventFunction: (CoBrandWebViewEvent) -> Unit
    ) {
        scope.launchWhenResumed {
            coBrandEvents.collect {
                eventFunction(it)
            }
        }
    }

    override fun shouldOverrideUrlLoading(url: Uri): Boolean {
        if (chasePhoenixRedirect(url.toString()) && !chasePhoenixRequestComplete) {
            val spid = url.toString().extractChaseCode("SPID=\\.?(\\S{4})".toRegex())
            getChasePrefillUrl(url.toString(), spid)
            return true
        } else if (url.toString().contains(WEB_VIEW_CO_BRAND_EXIT_URL, true) ||
            url.toString().contains(WEB_VIEW_CO_BRAND_DAO_EXIT_URL, true)
        ) {
            sendEvent(BaseWebViewEvents.Close)
            return true // consume event.
        }
        return super.shouldOverrideUrlLoading(url)
    }

    override fun onWebViewFinishLoading(url: String) {
        super.onWebViewFinishLoading(url)
        sendCoBrandEvent(CoBrandWebViewEvent.LoadJavaScript)
    }

    override fun onReceivedHttpAuthRequest(handler: HttpAuthHandler, host: String, realm: String) {
        if (host.contains(MARRIOTT_OVERRIDE_HOST, ignoreCase = true)) {
            handler.proceed(MARRIOTT_KEYS.first, MARRIOTT_KEYS.second)
        } else if (host.contains(DEV_OVERRIDE_HOST, ignoreCase = true)) {
            handler.proceed(DEV_KEYS.first, DEV_KEYS.second)
        } else {
            super.onReceivedHttpAuthRequest(handler, host, realm)
        }
    }

    /**
     * When we have a base and a destination url we want to the user to be able to backward nav
     * out without having to view the root page first.
     */
    fun isAtDestinationRoot(pageIndex: Int, currentUrl: String): Boolean {
        val urlSize = launchURL?.split("destinationURL=", ignoreCase = true)?.size.getOrDefault(1)

        return pageIndex <= urlSize - 1 || currentUrl.equals(launchURL, true)
    }

    private fun extendCart(cartId: String) {
        if (cartJob?.isActive == true) {
            return // already running, don't kick off again
        }

        cartJob = viewModelScope.launch {
            while (this.isActive) {
                val booking = bookingRepository.booking().first()
                val timeSinceLastUpdate = System.currentTimeMillis() - booking.reservation.cartLastExtendedTimeStamp
                delay(CART_DURATION - timeSinceLastUpdate)
                //extend cart
                cartsRepository.extendCartSession(cartId, booking)
                //save updated time
                bookingRepository.updateReservation {
                    copy(
                            cartLastExtendedTimeStamp = System.currentTimeMillis()
                    )
                }
            }
        }
    }

    private suspend fun getAmexPrefillUrl(url: String) {
        startGetUxlPrefillEmbraceMoment(AMEX_FETCH_LOG_MESSAGE)
        return when (val loadingState = cobrandRepository.fetchAmexPrefillUrl(url)) {
            is LoadingState.Success -> {
                updateState { copy(url = loadingState.value) }
                endGetUxlPrefillEmbraceMoment(AMEX_FETCH_LOG_MESSAGE)
            }

            is LoadingState.Error -> {
                TLogger.d(
                        tag,
                        "$AMEX_ERROR_LOG_MESSAGE : ${loadingState.error?.message}"
                )
                endGetUxlPrefillEmbraceMoment(
                        tag = AMEX_FETCH_LOG_MESSAGE,
                        error = loadingState.error?.message.toString()
                )
                sendErrorEvent()
            }

            else -> {}
        }
    }

    private fun amexRequest(url: String): Boolean =
            (
                    url.contains(CoBrandRepository.AMEX_STRING_MATCH_1, true) ||
                            url.contains(CoBrandRepository.AMEX_STRING_MATCH_2, true)
                    ) &&
                    isAmexAcquisitionOffer(url)

    /**
     * Only acquisition offers will take the user to an Amex credit card application
     */
    private fun isAmexAcquisitionOffer(url: String): Boolean =
            url.contains(CoBrandRepository.AMEX_ACQUISITION_IDENTIFIER_1, true) ||
                    url.contains(CoBrandRepository.AMEX_ACQUISITION_IDENTIFIER_2, true) ||
                    url.contains(CoBrandRepository.AMEX_ACQUISITION_IDENTIFIER_3, true)

    private fun getChasePrefillUrl(url: String, spid: String? = null) = viewModelScope.launch {
        spid?.let {
            val mcd = Uri.parse(launchURL)?.getQueryParameter("mcd") ?: ""
            val cookieId = Uri.parse(launchURL)?.getQueryParameter("cookie_id") ?: ""
            val cellCode = url.extractChaseCode("CELL=\\.?(\\S{4})".toRegex()) ?: " "
            val spidWithCell = "$spid,${CoBrandRepository.CHASE_CELL_IDENTIFIER}=$cellCode"
            startGetUxlPrefillEmbraceMoment(CHASE_FETCH_LOG_MESSAGE)
            when (val loadingState = cobrandRepository.fetchChasePrefillUrl(url, spidWithCell, cookieId, mcd)) {
                is LoadingState.Success -> {
                    updateState { copy(url = loadingState.value) }
                    endGetUxlPrefillEmbraceMoment(CHASE_FETCH_LOG_MESSAGE)
                }

                is LoadingState.Error -> {
                    TLogger.d(
                            tag,
                            "$CHASE_ERROR_LOG_MESSAGE : ${loadingState.error?.message}"
                    )
                    endGetUxlPrefillEmbraceMoment(
                            tag = CHASE_FETCH_LOG_MESSAGE,
                            error = loadingState.error?.message.toString(),
                            spid = it
                    )
                    sendErrorEvent()
                }

                else -> {}
            }
        } ?: run {
            CrashReporter.logWarning(
                    title = MISSING_SPID_LOG_TITLE,
                    message = "getChasePhoenixUrl: $MISSING_SPID_LOG_MESSAGE"
            )
            TLogger.d(
                    tag,
                    MISSING_SPID_LOG_TITLE
            )
            sendErrorEvent()
        }
        chasePhoenixRequestComplete = true
    }

    /**
     * For regular Chase Instant Credit, only acquisition offers
     * will take the user to a credit card application
     */
    private fun isChaseAcquisitionOffer(url: String): Boolean =
            url.contains(CoBrandRepository.CHASE_ACQUISITION_IDENTIFIER_1, true) ||
                    url.contains(CoBrandRepository.CHASE_ACQUISITION_IDENTIFIER_2, true)

    /**
     * The redirect from Chase landing page will be an error.mi page
     * example: marriott.com/error.mi?SPID=ABCD&CELL=123V
     *
     * This is a fallback in case the logic to block loading of the redirected URL fails
     */
    private fun chasePhoenixRedirect(url: String): Boolean =
            url.contains(CoBrandRepository.CHASE_ERROR_PAGE, true)

    private fun startGetUxlPrefillEmbraceMoment(tag: String) {
        CrashReporter.startTransaction(tag = tag)
        CrashReporter.startTransactionTimerProperty(
                tag,
                CrashReporter.CrashReporterConstants.TIMER_SCREEN_LOAD
        )
    }

    private fun endGetUxlPrefillEmbraceMoment(
            tag: String,
        error: String? = null,
        spid: String? = null
    ) {
        CrashReporter.endTransactionTimerProperty(
                tag,
                CrashReporter.CrashReporterConstants.TIMER_SCREEN_LOAD
        )

        val properties = spid?.let {
            hashMapOf<String, Any>().apply {
                this[SPID] = spid
            }
        }

        when (error) {
            null -> CrashReporter.endTransaction(tag, properties = properties)

            else -> CrashReporter.failTransaction(
                    tag = tag,
                reason = error,
                properties = properties
            )
        }
    }

    private fun sendErrorEvent() {
        sendCoBrandEvent(CoBrandWebViewEvent.CloseWithError)
    }
}

/**
 * Extract value for Chase SPID or Chase CELL, which are
 * required for chasePrefill API call
 */
fun String.extractChaseCode(regex: Regex): String? {
    return regex.find(this)?.let { matchResult ->
        matchResult.groupValues[1]
    }
}
