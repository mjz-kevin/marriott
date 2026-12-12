package com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.hotel_bill.view

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.core.content.FileProvider
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.BuildConfig
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.PhoneUtils.safeNavigateToDialer
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.hotel_bill.view_model.AccountActivityHotelBillEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.hotel_bill.view_model.AccountActivityHotelBillViewModel
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint
import java.io.File
import javax.inject.Inject

@AndroidEntryPoint
class AccountActivityHotelBillFragment :
        MarriottBaseComposeFragment<AccountActivityHotelBillViewModel>() {

    override val viewModel: AccountActivityHotelBillViewModel by viewModels()

    @Inject
    lateinit var webController: WebController

    companion object {
        private const val FILE_PROVIDER_AUTHORITY: String = BuildConfig.APPLICATION_ID + ".provider"
        private const val APPLICATION_PDF_INTENT_TYPE = "application/pdf"
    }

    val args: AccountActivityHotelBillFragmentArgs by navArgs()

    @Composable
    override fun Content() {
        AccountActivityHotelBillView(viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                is AccountActivityHotelBillEvents.OnLocationClicked -> navigateToLocation(
                        it.latitude,
                        it.longitude,
                        it.name,
                        it.address,
                        it.countryCode
                )

                is AccountActivityHotelBillEvents.OnPhoneNumberClicked -> navigateToPhoneDialer(it.phoneNumber)
                is AccountActivityHotelBillEvents.NavigateToWebView -> startWebView(it.url)
                is AccountActivityHotelBillEvents.OnShareClicked -> startShareIntent(it.path)
                AccountActivityHotelBillEvents.NavigateBack -> navigateBack()
            }
        }

        viewModel.setAccountActivityHotelBillDetails(
                startDate = args.startDate,
                endDate = args.endDate,
                folioId = args.folioId,
                propertyId = args.propertyId
        )
    }

    override fun getSignInDestinationId(): Int = R.id.myAccountSignedOutFragment

    private fun navigateToLocation(latitude: Double, longitude: Double, name: String, address: String, countryCode: String) {
        DeviceUtils.Intents.openMaps(latitude, longitude, name, address, countryCode)?.let {
            startActivity(it)
        }
    }

    private fun navigateToPhoneDialer(phoneNumber: String) = safeNavigateToDialer(phoneNumber)

    private fun startWebView(url: String) {
        webController.openWeb(url, activity) {
            val action = AccountActivityHotelBillFragmentDirections.actionAccountActivityHotelBillFragmentToWebFragment(
                    it
            )
            findNavController().navigateSafe(directions = action)
        }
    }

    private fun startShareIntent(path: String) {
        val file = File(path)
        if (file.exists()) {
            val viewFileUri: Uri? = context?.let { FileProvider.getUriForFile(it, FILE_PROVIDER_AUTHORITY, file) }
            val intent = Intent().apply {
                action = Intent.ACTION_SEND
                type = APPLICATION_PDF_INTENT_TYPE
                putExtra(Intent.EXTRA_STREAM, viewFileUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(intent, getString(R.string.SHARE_SHEET_SHARE)))
        }
    }

}
