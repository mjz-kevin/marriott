package com.marriott.mrt.v10.features.common.featureflags

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.google.gson.Gson
import com.marriott.mrt.BuildConfig
import com.marriott.mrt.bonvoy_api.network.RetrofitEndpoint
import com.marriott.mrt.core.network.interceptors.InterceptorUtils.HeaderKeys
import com.marriott.mrt.core.network.services.config.ConfigService
import com.marriott.mrt.core.target.FeatureFlagTargetRequest
import com.marriott.mrt.core.util.AdobeUtils
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.networking.HttpResponseStatus
import com.marriott.mrt.v10.core.networking.dem.AdobeTargetEdgeBridge
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FlagRemoteSource
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagBuilder
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.KeyFlagUtils
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import okhttp3.Headers.Companion.headersOf
import okhttp3.ResponseBody
import org.junit.Before
import org.junit.Test
import retrofit2.Response
import retrofit2.Retrofit

class FeatureFlagBuilderTest : MarriottBaseBuilderTest<FeatureFlagBuilder>() {

    private val context: Context = mockk(relaxed = true)
    private val applicationStatePrefs: SharedPreferences = mockk(relaxed = true)
    private val keyFlagUtils: KeyFlagUtils = mockk(relaxed = true)
    private val endpoint: RetrofitEndpoint = mockk(relaxed = true)
    private val adobeTargetEdgeBridge: AdobeTargetEdgeBridge = mockk(relaxed = true)
    private val mockConfigService = mockk<ConfigService>()

    override fun builderProvider(): FeatureFlagBuilder {
        return FeatureFlagBuilder(
            context = context,
            applicationStatePrefs = applicationStatePrefs,
            keyFlagUtils = keyFlagUtils,
            endpoint = endpoint,
            adobeTargetEdgeBridge = adobeTargetEdgeBridge
        )
    }

    @Before
    fun setupResources() {
        mockkObject(DeviceUtils)
        mockkObject(FeatureFlagEntry)
        val retrofit = mockk<Retrofit>()
        coEvery { endpoint.retrofitAdapter() } returns retrofit
        coEvery { retrofit.create<ConfigService>(any()) } returns mockConfigService
        every { keyFlagUtils.getKeyFlagPermutations() } returns listOf("_android")
        mockkObject(DeviceUtils.Versions)
        mockkObject(AdobeUtils)
    }

    @Test
    fun `Test when device is not connected to network`() {
        every { DeviceUtils.isDeviceConnected(context) } returns false
        setupBuilder()
        runTest {
            val existingModels = mockk<List<FeatureFlagModel>>()
            val result = builder.build(existingModels)
            result.verifyError(
                "Failed to fetch feature flags. Device is not connected to the network."
            )
        }
    }

