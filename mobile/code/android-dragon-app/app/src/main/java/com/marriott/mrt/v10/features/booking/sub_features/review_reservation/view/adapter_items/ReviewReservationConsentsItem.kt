package com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.network.services.config.response.ContentResponse
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.ReviewResScreen.PROPERTY_TIMER_CONSENTS_CONTENT
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.ReviewResScreenTimer.TRANSACTION_REVIEW_RES_TIMER
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.config.getGenericMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductTermsModel
import com.marriott.mrt.v10.core.persistence.models.user.FeatureModel
import com.marriott.mrt.v10.core.persistence.models.user.UserAddressModel
import com.marriott.mrt.v10.core.repositories.guest.TemporaryGuestInfo
import com.marriott.mrt.v10.core.repositories.products.observeProducts
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.consent.ConsentAgreementComposeItem
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.consent.ConsentAgreementLinkComposeItem
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.consent.ConsentBodyComposeItem
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.consent.ConsentBodyLinkComposeItem
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.consent.ConsentCheckBoxComposeItem
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.consent.ConsentDividerComposeItem
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.consent.ConsentHeaderComposeItem
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.consent.ConsentHyperlink
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.consent.ConsentItem
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.consent.ConsentUrlComposeItem
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.consent.ReviewReservationConsentIntent
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.consent.applyConsentChecked
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.consent.preserveConsentInstances
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.consent.withAgreementErrorState
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationDependencyProvider
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationEvents
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationIntent
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationViewOrder.POSITION_CONSENTS
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view_model.refineCnConsentTermsUrl
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Locale

private const val CORE_REQUIRED_CONSENT = "core-required-consent"
private const val CORE_REQUIRED_CONSENT_COUNTRY = "core-required-consent-country"
private const val AGREED = "Y"

/**
 * Used to determine and display any necessary consents on ReviewRes.
 * If any consents are required, then the user must agree to them before completing the reservation.
 */
