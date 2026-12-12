package com.marriott.mrt.v10.ui.demo.kotlin

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.DialogSelection
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.simpleDialog
import com.marriott.mrt.core.extensions.singleChoiceDialog
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.databinding.PlatformActivityThemeDemoBinding
import com.marriott.mrt.v10.features.trips.common.adapter_model.RoomNumberToggleItem
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.ui.common.brands.BrandInfo
import com.marriott.mrt.v10.ui.common.coach.coachMark
import com.marriott.mrt.v10.ui.common.coach.coachMarkChain
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.MListCheckBoxLargeItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.MListCheckBoxMediumItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.MListCheckBoxSmallItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.SquareQuickActionCard
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.SquareQuickActionCardActions
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import com.marriott.mrt.v10.ui.common.views.ImageListLinkClickListener
import com.marriott.mrt.v10.ui.common.views.ImageTextStackCardType
import com.marriott.mrt.v10.ui.common.views.MHeroPropertyActions
import com.marriott.mrt.v10.ui.common.views.MHeroPropertyItem
import com.marriott.mrt.v10.ui.common.views.MImageTextStackCard
import com.marriott.mrt.v10.ui.common.views.MImageTextStackCardActions
import com.marriott.mrt.v10.ui.common.views.MListExpandableView
import com.marriott.mrt.v10.ui.common.views.ProgressDialogFragment
import com.marriott.mrt.v10.ui.common.views.QuickActionCardClickListener
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.apache.commons.lang3.StringUtils
import javax.inject.Inject