    @Test
    fun `Test when device is connected to network and feature flag fetch from Artifactory and via old target extension`() {
        coEvery { AdobeUtils.shouldCallEdge() } returns false
        val featureFlagForBooleanState = FeatureFlagEntry.ALLIANZ_TRIP_INSURANCE // Boolean State
        val featureFlagForTargetState = FeatureFlagEntry.BRANCH_DEEP_LINK // Target State
        val featureFlagForAppVersionState = FeatureFlagEntry.CERT_PINNING_DISABLED // Target State
        val featureFlagForRulesState =
            FeatureFlagEntry.CHASE_INSTANT_CREDIT_ENABLED // For Rules State
        val ruleObject = Gson().fromJson("""[{"ruleKey": "ruleKey"}]""", List::class.java)
        val featureFlagResponse = DataDefaults.defaultData<HashMap<String, Any>>().apply {
            this["${featureFlagForBooleanState.flagName}_android"] = "true"
            this[featureFlagForTargetState.flagName] = "target"
            this["${featureFlagForAppVersionState.flagName}_android_mi_storeGP"] = "10.35.0"
            this["${featureFlagForRulesState.flagName}_android"] = ruleObject
        }
        // Response For Boolean State
        val ffModelForBooleanState = getExpectedModelForBooleanState(featureFlagForBooleanState)
        // Response For Target State
        val ffModelForTargetState = getExpectedModelForTargetState(featureFlagForTargetState)
        //Response For App Version State
        val ffModelForAppVersionState =
            getExpectedModelForAppVersionState(featureFlagForAppVersionState)
        //Response For Rules State
        val ffModelForRulesState =
            getExpectedModelForRulesState(featureFlagForRulesState, ruleObject)
        //Mock DeviceUtils.isDeviceConnected to return true; required for network state
        every { DeviceUtils.isDeviceConnected(context) } returns true
        //Mock KeyFlagUtils.getKeyFlagPermutations to return list of permutations; required for permutations
        every { keyFlagUtils.getKeyFlagPermutations() } returns listOf("_android_mi_storeGP", "_android", "")
        //Mock ConfigService.getAllFeatureFlagsValue to return featureFlagResponse when called ;
        // required for feature flag response
        coEvery {
            mockConfigService.getAllFeatureFlagsValue(ifModifiedSince = any<String>())
        } returns Response.success(featureFlagResponse)
        // Mock AdobeUtils.getTargetContent to return expectedAdobeTargetFlags when called ; required for target state
        coEvery { AdobeUtils.getTargetContent(any()) } answers {
            firstArg<List<FeatureFlagTargetRequest>>()[0].contentCallback.call("true")
        }
        //Mock DeviceUtils.Versions.isNewerVersion to return false; required for app version state
        every { DeviceUtils.Versions.isNewerVersion(any(), any()) } returns false
        setupBuilder()
        runTest {
            val result = builder.build(
                listOf(
                    ffModelForBooleanState,
                    ffModelForTargetState,
                    ffModelForAppVersionState,
                    ffModelForRulesState
                )
            )
            result.verifySuccess {
                //Verify the response for Boolean state
                this.singleOrNull { it.flagName == featureFlagForBooleanState.flagName } isEqualTo ffModelForBooleanState
                //Verify the response for Target state
                this.singleOrNull { it.flagName == featureFlagForTargetState.flagName } isEqualTo ffModelForTargetState
                //Verify the response for App Version state
                this.singleOrNull { it.flagName == featureFlagForAppVersionState.flagName } isEqualTo ffModelForAppVersionState
                //Verify the response for Rules state
                this.singleOrNull { it.flagName == featureFlagForRulesState.flagName } isEqualTo ffModelForRulesState
            }
        }
    }

    @Test
    fun `Test when device is connected to network and feature flag fetch from Target via Edge`() {
        coEvery { AdobeUtils.shouldCallEdge() } returns true
        val featureFlagForBooleanState = FeatureFlagEntry.ALLIANZ_TRIP_INSURANCE // Boolean State
        val featureFlagForTargetState = FeatureFlagEntry.BRANCH_DEEP_LINK // Target State
        val featureFlagForAppVersionState = FeatureFlagEntry.CERT_PINNING_DISABLED // Target State
        val featureFlagForRulesState =
            FeatureFlagEntry.CHASE_INSTANT_CREDIT_ENABLED // For Rules State
        val ruleObject = Gson().fromJson("""[{"ruleKey": "ruleKey"}]""", List::class.java)
        val featureFlagResponse = DataDefaults.defaultData<HashMap<String, Any>>().apply {
            this["${featureFlagForBooleanState.flagName}_android"] = "true"
            this[featureFlagForTargetState.flagName] = "target"
            this["${featureFlagForAppVersionState.flagName}_android_mi_storeGP"] = "10.35.0"
            this["${featureFlagForRulesState.flagName}_android"] = ruleObject
        }
        // Response For Boolean State
        val ffModelForBooleanState = getExpectedModelForBooleanState(featureFlagForBooleanState)
        // Response For Target State
        val ffModelForTargetState = getExpectedModelForTargetState(featureFlagForTargetState)
        //Response For App Version State
        val ffModelForAppVersionState =
            getExpectedModelForAppVersionState(featureFlagForAppVersionState)
        //Response For Rules State
        val ffModelForRulesState =
            getExpectedModelForRulesState(featureFlagForRulesState, ruleObject)
        //Mock DeviceUtils.isDeviceConnected to return true; required for network state
        every { DeviceUtils.isDeviceConnected(context) } returns true
        //Mock KeyFlagUtils.getKeyFlagPermutations to return list of permutations; required for permutations
        every { keyFlagUtils.getKeyFlagPermutations() } returns listOf("_android_mi_storeGP", "_android", "")
        //Mock ConfigService.getAllFeatureFlagsValue to return featureFlagResponse when called ;
        // required for feature flag response
        coEvery {
            mockConfigService.getAllFeatureFlagsValue(ifModifiedSince = any<String>())
        } returns Response.success(featureFlagResponse)
        // Mock AdobeUtils.getTargetContent to return expectedAdobeTargetFlags when called ; required for target state

        //Mock DeviceUtils.Versions.isNewerVersion to return false; required for app version state
        every { DeviceUtils.Versions.isNewerVersion(any(), any()) } returns false
        coEvery { adobeTargetEdgeBridge.getFeatureFlagsFromTarget(any()) } returns mapOf(
            featureFlagForTargetState.targetFlagName to ffModelForTargetState.flagValue.orEmpty(),
        )
        setupBuilder()
        runTest {
            val result = builder.build(
                listOf(
                    ffModelForBooleanState,
                    ffModelForTargetState,
                    ffModelForAppVersionState,
                    ffModelForRulesState
                )
            )
            result.verifySuccess {
                //Verify the response for Boolean state
                this.singleOrNull { it.flagName == featureFlagForBooleanState.flagName } isEqualTo ffModelForBooleanState
                //Verify the response for Target state
                this.singleOrNull { it.flagName == featureFlagForTargetState.flagName } isEqualTo ffModelForTargetState
                //Verify the response for App Version state
                this.singleOrNull { it.flagName == featureFlagForAppVersionState.flagName } isEqualTo ffModelForAppVersionState
                //Verify the response for Rules state
                this.singleOrNull { it.flagName == featureFlagForRulesState.flagName } isEqualTo ffModelForRulesState
            }
        }
    }