internal class ReviewReservationConsentsItem(
    private val dependencies: ReviewReservationDependencyProvider,
) : ReviewReservationContentBaseItem<ReviewReservationConsentsState>(),
    ReviewReservationDependencyProvider by dependencies {

    @Composable
    override fun ContentWithLifecycle(processIntent: (ReviewReservationIntent) -> Unit) {
        ReviewReservationConsentsContent(
            consents = viewState.consents,
            processIntent = { intent ->
                when (intent) {
                    is ReviewReservationConsentIntent.OnConsentChecked -> handleConsentChecked(intent)
                    is ReviewReservationConsentIntent.OnConsentUrlClicked -> handleConsentUrlClicked(intent)
                }
            },
        )
    }

    override fun onItemCreated() {
        lifecycleScope?.launch {
            combine(
                authManager.customerIdFlow,
                bookingRepository.booking().distinctUntilChangedBy {
                    it.roomRate.getRateProductId() +
                        it.reservation.temporaryGuestInfo.hashCode().toString()
                }
            ) { _, booking ->
                booking
            }.collectLatest { booking ->
                setInitialized(false)
                // product ID is required to advance
                val productId = booking.roomRate.getRateProductId() ?: return@collectLatest
                val productTerms = productsRepository.getProductTerms(productId)
                    .observeProducts().filterTerminalValues().first().successValue()
                updateConsents(
                    temporaryGuestInfo = booking.reservation.temporaryGuestInfo,
                    productTerms = productTerms,
                )
                setInitialized(true)
            }
        }
    }

    override fun buildInitialState() = ReviewReservationConsentsState()

    private fun handleConsentChecked(intent: ReviewReservationConsentIntent.OnConsentChecked) {
        updateState {
            var updatedConsents = consents.mapConsentChecked(intent)
            if (!intent.isAgreeAll) {
                updatedConsents = updatedConsents.syncChinaAgreeAll()
            }
            if (updatedConsents.isAllConsentsChecked()) {
                copy(
                    isConsentErrorVisible = false,
                    consents = updatedConsents.clearAgreementErrors(),
                )
            } else {
                copy(consents = updatedConsents)
            }
        }
    }

    private fun handleConsentUrlClicked(intent: ReviewReservationConsentIntent.OnConsentUrlClicked) {
        dispatchEvent(
            if (intent.isTermsSubScreen || intent.url == null) {
                ReviewReservationEvents.NavigateToTermsAndConditions
            } else {
                ReviewReservationEvents.NavigateToWebView(intent.url)
            }
        )
    }

    /**
     * @return whether or not all the displayed consents, if any, are checked
     */
    fun areConsentsValid(): Boolean = currentConsents().isAllConsentsChecked()

    /**
     * Displays an error on the consents section and scrolls the user to them.
     * Also makes an ADA announcement by focusing on error message.
     */
    fun scrollToConsentsError() {
        displayConsentsError(true)
        dispatchEvent(
            ReviewReservationEvents.NavigateToError(
                index = POSITION_CONSENTS,
                viewId = R.id.review_reservation_consents,
            )
        )
        dispatchEvent(
            ReviewReservationEvents.ShowErrorEvent(
                contentResolver.getString(R.string.CN_CONSENT_REQUIRED_CONSENTS_TOAST)
            )
        )
    }

    /**
     * return true if KR, VN, or CN consent is displayed.
     */
    fun getCoreRequiredConsentVisibility() = currentConsents().any {
        it.consentType == ConsentType.CHINA_CONSENT ||
            it.consentType == ConsentType.VIETNAM_CONSENT ||
            it.consentType == ConsentType.KOREA_CONSENT
    }

    /**
     * Fetches the product details and displays on UI, if any are required.
     *
     * Determines which required legal consents are required to be displayed and updates view accordingly.
     * Since the consents are being changed, it resets to remove any errors that may be present.
     *
     * China consent -> if its china app
     * Korea consent -> if user is signed in with korea country or as a guest user with korea device locale.
     * Japan consent -> if user is signed in with japan country or as a guest user with japan device locale.
     * German consent -> if user is in german device locale and the selected property has [ProductTermRules
     * .mustAccept] rule.
     * Venezuela consent -> if user selected Venezuela property, which has [ProductTermRules.mustAccept] rule.
     * Argos US consent -> if guest user is booking with US address.
     *
     * The user could be presented with multiple different consents at the same time.
     * Ex : China app + signed in with Korean address -> China + Korean consents
     */
    private suspend fun updateConsents(
        temporaryGuestInfo: TemporaryGuestInfo?,
        productTerms: ProductTermsModel?
    ) {
        if (productTerms == null) return // wait until product terms is init
        CrashReporter.startTransactionTimerProperty(
            transactionTag = TRANSACTION_REVIEW_RES_TIMER,
            timePropertyKey = PROPERTY_TIMER_CONSENTS_CONTENT,
        )

        val isAuthenticated = !authManager.customerId.isNullOrBlank()
        val countryCode = resolveConsentCountryCode(temporaryGuestInfo, isAuthenticated)

        verifyCoreRequiredConsents(countryCode)
        verifyLocaleAndProductConsents(
            productTerms = productTerms,
            isAuthenticated = isAuthenticated,
            temporaryGuestInfo = temporaryGuestInfo,
            countryCode = countryCode,
        )

        displayConsentsError(false)
        CrashReporter.endTransactionTimerProperty(
            transactionTag = TRANSACTION_REVIEW_RES_TIMER,
            timePropertyKey = PROPERTY_TIMER_CONSENTS_CONTENT,
        )
    }

    private suspend fun resolveConsentCountryCode(
        temporaryGuestInfo: TemporaryGuestInfo?,
        isAuthenticated: Boolean,
    ): String? {
        val userInfoModel = if (isAuthenticated) {
            userRepository.userInfo.observeUser().filterTerminalValues().first().value()
        } else {
            null
        }

        return temporaryGuestInfo?.countryCode
            ?: userInfoModel?.addresses?.firstOrNull()?.takeIf(UserAddressModel::isAddressComplete)?.countryCode
    }

    private suspend fun verifyCoreRequiredConsents(countryCode: String?) {
        // For KR, VN and CN users, if consent was accepted before, then hide it
        validCoreRequiredConsentVisibility(
            isValid = countryCode == Locale.KOREA.country,
            countryCode = countryCode,
            consentType = ConsentType.KOREA_CONSENT,
        )
        validCoreRequiredConsentVisibility(
            isValid = countryCode == Locale.CHINA.country,
            countryCode = countryCode,
            consentType = ConsentType.CHINA_CONSENT,
        )
        validCoreRequiredConsentVisibility(
            isValid = LocaleUtils.isHMTLocale(countryCode),
            countryCode = countryCode,
            consentType = ConsentType.HMT_CONSENT,
        )
        validCoreRequiredConsentVisibility(
            isValid = countryCode == LocaleUtils.VIETNAM_COUNTRY_CODE,
            countryCode = countryCode,
            consentType = ConsentType.VIETNAM_CONSENT,
        )
    }

    private fun verifyLocaleAndProductConsents(
        productTerms: ProductTermsModel,
        isAuthenticated: Boolean,
        temporaryGuestInfo: TemporaryGuestInfo?,
        countryCode: String?,
    ) {
        verifyConsentVisibility(
            isValid = countryCode == Locale.JAPAN.country,
            consentType = ConsentType.JAPAN_CONSENT,
        )

        val isValidDEConsent = productTerms.productRules.firstOrNull { rule ->
            rule.ruleId == ProductTermsModel.TERMS_AND_CONDITIONS_CODE_DE && rule.mustAccept
        } != null
        verifyConsentVisibility(
            isValid = isValidDEConsent,
            consentType = ConsentType.GERMAN_CONSENT,
        )

        val isValidVZConsent = productTerms.productRules.firstOrNull { rule ->
            rule.ruleId == ProductTermsModel.TERMS_AND_CONDITIONS_CODE_VZ && rule.mustAccept
        } != null
        verifyConsentVisibility(
            isValid = isValidVZConsent,
            consentType = ConsentType.VENEZUELA_CONSENT,
        )

        val isGuestAuthenticatedAndUS = !isAuthenticated && temporaryGuestInfo?.countryCode == Locale.US.country
        verifyConsentVisibility(
            isValid = isGuestAuthenticatedAndUS,
            consentType = ConsentType.ARGOS_US_GUEST_CONSENT,
        )
    }

    /**
     * Check if the core required consent was agreed
     */
    private suspend fun isCoreRequiredConsentAgreed(countryCode: String?): Boolean =
        if (authManager.customerId.isNullOrBlank() || countryCode.isNullOrBlank()) {
            false
        } else {
            val agreedConsent =
                getPrivacyConsentFeatures()?.firstOrNull { feature -> feature.feature?.code == CORE_REQUIRED_CONSENT }
                    .let { feature ->
                        feature?.value == AGREED
                    }
            if (agreedConsent) {
                getPrivacyConsentFeatures()?.filter { feature ->
                    feature.value != null && feature.feature?.code == CORE_REQUIRED_CONSENT_COUNTRY && feature.value == countryCode
                }?.size.getOrDefault() > 0
            } else {
                false
            }
        }

    /**
     * Returns the [FeatureModel] list
     */
    private suspend fun getPrivacyConsentFeatures() = userRepository.userInfo.observeUser().filterTerminalValues()
        .first().value()?.featuresByGroup.let { features -> features?.privacyConsentFeatures }

    /**
     * Returns the [ConsentItem] that have a [ConsentType].
     */
    private fun currentConsents() = viewState.consents

    /**
     * Verify and returns whether all displayed consents are checked or not.
     */
    private fun List<ConsentItem>.isAllConsentsChecked(): Boolean =
        filterIsInstance<ConsentCheckBoxComposeItem>().all(ConsentCheckBoxComposeItem::isChecked)

    private fun List<ConsentItem>.mapConsentChecked(
        intent: ReviewReservationConsentIntent.OnConsentChecked,
    ): List<ConsentItem> = map { item ->
        when (item) {
            is ConsentAgreementLinkComposeItem -> item.applyConsentChecked(intent)
            is ConsentAgreementComposeItem -> item.applyConsentChecked(intent)
            else -> item
        }
    }

    private fun List<ConsentItem>.syncChinaAgreeAll(): List<ConsentItem> {
        val allRequiredChecked = filterIsInstance<ConsentCheckBoxComposeItem>()
            .filter { item ->
                item.consentType == ConsentType.CHINA_CONSENT && when (item) {
                    is ConsentAgreementComposeItem -> !item.isAgreeAll
                    is ConsentAgreementLinkComposeItem -> true
                    else -> false
                }
            }
            .all { it.isChecked }

        return map { item ->
            if (item is ConsentAgreementComposeItem &&
                item.isAgreeAll &&
                item.consentType == ConsentType.CHINA_CONSENT
            ) {
                item.copy(isChecked = allRequiredChecked, showErrorColor = false)
            } else {
                item
            }
        }
    }

    private fun List<ConsentItem>.clearAgreementErrors(): List<ConsentItem> =
        map { item -> item.withAgreementErrorState(isVisible = false) }

    /**
     * Displays an error on the view because not all required consents have been agreed to.
     */
    private fun displayConsentsError(isVisible: Boolean) {
        updateState {
            copy(
                isConsentErrorVisible = isVisible,
                consents = consents.map { item -> item.withAgreementErrorState(isVisible) },
            )
        }
    }

    /**
     * Adds the appropriate consents in [newConsents] for type [ConsentType] to the view.
     */
    private fun addConsent(consentType: ConsentType, newConsents: List<ConsentItem>) {
        val consents = mutableListOf<ConsentItem>().apply {
            addAll(currentConsents().filter { it.consentType != consentType })
            addAll(newConsents)
            if (any { it is ConsentCheckBoxComposeItem }) {
                add(
                    index = 0,
                    element = ConsentHeaderComposeItem(
                        requiredConsentsTitle = consentType.consentsTitle,
                        consentType = consentType,
                    ),
                )
            }
        }

        updateState { copy(consents = viewState.consents.preserveConsentInstances(consents)) }
    }

    /**
     * Removes the consents with type [ConsentType] from the view.
     */
    private fun removeConsent(consentType: ConsentType) {
        val validConsents = currentConsents().filter { it.consentType != consentType }
        val consents = if (validConsents.isEmpty()) {
            emptyList()
        } else {
            listOf(
                ConsentHeaderComposeItem(
                    requiredConsentsTitle = consentType.consentsTitle,
                    consentType = consentType,
                )
            ) + validConsents
        }

        updateState { copy(consents = viewState.consents.preserveConsentInstances(consents)) }
    }

    /**
     * Updates the view based on whether the [consentType] should be displayed or not.
     * Removes consent if no longer needed (ex. the user edits their address and the country changed)
     *
     * @param isValid whether or not this consent is required
     */
    private fun verifyConsentVisibility(isValid: Boolean, consentType: ConsentType) {
        when {
            isValid ->
                when (consentType) {
                    ConsentType.VENEZUELA_CONSENT -> showVenezuelaConsent()
                    ConsentType.GERMAN_CONSENT -> showGermanConsent()
                    ConsentType.CHINA_CONSENT -> showChinaConsent()
                    ConsentType.HMT_CONSENT -> showHMTConsent()
                    ConsentType.KOREA_CONSENT -> showKoreaConsent()
                    ConsentType.JAPAN_CONSENT -> showJapanConsent()
                    ConsentType.VIETNAM_CONSENT -> showVietnamConsent()
                    ConsentType.ARGOS_US_GUEST_CONSENT -> showArgosUSGuestConsent()
                }

            isDisplayed(consentType) -> removeConsent(consentType)
        }
    }

    /**
     * Don't show the consent once the consent was agreed before
     */
    private suspend fun validCoreRequiredConsentVisibility(
        isValid: Boolean,
        countryCode: String?,
        consentType: ConsentType,
    ) {
        verifyConsentVisibility(isValid && (!isCoreRequiredConsentAgreed(countryCode)), consentType)
    }

    /**
     * @return whether or not the [consentType] is already displayed on the view
     */
    private fun isDisplayed(
        consentType: ConsentType
    ) = currentConsents().any { it.consentType == consentType }

    private fun showKoreaConsent() = lifecycleScope?.launch {
        configRepository.config().first().let { configModel ->
            val collectionUserPersonalDataUrl = configModel.getFullMobileNativeAppLink(
                key = ConfigModelKeys.KEY_LINK_VIEW_TERMS_COLLECTION_USER_PERSONAL_DATA_URL,
                contentResolver = contentResolver,
            )
            val provisionsPersonalDataUrl = configModel.getFullMobileNativeAppLink(
                key = ConfigModelKeys.KEY_LINK_VIEW_TERMS_PROVISIONS_PERSONAL_DATA_URL,
                contentResolver = contentResolver,
            )

            val kRConsent = listOf(
                ConsentBodyComposeItem(
                    consentType = ConsentType.KOREA_CONSENT,
                    description = R.string.REQUIRED_CONSENTS_FOR_RESERVATION_TEXT,
                ),
                ConsentAgreementComposeItem(
                    consentType = ConsentType.KOREA_CONSENT,
                    consentResId = R.string.KOREAN_JOIN_COLLECTION_USAGE_PERSONAL_DATA_TEXT,
                ),
                ConsentUrlComposeItem(
                    consentType = ConsentType.KOREA_CONSENT,
                    label = R.string.KOREAN_CONSENT_VIEW_TERMS_TEXT,
                    url = collectionUserPersonalDataUrl,
                ),
                ConsentAgreementComposeItem(
                    consentType = ConsentType.KOREA_CONSENT,
                    consentResId = R.string.KOREAN_JOIN_CROSS_BORDER_TEXT,
                ),
                ConsentUrlComposeItem(
                    consentType = ConsentType.KOREA_CONSENT,
                    label = R.string.KOREAN_CONSENT_VIEW_TERMS_TEXT,
                    url = provisionsPersonalDataUrl,
                )
            )
            addConsent(
                consentType = ConsentType.KOREA_CONSENT,
                newConsents = kRConsent,
            )
        }
    }

    private fun showChinaConsent() = lifecycleScope?.launch {
        configRepository.config().first().let { configModel ->
            val termsOfUseUrl = configModel.getFullMobileNativeAppLink(
                key = ConfigModelKeys.KEY_LINK_JOIN_TERMS_OF_USE_URL,
                contentResolver = contentResolver,
            ).refineCnConsentTermsUrl(configModel)
            val isMainLandChina = LocaleUtils.isMainlandChinaLocale()
            val chinaPrivacyStatementUrl = if (isMainLandChina) {
                // The below link will be used when region is China and system language is Simplified-Chinese.
                configModel.baseUrlZh + configModel.getGenericMobileNativeAppLink(
                    key = ConfigModelKeys.KEY_ABOUT_PRIVACY_URL,
                    contentResolver = contentResolver,
                )
            } else {
                // The below link will be used when region is China but system language is non-Simplified-Chinese.
                configModel.baseUrlZh.replace(
                    oldValue = ".cn",
                    newValue = "",
                ) + configModel.getGenericMobileNativeAppLink(
                    key = ConfigModelKeys.KEY_REGION_CHINA_PRIVACY_EXCLUDE_CN_URL,
                    contentResolver = contentResolver,
                )
            }.refineCnConsentTermsUrl(configModel)
            val cnConsentTermsOfUseUrl =
                if (configModel.getGenericMobileNativeAppLink(
                        key = ConfigModelKeys.KEY_LINK_JOIN_KR_TERMS_AND_CONDITION_URL,
                        contentResolver = contentResolver,
                    ).isBlank()
                ) {
                    configModel.getFullMobileNativeAppLink(
                        key = ConfigModelKeys.KEY_LINK_JOIN_TERMS_AND_CONDITION_URL,
                        contentResolver = contentResolver,
                    )
                } else {
                    configModel.getFullMobileNativeAppLink(
                        key = ConfigModelKeys.KEY_LINK_JOIN_KR_TERMS_AND_CONDITION_URL,
                        contentResolver = contentResolver,
                    )
                }.refineCnConsentTermsUrl(configModel)

            val cnRequiredConsents = mutableListOf<ConsentItem>()
            val agreeAllConsents = ConsentAgreementComposeItem(
                consentType = ConsentType.CHINA_CONSENT,
                consentResId = R.string.CN_CONSENT_REQUIRED_RESERVATION_AGREE_ALL,
                isAgreeAll = true,
            )

            cnRequiredConsents.add(
                ConsentAgreementLinkComposeItem(
                    consentType = ConsentType.CHINA_CONSENT,
                    consentResId = R.string.CN_CONSENT_DATA_USAGE_TERMS_TEXT,
                    linkList = cnConsentLinkList(
                        termsOfUseUrl = termsOfUseUrl,
                        chinaPrivacyStatementUrl = chinaPrivacyStatementUrl,
                        cnConsentTermsOfUseUrl = cnConsentTermsOfUseUrl,
                    ),
                )
            )
            cnRequiredConsents.add(
                ConsentAgreementComposeItem(
                    consentType = ConsentType.CHINA_CONSENT,
                    consentResId = R.string.CN_CONSENT_CROSS_BORDER_TERMS_TEXT,
                )
            )
            cnRequiredConsents.add(
                ConsentAgreementComposeItem(
                    consentType = ConsentType.CHINA_CONSENT,
                    consentResId = R.string.CN_CONSENT_SENSITIVE_DATA_SWITCH_TEXT,
                )
            )
            cnRequiredConsents.add(
                ConsentAgreementComposeItem(
                    consentType = ConsentType.CHINA_CONSENT,
                    consentResId = R.string.CN_CONSENT_THIRD_PARTY_SWITCH_TEXT,
                )
            )
            addConsent(
                consentType = ConsentType.CHINA_CONSENT,
                newConsents = listOf(
                    agreeAllConsents,
                    ConsentDividerComposeItem(ConsentType.CHINA_CONSENT),
                ) + cnRequiredConsents,
            )
        }
    }

    private fun cnConsentLinkList(
        termsOfUseUrl: String,
        chinaPrivacyStatementUrl: String,
        cnConsentTermsOfUseUrl: String,
    ): List<ConsentHyperlink> = listOf(
        ConsentHyperlink(
            linkTextResId = R.string.CN_CONSENT_TERMS_OF_USE_TEXT,
            linkUrl = termsOfUseUrl,
            wrapWithCnBookTitleMarks = true,
        ),
        ConsentHyperlink(
            linkTextResId = R.string.JOIN_NOW_CN_TERMS_AND_CONDITIONS,
            linkUrl = cnConsentTermsOfUseUrl,
            wrapWithCnBookTitleMarks = true,
        ),
        ConsentHyperlink(
            linkTextResId = R.string.CN_CONSENT_PRIVACY_STATEMENT_TEXT,
            linkUrl = chinaPrivacyStatementUrl,
            wrapWithCnBookTitleMarks = true,
        ),
    )

    private fun showHMTConsent() = lifecycleScope?.launch {
        configRepository.config().first().let { configModel ->
            val termsOfUseUrl = configModel.getFullMobileNativeAppLink(
                key = ConfigModelKeys.KEY_LINK_JOIN_TERMS_OF_USE_URL,
                contentResolver = contentResolver,
            ).refineCnConsentTermsUrl(configModel)

            val privacyStatementUrl = configModel.getFullMobileNativeAppLink(
                key = ContentResponse.KEY_ABOUT_PRIVACY_URL,
                contentResolver = contentResolver,
            ).refineCnConsentTermsUrl(configModel)

            addConsent(
                consentType = ConsentType.HMT_CONSENT,
                newConsents = listOf(
                    ConsentBodyLinkComposeItem(
                        consentType = ConsentType.HMT_CONSENT,
                        consentResId = R.string.HMT_CONSENT_DATA_USAGE_TERMS_TEXT,
                        linkList = hmtConsentLinkList(
                            termsOfUseUrl = termsOfUseUrl,
                            privacyStatementUrl = privacyStatementUrl,
                        ),
                    ),
                ),
            )
        }
    }

    private fun hmtConsentLinkList(
        termsOfUseUrl: String,
        privacyStatementUrl: String,
    ): List<ConsentHyperlink> = listOf(
        ConsentHyperlink(
            linkTextResId = R.string.CN_CONSENT_TERMS_OF_USE_TEXT,
            linkUrl = termsOfUseUrl,
            wrapWithCnBookTitleMarks = true,
        ),
        ConsentHyperlink(
            linkTextResId = R.string.HMT_CONSENT_PRIVACY,
            linkUrl = privacyStatementUrl,
            wrapWithCnBookTitleMarks = true,
        ),
    )

    private fun showArgosUSGuestConsent() = lifecycleScope?.launch {
        configRepository.config().first().let { configModel ->
            val termsOfUseUrl = configModel.getFullMobileNativeAppLink(
                key = ConfigModelKeys.KEY_LINK_JOIN_TERMS_OF_USE_URL,
                contentResolver = contentResolver,
            )
            val dataPrivacyUrl = configModel.getFullMobileNativeAppLink(
                key = ConfigModelKeys.KEY_ABOUT_PRIVACY_URL,
                contentResolver = contentResolver,
            )
            val privacyRightsUrl = configModel.getGenericMobileNativeAppLink(
                key = ConfigModelKeys.KEY_YOUR_PRIVACY_RIGHTS,
                contentResolver = contentResolver,
            )
            val californiaFinancialUrl = configModel.getGenericMobileNativeAppLink(
                key = ConfigModelKeys.KEY_LINK_CALIFORNIA_PRIVACY_POLICY_URL,
                contentResolver = contentResolver,
            )

            val argosUsConsent = listOf(
                ConsentBodyComposeItem(
                    consentType = ConsentType.ARGOS_US_GUEST_CONSENT,
                    description = R.string.RESERVATION_CONSENT_TEXT,
                ),
                ConsentUrlComposeItem(
                    consentType = ConsentType.ARGOS_US_GUEST_CONSENT,
                    label = R.string.CONSENT_TERMS_OF_USE_TEXT,
                    url = termsOfUseUrl,
                ),
                ConsentUrlComposeItem(
                    consentType = ConsentType.ARGOS_US_GUEST_CONSENT,
                    label = R.string.RESERVATION_PRIVACY_POLICY_TITLE,
                    url = dataPrivacyUrl,
                ),
                ConsentUrlComposeItem(
                    consentType = ConsentType.ARGOS_US_GUEST_CONSENT,
                    label = R.string.YOUR_PRIVACY_CHOICES,
                    url = privacyRightsUrl,
                ),
                ConsentUrlComposeItem(
                    consentType = ConsentType.ARGOS_US_GUEST_CONSENT,
                    label = R.string.JOIN_NOW_CALIFORNIA_NOTICE_FINANCIAL_INCENTIVES,
                    url = californiaFinancialUrl,
                )
            )
            addConsent(
                consentType = ConsentType.ARGOS_US_GUEST_CONSENT,
                newConsents = argosUsConsent,
            )
        }
    }

    private fun showVietnamConsent() = lifecycleScope?.launch {
        configRepository.config().first().let { configModel ->
            val termsOfUseUrl = configModel.getFullMobileNativeAppLink(
                key = ConfigModelKeys.KEY_LINK_JOIN_TERMS_OF_USE_URL,
                contentResolver = contentResolver,
            )
            val marriottGroupUrl = configModel.getFullMobileNativeAppLink(
                key = ConfigModelKeys.KEY_LINK_MARRIOTT_GROUP_URL,
                contentResolver = contentResolver,
            )
            val globalPrivacyStatementUrl = configModel.getFullMobileNativeAppLink(
                key = ConfigModelKeys.KEY_ABOUT_PRIVACY_URL,
                contentResolver = contentResolver,
            )

            val vNConsent = listOf(
                ConsentBodyComposeItem(
                    consentType = ConsentType.VIETNAM_CONSENT,
                    description = R.string.RESERVATION_VN_CONSENT_REQUIRED_CONSENTS_SUBTITLE_TEXT,
                ),
                ConsentAgreementComposeItem(
                    consentType = ConsentType.VIETNAM_CONSENT,
                    consentResId = R.string.RESERVATION_VN_CONSENT_PERSONAL_DATA_TERMS_TEXT,
                ),
                ConsentUrlComposeItem(
                    consentType = ConsentType.VIETNAM_CONSENT,
                    label = R.string.CONSENT_TERMS_OF_USE_TEXT,
                    url = termsOfUseUrl,
                ),
                ConsentUrlComposeItem(
                    consentType = ConsentType.VIETNAM_CONSENT,
                    label = R.string.CONSENT_GLOBAL_PRIVACY,
                    url = globalPrivacyStatementUrl,
                ),
                ConsentAgreementComposeItem(
                    consentType = ConsentType.VIETNAM_CONSENT,
                    consentResId = R.string.RESERVATION_VN_CONSENT_CROSS_BORDER_SWITCH_TEXT,
                ),
                ConsentUrlComposeItem(
                    consentType = ConsentType.VIETNAM_CONSENT,
                    label = R.string.CONSENT_MARRIOTT_GROUP_TEXT,
                    url = marriottGroupUrl,
                ),
                ConsentUrlComposeItem(
                    consentType = ConsentType.VIETNAM_CONSENT,
                    label = R.string.CONSENT_GLOBAL_PRIVACY,
                    url = globalPrivacyStatementUrl,
                )
            )
            addConsent(
                consentType = ConsentType.VIETNAM_CONSENT,
                newConsents = vNConsent,
            )
        }
    }

    private fun showVenezuelaConsent() {
        val venezuelaConsent = listOf(
            ConsentBodyComposeItem(
                consentType = ConsentType.VENEZUELA_CONSENT,
                description = R.string.REVIEW_RESERVATION_NEED_TERMS_ACCEPT_ERROR_TEXT,
            ),
            ConsentAgreementComposeItem(
                consentType = ConsentType.VENEZUELA_CONSENT,
                consentResId = R.string.TERMS_AND_CONDITIONS_READ_AND_ACCEPTED_TEXT,
            ),
            ConsentUrlComposeItem(
                consentType = ConsentType.VENEZUELA_CONSENT,
                label = R.string.TERMS_AND_CONDITIONS_TITLE,
                isTermsSubScreen = true,
            )
        )
        addConsent(
            consentType = ConsentType.VENEZUELA_CONSENT,
            newConsents = venezuelaConsent,
        )
    }

    private fun showGermanConsent() {
        val germanConsent = listOf(
            ConsentBodyComposeItem(
                consentType = ConsentType.GERMAN_CONSENT,
                description = R.string.REVIEW_RESERVATION_NEED_TERMS_ACCEPT_ERROR_TEXT,
            ),
            ConsentAgreementComposeItem(
                consentType = ConsentType.GERMAN_CONSENT,
                consentResId = R.string.RESERVATION_REVIEW_GERMAN_CONSENT,
            )
        )
        addConsent(
            consentType = ConsentType.GERMAN_CONSENT,
            newConsents = germanConsent,
        )
    }

    private fun showJapanConsent() = lifecycleScope?.launch {
        configRepository.config().first().let {
            val japanConsent = listOf(
                ConsentBodyComposeItem(
                    consentType = ConsentType.JAPAN_CONSENT,
                    description = R.string.JP_CONSENT_PERSONAL_DATA_TERMS_TEXT,
                ),
                ConsentUrlComposeItem(
                    consentType = ConsentType.JAPAN_CONSENT,
                    label = R.string.JOIN_NOW_GLOBAL_PRIVACY,
                    url = it.getFullMobileNativeAppLink(
                        key = ConfigModelKeys.KEY_LINK_JOIN_JP_PRIVACY_MODAL_URL,
                        contentResolver = contentResolver,
                    ),
                ),
                ConsentUrlComposeItem(
                    consentType = ConsentType.JAPAN_CONSENT,
                    label = R.string.CN_CONSENT_MARRIOTT_GROUP_TEXT,
                    url = it.getFullMobileNativeAppLink(
                        key = ConfigModelKeys.KEY_LINK_JOIN_JP_PRIVACY_MARRIOTT_GROUP_MODAL_URL,
                        contentResolver = contentResolver,
                    ),
                ),
                ConsentUrlComposeItem(
                    consentType = ConsentType.JAPAN_CONSENT,
                    label = R.string.JOIN_NOW_PPC,
                    url = it.mobileNativeAppLinks[ConfigModelKeys.KEY_LINK_JOIN_JP_PPC_URL],
                )
            )
            addConsent(
                consentType = ConsentType.JAPAN_CONSENT,
                newConsents = japanConsent,
            )
        }
    }
}

