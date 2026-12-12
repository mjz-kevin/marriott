package com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.view

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearSmoothScroller
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.LoyaltyFragmentEarnRedeemPage10Binding
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewDataBindingFragment
import com.marriott.mrt.v10.core.persistence.models.wishlist.WishListMode
import com.marriott.mrt.v10.core.util.DeviceUtils.dp
import com.marriott.mrt.v10.core.util.HapticType
import com.marriott.mrt.v10.features.booking.common.MGPSearchUtils
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view.HotelDetailsFragment
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.model.EarnRedeemPartnerTypes
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.view_model.EarnRedeemEvents
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.view_model.EarnRedeemViewModel
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.features.wishlist.create_wishlist.view.CreateWishListFragmentArgs
import com.marriott.mrt.v10.ui.common.navigation.MRTNavigationBuilder
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@Deprecated(
        "As Earn and Redeem points are Global app feature, not applicable for China APP, " +
                "so all earn/redeem points relevant mbox are removed in CN adobe workspace. " +
                "seems all classes under earn_redeem_pages could be deleted , mark as Deprecated firstly"
)
@AndroidEntryPoint
class EarnRedeemFragment :
    MarriottBaseViewDataBindingFragment<LoyaltyFragmentEarnRedeemPage10Binding, EarnRedeemViewModel>() {

    companion object {
        val TAG: String = EarnRedeemFragment::class.java.simpleName

        //This offset is used to move RV little more up when scrolled to avoid showing the divider of the previous item
        private const val VERTICAL_SCROLL_OFFSET = 25
    }

    @Inject
    lateinit var webController: WebController

    override fun bindingInflater(): Inflater<LoyaltyFragmentEarnRedeemPage10Binding> =
            LoyaltyFragmentEarnRedeemPage10Binding::inflate

    override val viewModel: EarnRedeemViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let { args ->
            EarnRedeemFragmentArgs.fromBundle(args).let { navArgs ->
                viewModel.updateEarnRedeemState(navArgs.pageType)
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.loadEarnRedeem()
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                is EarnRedeemEvents.UpdateHeader -> {
                    setHeaderTabs()
                }

                is EarnRedeemEvents.NavigateToWeb -> {
                    navigateToWeb(it.url)
                }

                is EarnRedeemEvents.NavigateToBookTab -> {
                    navigateToBookAStay(it.isSearchRedesignEnabled)
                }

                is EarnRedeemEvents.NavigateToBuyStarbucksDialog -> {
                    findNavController().navigateSafe(
                            EarnRedeemFragmentDirections.actionEarnRedeemFragmentToEarnRedeemPartnerDialogFragment(
                                    partnerType = EarnRedeemPartnerTypes.STARBUCKS,
                                    pageType = it.pageType
                            )
                    )
                }

                is EarnRedeemEvents.NavigateToUberEatsDialog -> {
                    findNavController().navigateSafe(
                            EarnRedeemFragmentDirections.actionEarnRedeemFragmentToEarnRedeemPartnerDialogFragment(
                                    partnerType = EarnRedeemPartnerTypes.UBER,
                                    pageType = it.pageType
                            )
                    )
                }

                is EarnRedeemEvents.OnBackClicked -> {
                    findNavController().navigateUp()
                }

                is EarnRedeemEvents.NavigateToEarnRedeemInfoBottomSheetFragment -> {
                    navigateToEarnRedeemInfoBottomSheetFragment(it.offerTag)
                }

                is EarnRedeemEvents.NavigateToCreateWishList -> navigateToCreateWishList(
                        it.propertyId,
                        it.wishlistMode,
                        it.isCreateNewWishlist
                )

                is EarnRedeemEvents.DisplayConfirmationMessage -> displaySaveConfirmationSnackBar(
                        it.defaultWishList,
                        it.propertyId
                )

                is EarnRedeemEvents.NavigateToHotelDetails -> navigateToHotelDetail(it.propertyCode)
            }
        }
        handleEarnRedeemHeaderScrollHelper()
    }

    override fun getSignInDestinationId(): Int = R.id.myAccountSignedOutFragment

    private fun navigateToWeb(url: String) {
        webController.openWeb(url, activity) { destinationUrl ->
            findNavController().navigateSafe(
                    EarnRedeemFragmentDirections.actionEarnRedeemFragmentToWebViewFragment(
                            destinationUrl
                    )
            )
        }
    }

    private fun navigateToBookAStay(searchRedesign: Boolean) {
        MGPSearchUtils.getFragmentNavigationToSearchLocationId(
                origin = TAG,
                isRedesignEnabled = searchRedesign
        ) {
            startActivity(
                    MRTNavigationBuilder(
                            deepLinkGraphId = R.navigation.home_10,
                            deepLinkDestinationId = it
                    ).buildIntent(context)
            )
        }
    }

    private fun navigateToEarnRedeemInfoBottomSheetFragment(offerTag: String) {
        findNavController().navigateSafe(
                EarnRedeemFragmentDirections.actionEarnRedeemFragmentToEarnRedeemInfoBottomSheetFragment(
                        offerTag
                )
        )
    }

    private fun onTabClicked(isSelected: Boolean, button: MaterialButton) {
        if (isSelected) {
            button.setTextAppearance(R.style.Text_Button_Small_Reverse)
            button.background.setTint(resources.getColor(R.color.action_background, null))
            button.setPadding(
                    resources.getDimension(R.dimen.space_large).toInt(),
                    resources.getDimension(R.dimen.space_medium).toInt(),
                    resources.getDimension(R.dimen.space_large).toInt(),
                    resources.getDimension(R.dimen.space_medium).toInt()
            )
        } else {
            button.setTextAppearance(R.style.Text_Button_Small)
            button.background.setTint(resources.getColor(R.color.content_background, null))
            button.setPadding(
                    0,
                    resources.getDimension(R.dimen.space_medium).toInt(),
                    0,
                    resources.getDimension(R.dimen.space_medium).toInt()
            )
        }
    }

    private fun setHeaderTabs() {
        val titleItems = viewModel.viewState.value?.earnRedeemButtons.orEmpty()
        val tabLayout = binding.includedHeaderLayout.earnRedeemButtonsTabLayout
        tabLayout.removeAllTabs()
        for (item in titleItems) {
            val view: View = LayoutInflater.from(context).inflate(
                    R.layout.loyalty_list_item_earn_redeem_button_scroll_tile_10,
                    view as ViewGroup,
                    false
            )
            view.findViewById<MaterialButton>(R.id.earn_redeem_header_button).text = item.title
            tabLayout.addTab(tabLayout.newTab().setCustomView(view))
        }
    }

    private fun handleEarnRedeemHeaderScrollHelper() {
        EarnRedeemHeaderScrollHelper(
                recyclerView = binding.earnRedeemRecyclerView,
                tabLayout = binding.includedHeaderLayout.earnRedeemButtonsTabLayout,
                onScrollChanged = { firstVisibleItemPosition, lastVisibleItemPosition ->
                    val titleTabIndex = viewModel.getTitleTabPosition(
                            firstVisibleItemPosition,
                            lastVisibleItemPosition
                    )
                    binding.includedHeaderLayout.earnRedeemButtonsTabLayout.getTabAt(titleTabIndex)
                            ?.select()
                },
                onTabClicked = { isSelected, position, tabButton, isRvScrolled ->
                    // isRVScrolled check if added to avoid SNAP_TO_START when user is scrolling the RV.
                    // SNAP_TO_START must happen only when user clicks on the tabs in the header to scroll to particular section.
                    if (isSelected && !isRvScrolled) {
                        val scrollPosition = viewModel.getScrollPosition(position)
                        binding.earnRedeemRecyclerView.apply {
                            val smoothScroller: RecyclerView.SmoothScroller =
                                    object : LinearSmoothScroller(context) {
                                        override fun getVerticalSnapPreference(): Int {
                                            return SNAP_TO_START
                                        }

                                        override fun calculateTimeForScrolling(dx: Int): Int {
                                            val duration = super.calculateTimeForScrolling(dx)
                                            // Reducing the Scroll duration
                                            return duration / 2
                                        }

                                        override fun calculateDyToMakeVisible(
                                                view: View?,
                                                snapPreference: Int
                                        ): Int {
                                            var dy = super.calculateDyToMakeVisible(
                                                    view,
                                                    snapPreference
                                            )
                                            //(APP-47636) Scrolling the item little more upwards to avoid showing the previous item divider when RV is scrolled
                                            if (scrollPosition != 0) {
                                                dy -= VERTICAL_SCROLL_OFFSET.dp()
                                            }
                                            return dy
                                        }
                                    }

                            smoothScroller.targetPosition = scrollPosition
                            layoutManager?.startSmoothScroll(smoothScroller)
                        }
                    }
                    onTabClicked(isSelected, tabButton as MaterialButton)
                }
        )
    }

    private fun displaySaveConfirmationSnackBar(
            wishlistName: String,
            propertyId: String
    ) {
        MRTSnackbar.makeMessageWithUserDismiss(
                binding.root,
                getString(R.string.SAVED_TO_WISHLIST_CONFIRMATION, wishlistName),
        ).setIcon(R.drawable.ic_heart_filled_10)
                .addAction(R.string.WISHLIST_CHANGE, HapticType.HAPTIC_TYPE_ACTION) {
                    navigateToCreateWishList(
                            propertyId = propertyId,
                            mode = WishListMode.VIEW,
                            isCreateNewWishlist = false
                    )
                }.showHaptic()
    }

    private fun navigateToCreateWishList(propertyId: String, mode: WishListMode, isCreateNewWishlist: Boolean) {
        findNavController().navigateSafeNestedGraph(
                nestedGraphId = R.id.shared_wishlist_10,
                resId = R.id.createNewWishListFragment,
                args = CreateWishListFragmentArgs(
                        propertyId = propertyId,
                        wishlistMode = mode,
                        isCreateNewWishList = isCreateNewWishlist
                ).toBundle()
        )
    }

    private fun navigateToHotelDetail(propertyCode: String) {
        val bundle = bundleOf(
                HotelDetailsFragment.HOTEL_DETAILS_PROPERTY_CODE to propertyCode,
                HotelDetailsFragment.HOTEL_DETAILS_ORIGIN_NAME to TAG
        )
        startActivity(
                MRTNavigationBuilder(
                        R.navigation.home_10,
                        R.id.hotelDetailsFragment
                ).addExtras(bundle).buildIntent(context)
        )
    }
}