    private fun getExpectedModelForRulesState(
        featureFlagForRulesState: FeatureFlagEntry,
        ruleObject: List<*>
    ) =
        FeatureFlagModel(
            flagName = featureFlagForRulesState.flagName,
            flagBoolean = null,
            flagValue = ruleObject.toString(),
            localValue = featureFlagForRulesState.defaultValue,
            remoteSource = FlagRemoteSource.Artifactory,
            remoteRawValue = ruleObject.toString()
        )

    private fun getExpectedModelForAppVersionState(
        featureFlagForAppVersionState: FeatureFlagEntry
    ) =
        FeatureFlagModel(
            flagName = featureFlagForAppVersionState.flagName,
            flagBoolean = true,
            flagValue = "10.35.0",
            localValue = featureFlagForAppVersionState.defaultValue,
            remoteSource = FlagRemoteSource.Artifactory,
            remoteRawValue = "10.35.0"
        )

    private fun getExpectedModelForTargetState(featureFlagForTargetState: FeatureFlagEntry) =
        FeatureFlagModel(
            flagName = featureFlagForTargetState.flagName,
            flagBoolean = true,
            flagValue = "true",
            localValue = featureFlagForTargetState.defaultValue,
            remoteSource = FlagRemoteSource.Target,
            remoteRawValue = "target"
        )

    private fun getExpectedModelForBooleanState(featureFlagForBooleanState: FeatureFlagEntry) =
        FeatureFlagModel(
            flagName = featureFlagForBooleanState.flagName,
            flagBoolean = true,
            flagValue = "true",
            localValue = featureFlagForBooleanState.defaultValue,
            remoteSource = FlagRemoteSource.Artifactory,
            remoteRawValue = "true"
        )

    @Test
    fun `Test when Artifactory fails with no existing models`() {
        //Mock DeviceUtils.isDeviceConnected to return true; required for network state
        coEvery { AdobeUtils.shouldCallEdge() } returns false
        every { DeviceUtils.isDeviceConnected(context) } returns true
        val responseBody = mockk<ResponseBody>()
        every { responseBody.contentType() } returns mockk(relaxed = true)
        every { responseBody.contentLength() } returns 1
        coEvery {
            mockConfigService.getAllFeatureFlagsValue(ifModifiedSince = any<String>())
        } returns Response.error(HttpResponseStatus.ERROR_NOT_FOUND, responseBody)
        val existingModels = null
        setupBuilder()
        runTest {
            val result = builder.build(existingModels)
            result.verifyError("Failed to fetch feature flags: 404")
        }
    }