internal data class ReviewReservationConsentsState(
    val isConsentErrorVisible: Boolean = false,
    val consents: List<ConsentItem> = emptyList(),
)

@Composable
private fun ReviewReservationConsentsContent(
    consents: List<ConsentItem>,
    processIntent: (ReviewReservationConsentIntent) -> Unit,
) {
    if (consents.isEmpty()) return

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.baseBackground)
            .padding(bottom = 14.dp),
    ) {
        consents.forEachIndexed { index, consent ->
            key(consent.key(index)) {
                consent.Content(processIntent = processIntent)
            }
        }
    }
}

@MrtPreview
@Composable
private fun ReviewReservationConsentsContentPreview() {
    BonvoyTheme {
        ReviewReservationConsentsContent(
            consents = listOf(
                ConsentAgreementComposeItem(
                    consentType = ConsentType.CHINA_CONSENT,
                    consentResId = R.string.CN_CONSENT_REQUIRED_RESERVATION_AGREE_ALL,
                    isAgreeAll = true,
                ),
                ConsentDividerComposeItem(ConsentType.CHINA_CONSENT),
                ConsentAgreementLinkComposeItem(
                    consentType = ConsentType.CHINA_CONSENT,
                    consentResId = R.string.CN_CONSENT_DATA_USAGE_TERMS_TEXT,
                    linkList = listOf(
                        ConsentHyperlink(
                            linkTextResId = R.string.CN_CONSENT_TERMS_OF_USE_TEXT,
                            linkUrl = "https://example.com/terms",
                        ),
                    ),
                ),
                ConsentAgreementComposeItem(
                    consentType = ConsentType.CHINA_CONSENT,
                    consentResId = R.string.CN_CONSENT_CROSS_BORDER_TERMS_TEXT,
                ),
            ),
            processIntent = {},
        )
    }
}