@AndroidEntryPoint
class ThemeDemoActivity :
        AppCompatActivity(),
        QuickActionCardClickListener,
        MHeroPropertyActions,
        ImageListLinkClickListener,
        MImageTextStackCardActions,
        SquareQuickActionCardActions {

    private val delayDuration = 3000L
    val brandCode = MutableLiveData<String>()
    val isProgressButtonLoading = MutableLiveData(false)
    val brandCodes = MainApplication.instance.brandInfo.getBrandCodeList()
    val rewardLevel = MutableLiveData("Basic")
    val rewardLevels = listOf(
            "Basic",
            "Silver",
            "Gold",
            "Platinum",
            "Titanium",
            "Ambassador",
    )
    val showMore = MutableLiveData(false)
    val latitude = 39.0247621
    val longitude = -77.1402267
    val controlToggleSwitchState = MutableLiveData(false)

    // Todo FSD-73485 use src in layout
    val sampleImage = R.drawable.mbop_default_01
    val filterCount = MutableLiveData<Int?>()
    val sampleQACState = SampleQuickActionCardState()

    private val samplePropertyImageUrl =
            "https://cache.marriott.com/marriottassets/marriott/LONEB/loneb-exterior-0022-hor-clsc.jpg"
    private val samplePropertyInfoModelLongLogo = PropertyInfoModel(
            propertyCode = "",
            brandCode = "EB",
            propertyName = "Hotel Name",
            propertyHeroImageUrl = samplePropertyImageUrl,
            bookable = false,
            isResort = false,
            hasGolf = false,
            hasSpa = false,
            hasFitness = false,
            description = "",
            descriptionHeaderMessage = "",
            gmtOffset = "",
            longDescription = "",
            participatesInRewardsProgram = false,
            shortDescription = ""
    )
    private val samplePropertyInfoModelTallLogo = PropertyInfoModel(
            propertyCode = "",
            brandCode = "XR",
            propertyName = "Hotel Name",
            propertyHeroImageUrl = samplePropertyImageUrl,
            bookable = false,
            isResort = false,
            hasGolf = false,
            hasSpa = false,
            hasFitness = false,
            description = "",
            descriptionHeaderMessage = "",
            gmtOffset = "",
            longDescription = "",
            participatesInRewardsProgram = false,
            shortDescription = ""
    )
    private val samplePropertyInfoModelLongName = PropertyInfoModel(
            propertyCode = "",
            brandCode = "EB",
            propertyName = "Example of a Long Hotel Name That Goes Multiple Lines",
            propertyHeroImageUrl = samplePropertyImageUrl,
            bookable = false,
            isResort = false,
            hasGolf = false,
            hasSpa = false,
            hasFitness = false,
            description = "",
            descriptionHeaderMessage = "",
            gmtOffset = "",
            longDescription = "",
            participatesInRewardsProgram = false,
            shortDescription = ""
    )
    val heroItemLoading = MHeroPropertyItem(
            propertyInfoModel = null,
            buttonRes = null,
            actionCallback = null
    )
    val heroItemLongLogo = MHeroPropertyItem(
            propertyInfoModel = samplePropertyInfoModelLongLogo,
            buttonRes = R.string.MOBILE_KEY_SHARED_KEY_HOTEL_DETAILS_LINK,
            actionCallback = this
    )
    val heroItemTallLogo = MHeroPropertyItem(
            propertyInfoModel = samplePropertyInfoModelTallLogo,
            buttonRes = R.string.MOBILE_KEY_SHARED_KEY_HOTEL_DETAILS_LINK,
            actionCallback = this
    )
    val heroItemLongName = MHeroPropertyItem(
            propertyInfoModel = samplePropertyInfoModelLongName,
            buttonRes = R.string.MOBILE_KEY_SHARED_KEY_HOTEL_DETAILS_LINK,
            actionCallback = this
    )
    val heroItemLongLogoNoButton = MHeroPropertyItem(
            propertyInfoModel = samplePropertyInfoModelLongLogo,
            buttonRes = null,
            actionCallback = this
    )
    val heroItemTallLogoNoButton = MHeroPropertyItem(
            propertyInfoModel = samplePropertyInfoModelTallLogo,
            buttonRes = null,
            actionCallback = this
    )
    val heroItemLongNameNoButton = MHeroPropertyItem(
            propertyInfoModel = samplePropertyInfoModelLongName,
            buttonRes = null,
            actionCallback = this
    )
    val heroItemLongNameLargeScreen = MHeroPropertyItem(
            propertyInfoModel = samplePropertyInfoModelLongName,
            buttonRes = R.string.MOBILE_KEY_SHARED_KEY_HOTEL_DETAILS_LINK,
            actionCallback = this
    )

    //List Toggle Items
    val listToggleItem = RoomNumberToggleItem(
            header = "Room",
            roomNumber = "1048",
            isCellVisible = true,
            textStyle = R.style.Text_SubTitle_Large
    )

    val listToggleWithoutCellItem = RoomNumberToggleItem(
            header = "Room",
            roomNumber = "1048",
            isCellVisible = false,
            textStyle = R.style.Text_SubTitle_Medium
    )

    val listToggleWithoutCellMultiLineItem = RoomNumberToggleItem(
            header = "Room",
            roomNumber = "Long Room Name Example That Wraps onto Multiple Lines Long Long Long Long Long Long Long",
            isCellVisible = false,
            textStyle = R.style.Text_SubTitle_Medium
    )

    val listToggleWithDividerItem = RoomNumberToggleItem(
            header = "Room",
            roomNumber = "1048",
            isCellVisible = false,
            textStyle = R.style.Text_Body_Small,
            isDividerVisible = true
    )

    val squareQuickActionCard = SquareQuickActionCard(
            titleRes = R.string.HOTEL_INFO_SPA_TREATMENT_AND_AMENITIES,
            featureImageRes = R.drawable.ic_spa_10,
            brandCode = "OX",
            actions = this
    )

    val onQuickActionButtonClick = {
        MRTSnackbar.makeAlertWithUserDismiss(
                window.decorView.rootView,
                "Quick Action Clicked via XML"
        )
                .show()
    }

    val onImageListLinkClick = {
        MRTSnackbar.makeAlertWithUserDismiss(
                window.decorView.rootView,
                "Image List Link Clicked via XML"
        )
                .show()
    }

    val cardItemTall = MImageTextStackCard(
            cardType = ImageTextStackCardType.TALL,
            imageUrl = samplePropertyImageUrl,
            title = "Title Name",
            actions = this
    )
    val cardItemSquare = MImageTextStackCard(
            cardType = ImageTextStackCardType.SQUARE,
            imageUrl = samplePropertyImageUrl,
            title = "Title Name",
            actions = this
    )
    val cardItems = listOf<GenericItem>(
            cardItemSquare,
            cardItemSquare,
            cardItemSquare,
            cardItemSquare
    )

    val checkBoxSmallStartItem = MListCheckBoxSmallItem(
            checkBoxText = "MListCheckbox Small",
            isCheckBoxChecked = false
    )

    val checkBoxSmallEndItem = MListCheckBoxSmallItem(
            checkBoxText = "MListCheckbox Small",
            isCheckBoxChecked = true,
            isControlRight = false
    )

    val checkBoxMediumStartItem = MListCheckBoxMediumItem(
            checkBoxText = "MListCheckbox Medium",
            isCheckBoxChecked = false
    )

    val checkBoxMediumEndItem = MListCheckBoxMediumItem(
            checkBoxText = "MListCheckbox Medium",
            isCheckBoxChecked = true,
            isControlRight = false
    )

    val checkBoxLargeItemStart = MListCheckBoxLargeItem(
            checkBoxText = "MListCheckbox Large",
            isCheckBoxChecked = true,
            isControlRight = false
    )

    val checkBoxLargeItemEnd = MListCheckBoxLargeItem(
            checkBoxText = "MListCheckbox Large",
            isCheckBoxChecked = false,
            isControlRight = true
    )

    val checkBoxLargeItemStartDescription = MListCheckBoxLargeItem(
            checkBoxText = "MListCheckbox Large",
            isCheckBoxChecked = true,
            isControlRight = false,
            descriptionText = "Some description"
    )

    val checkBoxLargeItemEndDescription = MListCheckBoxLargeItem(
            checkBoxText = "MListCheckbox Large",
            isCheckBoxChecked = false,
            isControlRight = true,
            descriptionText = "Some description"
    )

    val checkBoxLargeItemStartError = MListCheckBoxLargeItem(
            checkBoxText = "MListCheckbox Large",
            isCheckBoxChecked = true,
            isControlRight = false,
            errorText = "Some error"
    )

    val checkBoxLargeItemEndError = MListCheckBoxLargeItem(
            checkBoxText = "MListCheckbox Large",
            isCheckBoxChecked = false,
            isControlRight = true,
            errorText = "Some error"
    )

    val checkBoxLargeItemIcon = MListCheckBoxLargeItem(
            checkBoxText = "MListCheckbox Large",
            isCheckBoxChecked = false,
            isControlRight = true,
            iconDrawableRes = R.drawable.ic_body_lotion_10
    )

    val listExpandableItem = MListExpandableView(
            title = "Rate Details",
            subtitle = "Summer Savings",
            description = "Offer includes daily self-parking and a late checkout based on availability. Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do eiusmod tempor incididunt ut labore et dolore magna aliqua. Ut enim ad minim veniam, quis nostrud exercitation ullamco laboris nisi ut aliquip ex ea commodo consequat. Duis aute irure dolor in reprehenderit in voluptate velit esse cillum dolore eu fugiat nulla pariatur. Excepteur sint occaecat cupidatat non proident, sunt in culpa qui officia deserunt mollit anim id est laborum."
    )

    val isCardMobileKeySetupComplete = MutableLiveData(false)

    @Inject
    lateinit var brandInfo: BrandInfo

    public override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = DataBindingUtil.setContentView<PlatformActivityThemeDemoBinding>(
                this,
                R.layout.platform_activity_theme_demo
        )
        binding.lifecycleOwner = this
        binding.activity = this

        brandCode.observe(this) { brandCode ->
            binding.brandActionBackgroundTextView.text = getString(
                    R.string.DEMO_BRAND_ACTION,
                    getString(brandInfo.getBrandPrimaryButtonColor(brandCode))
            ).uppercase()

            binding.brandButton.text = getString(
                    R.string.DEMO_BRAND_ACTION_REVERSE,
                    getString(brandInfo.getBrandActionColor(brandCode))
            ).uppercase()

            binding.brandTextLinkColorTextView.text = getString(
                    R.string.DEMO_BRAND_TEXT_LINK,
                    getString(brandInfo.getBrandTextLinkColor(brandCode))
            ).uppercase()

            binding.brandIconColorTextView.text = getString(
                    R.string.DEMO_BRAND_ICON,
                    getString(brandInfo.getBrandIconColor(brandCode))
            ).uppercase()

            binding.brandBackgroundTextView.text = getString(
                    R.string.DEMO_BRAND_BACKGROUND,
                    getString(brandInfo.getBrandBackgroundColor(brandCode))
            ).uppercase()
        }

        binding.toggleDarkModeButton.setOnClickListener {
            if (AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_YES) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            }
        }

        // listener to demo text input error state
        val errorTextInputLayout = binding.errorTextInputLayout
        errorTextInputLayout.editText?.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {
                // No Op
            }

            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
                if (StringUtils.isEmpty(s)) {
                    errorTextInputLayout.error = null
                } else {
                    errorTextInputLayout.error = "Some error message"
                }
            }

            override fun afterTextChanged(s: Editable) {
                // No Op
            }
        })

        //setup dialog buttons
        binding.setupDialogs()

        //coachmark listeners
        binding.setupCoachMarkListeners()

        //general button listeners
        binding.setupGeneralButtonListeners()
    }

    fun onProgressButtonClick() {
        isProgressButtonLoading.value = true
        lifecycleScope.launch {
            delay(delayDuration)
            isProgressButtonLoading.postValue(false)
        }
    }

    fun onProgressDialogButtonClick() {
        ProgressDialogFragment.show("Loading...", supportFragmentManager)
        lifecycleScope.launch {
            delay(delayDuration)
            ProgressDialogFragment.dismiss(supportFragmentManager)
        }
    }

    fun onShowMessageClick(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    fun onLoadingStateClick() {
        heroItemLoading.setPropertyInfo(samplePropertyInfoModelLongLogo)
        heroItemLoading.setButtonRes(R.string.MOBILE_KEY_SHARED_KEY_HOTEL_DETAILS_LINK)
    }

    override fun onHeroPropertyButtonClicked() {
        Toast.makeText(this, "clicked", Toast.LENGTH_SHORT).show()
    }

    override fun onHeroViewClicked() {
        Toast.makeText(this, "clicked", Toast.LENGTH_SHORT).show()
    }

    override fun onClickQuickActionCard() {
        MRTSnackbar.makeAlertWithUserDismiss(
                window.decorView.rootView,
                "Quick Action Clicked via LISTENER"
        )
                .show()
    }

    override fun onImageTextStackCardClicked() {
        Toast.makeText(this, "imagetextstackcard clicked", Toast.LENGTH_SHORT).show()
    }

    override fun onClickImageListLink() {
        MRTSnackbar.makeAlertWithUserDismiss(
                window.decorView.rootView,
                "Image List Link Clicked via LISTENER"
        )
                .show()
    }

    override fun onSquareQuickActionCardClicked(titleRes: Int) {
        MRTSnackbar.makeAlertWithUserDismiss(
                window.decorView.rootView,
                "Square Quick Action Clicked via LISTENER"
        )
                .show()
    }

    fun toggleShowMore() {
        showMore.value = !(showMore.value ?: return)
    }

    private fun PlatformActivityThemeDemoBinding.setupGeneralButtonListeners() {
        showSnackbarMessageButton.setOnClickListener {
            MRTSnackbar.makeMessageAutoDismiss(
                    root,
                    "This is a message with Auto Dismiss",
                    Snackbar.LENGTH_LONG
            ).show()
        }

        showSnackbarAlertButton.setOnClickListener {
            MRTSnackbar.makeAlertAutoDismiss(root, "This is an Alert with auto dismiss")
                    .show()
        }

        showSnackbarMessageButtonUserDismiss.setOnClickListener {
            MRTSnackbar.makeAlertWithUserDismiss(root, "This is a message with User Dismiss")
                    .show()
        }

        showSnackbarMessageButtonUserDismissTwoButtons.setOnClickListener {
            MRTSnackbar.makeAlertWithUserDismiss(
                    root,
                    "This is a message with User Dismiss Two Buttons"
            ).addAction("Second Button", listener = {
                //no-op
            }).show()
        }

        showSnackbarAlertButtonUserDismiss.setOnClickListener {
            MRTSnackbar.makeAlertWithUserDismiss(root, "This is an Alert with User Dismiss")
                    .show()
        }

        showSnackbarAlertButtonUserDismissTwoButtons.setOnClickListener {
            MRTSnackbar.makeAlertWithUserDismiss(
                    root,
                    "This is an Alert with User Dismiss Two Buttons"
            ).addAction("Second Button", listener = {
                //no-op
            }).show()
        }

        filterChip.setOnClickListener {
            if (filterCount.value == null) {
                filterCount.value = 2
            } else {
                filterCount.value = null
            }
        }

        mQuickActionCard.onClickQuickActionCard {
            MRTSnackbar.makeAlertWithUserDismiss(root, "Quick Action Clicked")
                    .show()
        }

        mQuickActionCardLaundry.setQuickActionCardClickListener(this@ThemeDemoActivity)

        smallImageListLink.onClickImageListLink {
            MRTSnackbar.makeAlertWithUserDismiss(root, "Image List Link Clicked")
                    .show()
        }

        mediumImageListLink.setOnImageListLinkClickListener(this@ThemeDemoActivity)
    }

    private fun PlatformActivityThemeDemoBinding.setupCoachMarkListeners() {
        showPopUpWindowButton.setOnClickListener {
            coachMark {
                anchorView(R.id.show_pop_up_window_button)
                activity(this@ThemeDemoActivity)
                title("Demo Coach Mark")
                body("Some sort of body that is describing how to use a feature to the user")
                actionButton("next")
                actionListener {
                    TLogger.d("Demo CoachMark", "Action Clicked")
                    false //true if we want the action click to dismiss the popup
                }
                dismissListener {
                    TLogger.d("Demo CoachMark", "pop up dismissed")
                }

            }.show()
        }

        showPopUpChainWindowButton.setOnClickListener {
            val coachMark1 = coachMark {
                anchorView(R.id.show_pop_up_chain_window_button)
                activity(this@ThemeDemoActivity)
                title("Demo Chain 1")
                body("Message 1. Some sort of body that is describing how to use a feature to the user")
                actionButton("Next")
                actionListener {
                    TLogger.d("Demo CoachMark", "Action Clicked 1")
                    true //true if we want the action click to dismiss the popup
                }
                dismissListener {
                    TLogger.d("Demo CoachMark", "pop up dismissed 1")
                }

            }

            val coachMark2 = coachMark {
                anchorView(R.id.show_pop_up_window_button)
                activity(this@ThemeDemoActivity)
                title("Demo Chain 2")
                body("Message 2. Some sort of body that is describing how to use a feature to the user")
                actionButton("Done")
                actionListener {
                    TLogger.d("Demo CoachMark", "Action Clicked 2")
                    true //true if we want the action click to dismiss the popup
                }
                dismissListener {
                    TLogger.d("Demo CoachMark", "pop up dismissed 2")
                }
            }

            coachMarkChain {
                addToChain(coachMark1)
                addToChain(coachMark2)
                chainDismissListener {
                    TLogger.d("Demo CoachMark", "Chain Dismissed")
                }
            }.showChain()
        }
    }

    private fun PlatformActivityThemeDemoBinding.setupDialogs() {
        // Dialog Demo Listeners
        setupSimpleDialog()
        setupPositiveNegativeDialog()
        setupSingleChoiceDialog()
    }

    private fun PlatformActivityThemeDemoBinding.setupSimpleDialog() {
        showSimpleDialogButton.setOnClickListener {
            simpleDialog(
                    title = R.string.RESERVATION_CONFIRMATION_MEMBER_PROMPT_TITLE,
                    body = R.string.RESERVATION_CONFIRMATION_MEMBER_PROMPT_BODY,
                    positive = R.string.GENERAL_OK_BUTTON
            ) {
                when (it) {
                    DialogSelection.Positive -> {
                        Toast.makeText(
                                this@ThemeDemoActivity,
                                "Ok Click",
                                Toast.LENGTH_SHORT
                        ).show()
                    }

                    DialogSelection.Negative -> {
                        //Can't happen, no negative text.
                    }

                    DialogSelection.Cancel -> {
                        Toast.makeText(
                                this@ThemeDemoActivity,
                                "Dialog Cancelled",
                                Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
    }

    private fun PlatformActivityThemeDemoBinding.setupPositiveNegativeDialog() {
        showPositiveNegativeDialogButton.setOnClickListener {
            simpleDialog(
                    title = "Title",
                    body = "Some Message for a body",
                    positive = "Confirm",
                    negative = "Discard",
                    cancelable = false
            ) {
                when (it) {
                    DialogSelection.Positive -> {
                        Toast.makeText(
                                this@ThemeDemoActivity,
                                "Confirm Click",
                                Toast.LENGTH_SHORT
                        ).show()
                    }

                    DialogSelection.Negative -> {
                        Toast.makeText(
                                this@ThemeDemoActivity,
                                "Discard Click",
                                Toast.LENGTH_SHORT
                        ).show()
                    }

                    DialogSelection.Cancel -> {
                        //Non-Cancellable dialog, can't happen.
                    }
                }
            }
        }
    }

    private fun PlatformActivityThemeDemoBinding.setupSingleChoiceDialog() {
        showSingleChoiceDialogButton.setOnClickListener {
            val choices = arrayOf("Red", "Black", "White")
            singleChoiceDialog(
                    title = "Choose One",
                    positive = "Confirm",
                    singleChoiceList = choices,
            ) { button, selection ->
                when (button) {
                    DialogSelection.Positive -> {
                        Toast.makeText(
                                this@ThemeDemoActivity,
                                choices[selection] + " Selected",
                                Toast.LENGTH_SHORT
                        )
                                .show()
                    }

                    DialogSelection.Negative -> {
                        // Can't Happen, no created
                    }

                    DialogSelection.Cancel -> {
                        Toast.makeText(
                                this@ThemeDemoActivity,
                                "Dialog Cancelled",
                                Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
    }

    fun toggleControlToggleSwitchState(checked: Boolean) {
        controlToggleSwitchState.value = checked
    }

    fun toggleCardMobileKeySetupCompleted() {
        isCardMobileKeySetupComplete.value = !isCardMobileKeySetupComplete.value.getOrFalse()
    }
}

data class SampleQuickActionCardState(
        val brandCode: String = "OX",
        @DrawableRes val actionIcon: Int? = R.drawable.ic_mobile_key_10,
        val title: String = "State Title",
        val isPrimary: Boolean = true
)