    @Test
    fun `Test when Artifactory fails with existing models`() {
        coEvery { AdobeUtils.shouldCallEdge() } returns false
        val featureFlagForBooleanState = FeatureFlagEntry.ALLIANZ_TRIP_INSURANCE // Boolean State
        val featureFlagForTargetState = FeatureFlagEntry.BRANCH_DEEP_LINK // Target State
        val featureFlagForAppVersionState = FeatureFlagEntry.CERT_PINNING_DISABLED // Target State
        val featureFlagForRulesState =
            FeatureFlagEntry.CHASE_INSTANT_CREDIT_ENABLED // For Rules State
        val ruleObject = Gson().fromJson("""[{"ruleKey": "ruleKey"}]""", List::class.java)
        val ffModelForBooleanState = getExpectedModelForBooleanState(featureFlagForBooleanState)
        val ffModelForTargetState = getExpectedModelForTargetState(featureFlagForTargetState)
        val ffModelForAppVersionState =
            getExpectedModelForAppVersionState(featureFlagForAppVersionState)
        val ffModelForRulesState =
            getExpectedModelForRulesState(featureFlagForRulesState, ruleObject)
        every { DeviceUtils.isDeviceConnected(context) } returns true
        every { keyFlagUtils.getKeyFlagPermutations() } returns listOf("_android")
        val responseBody = mockk<ResponseBody>()
        every { responseBody.contentType() } returns mockk(relaxed = true)
        every { responseBody.contentLength() } returns 1
        coEvery {
            mockConfigService.getAllFeatureFlagsValue(ifModifiedSince = any<String>())
        } returns Response.error(HttpResponseStatus.ERROR_NOT_FOUND, responseBody)
        coEvery { AdobeUtils.getTargetContent(any()) } answers {
            firstArg<List<FeatureFlagTargetRequest>>()[0].contentCallback.call("true")
        }
        every { DeviceUtils.Versions.isNewerVersion(any(), any()) } returns false
        val existingModels =
            listOf(
                ffModelForBooleanState,
                ffModelForTargetState,
                ffModelForAppVersionState,
                ffModelForRulesState
            )

        setupBuilder()
        runTest {
            val result = builder.build(existingModels)
            result.verifySuccess {
                //Verify the response for Boolean state
                this.singleOrNull { it.flagName == featureFlagForBooleanState.flagName } isEqualTo ffModelForBooleanState
                //Verify the response for Target state
                this.singleOrNull { it.flagName == featureFlagForTargetState.flagName } isEqualTo ffModelForTargetState
                //Verify the response for App Version state
                this.singleOrNull { it.flagName == featureFlagForAppVersionState.flagName } isEqualTo ffModelForAppVersionState
                //Verify the response for Rules state
                this.singleOrNull { it.flagName == featureFlagForRulesState.flagName } isEqualTo ffModelForRulesState
            }
        }
    }

    @Test
    fun `Verify last modified header is set after response`() {
        //Mock DeviceUtils.isDeviceConnected to return true; required for network state
        coEvery { AdobeUtils.shouldCallEdge() } returns false
        every { DeviceUtils.isDeviceConnected(context) } returns true
        val lastModified = "Wed, 21 Oct 2015 07:28:00 GMT"
        val expectedLastModifiedKey =
            SharedPreferenceConstants.ApplicationStatePrefs.Keys.FEATURE_FLAG_ARTIFACTORY_LAST_MODIFIED +
                BuildConfig.VERSION_NAME.split("-")[0]
        val featureFlagResponse = DataDefaults.defaultData<HashMap<String, Any>>()
        coEvery {
            mockConfigService.getAllFeatureFlagsValue(ifModifiedSince = any<String>())
        } returns Response.success(
            featureFlagResponse, headersOf(HeaderKeys.LAST_MODIFIED, lastModified)
        )
        val existingModels = listOf(mockk<FeatureFlagModel>(relaxed = true))
        setupBuilder()
        runTest {
            builder.build(existingModels)
            verify {
                applicationStatePrefs.edit {
                    putString(
                        expectedLastModifiedKey,
                        lastModified
                    )
                }
            }
        }
    }

    override fun tearDown() {
        unmockkAll()
        super.tearDown()
    }
}
