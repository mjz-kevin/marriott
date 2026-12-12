package com.marriott.mrt.v10.features.common.featureflags

import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isInstanceOf
import com.marriott.mrt.v10.core.persistence.daos.feature_flag.FeatureFlagDao
import com.marriott.mrt.v10.core.persistence.models.ModelUpdateTime
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FLAG_ON
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagModelUpdate
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FlagRemoteSource
import com.marriott.mrt.v10.core.repositories.MRTModelStateManager
import com.marriott.mrt.v10.core.repositories.debug.DebugRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagBuilder
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Test

class FeatureFlagRepositoryTest : MarriottBaseTest() {

    private val featureFlagDao: FeatureFlagDao = mockk(relaxed = true)
    private val featureFlagBuilder: FeatureFlagBuilder = mockk(relaxed = true)
    private val mrtModelStateManager: MRTModelStateManager = mockk(relaxed = true)
    private val debugRepository: DebugRepository = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)

    private fun buildFeatureFlagRepositoryObject(modelStateManager: () -> MRTModelStateManager = { mrtModelStateManager }) =
            FeatureFlagRepository(
                    featureFlagDao,
                    featureFlagBuilder,
                    modelStateManager(),
                    debugRepository,
                    authManager
            )

    @Test
    fun `Test if isFlagEnabled should return true when flag is enabled`() {
        // Given
        val featureFlagEntry = FeatureFlagEntry.ALLIANZ_TRIP_INSURANCE
        val enabledValue = FLAG_ON
        val featureFlagModel = FeatureFlagModel(
                flagName = featureFlagEntry.flagName,
                flagBoolean = true,
                flagValue = enabledValue,
                localValue = enabledValue,
                remoteSource = FlagRemoteSource.Artifactory,
                remoteRawValue = enabledValue
        )
        val flow = flowOf(featureFlagModel)
        every { featureFlagDao.featureFlagFlow(any()) } returns flow
        val featureFlagRepository = buildFeatureFlagRepositoryObject()
        // When
        runTest {
            featureFlagRepository.isFlagEnabled(featureFlagEntry, enabledValue) isEqualTo true
        }
    }

    @Test
    fun `Test isABFlagEnabled should call the function for the enabled recipe`() {
        // Given
        val featureFlagEntry = FeatureFlagEntry.ALLIANZ_TRIP_INSURANCE
        val recipe1 = "recipe1"
        val recipe2 = "recipe2"
        val recipe1Fun = mockk<suspend () -> Unit>(relaxed = true)
        val recipe2Fun = mockk<suspend () -> Unit>(relaxed = true)
        val flagRecipes = mapOf(
            recipe1 to recipe1Fun,
            recipe2 to recipe2Fun
        )

        val featureFlagModel = FeatureFlagModel(
                flagName = featureFlagEntry.flagName,
                flagBoolean = null,
                flagValue = recipe2,
                localValue = recipe2,
                remoteSource = FlagRemoteSource.Artifactory,
                remoteRawValue = recipe2
        )
        val flow = flowOf(featureFlagModel)
        every { featureFlagDao.featureFlagFlow(any()) } returns flow
        coEvery { recipe2Fun.invoke() } returns Unit
        val featureFlagRepository = buildFeatureFlagRepositoryObject()
        // When
        runTest {
            featureFlagRepository.isABFlagEnabled<Unit?>(featureFlagEntry, flagRecipes)
            coVerify {
                recipe2Fun.invoke()
            }
        }
    }

    @Test
    fun `Test isABFlagEnabled should call default for no or disabled recipes`() {
        // Given
        val featureFlagEntry = FeatureFlagEntry.ALLIANZ_TRIP_INSURANCE
        val recipe1 = "recipe1"
        val recipe2 = "recipe2"
        val recipe1Fun = mockk<suspend () -> Unit>(relaxed = true)
        val recipe2Fun = mockk<suspend () -> Unit>(relaxed = true)
        val flagRecipes = mapOf(
            recipe1 to recipe1Fun,
            recipe2 to recipe2Fun
        )

        val featureFlagModel = FeatureFlagModel(
                flagName = featureFlagEntry.name,
                flagBoolean = null,
                flagValue = "recipe3",
                localValue = "recipe3",
                remoteSource = FlagRemoteSource.Artifactory,
                remoteRawValue = "recipe3"
        )
        val flow = flowOf(featureFlagModel)
        every { featureFlagDao.featureFlagFlow(any()) } returns flow
        coEvery { recipe1Fun.invoke() } returns Unit
        val featureFlagRepository = buildFeatureFlagRepositoryObject()
        // When
        runTest {
            featureFlagRepository.isABFlagEnabled<Unit?>(featureFlagEntry, flagRecipes)
            coVerify {
                recipe1Fun.invoke()
            }
        }
    }

    @Test
    fun `Test isABFlagEnabled should not call default for no or disabled recipes`() {
        // Given
        val featureFlagEntry = FeatureFlagEntry.ALLIANZ_TRIP_INSURANCE
        val recipe1 = "recipe1"
        val recipe2 = "recipe2"
        val recipe1Fun = mockk<suspend () -> Unit>(relaxed = true)
        val recipe2Fun = mockk<suspend () -> Unit>(relaxed = true)
        val flagRecipes = mapOf(
            recipe1 to recipe1Fun,
            recipe2 to recipe2Fun
        )

        val featureFlagModel = FeatureFlagModel(
                flagName = featureFlagEntry.name,
                flagBoolean = null,
                flagValue = "recipe3",
                localValue = "recipe3",
                remoteSource = FlagRemoteSource.Artifactory,
                remoteRawValue = "recipe3"
        )
        val flow = flowOf(featureFlagModel)
        every { featureFlagDao.featureFlagFlow(any()) } returns flow
        coEvery { recipe1Fun.invoke() } returns Unit
        val featureFlagRepository = buildFeatureFlagRepositoryObject()
        // When
        runTest {
            featureFlagRepository.isABFlagEnabled<Unit?>(featureFlagEntry, flagRecipes, false)
            coVerify(exactly = 0) {
                recipe1Fun.invoke()
                recipe2Fun.invoke()
            }
        }
    }

    @Test
    fun `Test isFlagEnabledFlow should return the flag from the dao`() {
        // Given
        val featureFlagEntry = FeatureFlagEntry.ALLIANZ_TRIP_INSURANCE
        val featureFlagModel = FeatureFlagModel(
                flagName = featureFlagEntry.flagName,
                flagBoolean = null,
                flagValue = "true",
                localValue = "true",
                remoteSource = FlagRemoteSource.Artifactory,
                remoteRawValue = "true"
        )
        val flow = flowOf(featureFlagModel)
        every { featureFlagDao.featureFlagFlow(any()) } returns flow
        val featureFlagRepository = buildFeatureFlagRepositoryObject()
        // When
        runTest {
            featureFlagRepository.isFlagEnabledFlow(featureFlagEntry).first() isEqualTo featureFlagModel.isFlagEnabled()
        }
    }

    @Test
    fun `Test isFlagEnabledFlow should return the default value if no flag is found`() {
        // Given
        val featureFlagEntry = FeatureFlagEntry.ALLIANZ_TRIP_INSURANCE
        val featureFlagModel = FeatureFlagModel(
                flagName = featureFlagEntry.flagName,
                flagBoolean = null,
                flagValue = null,
                localValue = "true",
                remoteSource = FlagRemoteSource.None,
                remoteRawValue = null
        )
        val flow = flowOf<FeatureFlagModel?>(null)
        every { featureFlagDao.featureFlagFlow(any()) } returns flow
        val featureFlagRepository = buildFeatureFlagRepositoryObject()
        // When
        runTest {
            featureFlagRepository.isFlagEnabledFlow(featureFlagEntry).first() isEqualTo featureFlagModel.isFlagEnabled()
        }
    }

    @Test
    fun `Test isFlagEnabledFlow should return the default value if flag is found but flag state is null`() {
        // Given
        val featureFlagEntry = FeatureFlagEntry.ALLIANZ_TRIP_INSURANCE
        val featureFlagModel = FeatureFlagModel(
                flagName = featureFlagEntry.flagName,
                flagBoolean = null,
                flagValue = null,
                localValue = null,
                remoteSource = FlagRemoteSource.None,
                remoteRawValue = null
        )
        val expected = featureFlagModel.copy(localValue = featureFlagEntry.defaultValue)
        val flow = flowOf<FeatureFlagModel?>(featureFlagModel)
        every { featureFlagDao.featureFlagFlow(any()) } returns flow
        val featureFlagRepository = buildFeatureFlagRepositoryObject()
        // When
        runTest {
            featureFlagRepository.isFlagEnabledFlow(featureFlagEntry).first() isEqualTo expected.isFlagEnabled()

        }
    }

    @Test
    fun `Test getFeatureFlagState method when flag is enabled`() {
        // Given
        val featureFlagEntry = FeatureFlagEntry.ALLIANZ_TRIP_INSURANCE
        val enabledValue = FLAG_ON
        val featureFlagModel = FeatureFlagModel(
                flagName = featureFlagEntry.name,
                flagBoolean = true,
                flagValue = enabledValue,
                localValue = enabledValue,
                remoteSource = FlagRemoteSource.Artifactory,
                remoteRawValue = enabledValue
        )
        every { featureFlagDao.featureFlag(any()) } returns featureFlagModel
        val featureFlagRepository = buildFeatureFlagRepositoryObject()
        // When
        val result = featureFlagRepository.getFeatureFlagState(featureFlagEntry, enabledValue)
        // Then
        result isEqualTo true
    }

    @Test
    fun `Test getFeatureFlagState method when flag is disabled`() {
        // Given
        val featureFlagEntry = FeatureFlagEntry.ALLIANZ_TRIP_INSURANCE
        val featureFlagModel = FeatureFlagModel(
                flagName = featureFlagEntry.name,
                flagBoolean = false,
                flagValue = "false",
                localValue = "false",
                remoteSource = FlagRemoteSource.Artifactory,
                remoteRawValue = "false"
        )
        every { featureFlagDao.featureFlag(any()) } returns featureFlagModel
        val featureFlagRepository = buildFeatureFlagRepositoryObject()
        // When
        val result = featureFlagRepository.getFeatureFlagState(featureFlagEntry)
        // Then
        result isEqualTo false

    }

    @Test
    fun `Test getFeatureFlagState when flag doesn't exist in DAO`() {
        // Given
        val featureFlagEntry = FeatureFlagEntry.ALLIANZ_TRIP_INSURANCE
        val expected = featureFlagEntry.defaultValue == FLAG_ON
        every { featureFlagDao.featureFlag(any()) } returns null
        val featureFlagRepository = buildFeatureFlagRepositoryObject()
        // When
        val result = featureFlagRepository.getFeatureFlagState(featureFlagEntry)
        // Then
        result isEqualTo expected
    }

    @Test
    fun `Test featureFlags should return multiple flags from the dao when debug menu is enabled`() {
        // Given
        val featureFlagEntry1 = FeatureFlagEntry.ALLIANZ_TRIP_INSURANCE
        val featureFlagEntry2 = FeatureFlagEntry.BRANCH_DEEP_LINK
        val featureFlagModel1 = FeatureFlagModel(
                flagName = featureFlagEntry1.flagName,
                flagBoolean = true,
                flagValue = "true",
                localValue = "true",
                remoteSource = FlagRemoteSource.Artifactory,
                remoteRawValue = "true"
        )
        val featureFlagModel2 = FeatureFlagModel(
                flagName = featureFlagEntry2.flagName,
                flagBoolean = true,
                flagValue = "true",
                localValue = "true",
                remoteSource = FlagRemoteSource.Artifactory,
                remoteRawValue = "true"
        )
        val expected = listOf(featureFlagModel1, featureFlagModel2)
        val flow = flowOf(expected)
        every { featureFlagDao.featureFlagsFlow(any()) } returns flow
        every { debugRepository.isDebugActivityEnabled() } returns true
        val featureFlagRepository = buildFeatureFlagRepositoryObject()
        // When
        runTest {
            val result = featureFlagRepository.featureFlags(listOf(featureFlagEntry1, featureFlagEntry2)).first()
            result isEqualTo expected
        }
    }

    @Test
    fun `Test featureFlags should return an empty list when debug menu is disabled`() {
        // Given
        val featureFlagEntry1 = FeatureFlagEntry.ALLIANZ_TRIP_INSURANCE
        val featureFlagModel1 = FeatureFlagModel(
                flagName = featureFlagEntry1.flagName,
                flagBoolean = true,
                flagValue = "true",
                localValue = "true",
                remoteSource = FlagRemoteSource.Artifactory,
                remoteRawValue = "true"
        )
        val expected = emptyList<FeatureFlagModel>()
        val flow = flowOf(listOf(featureFlagModel1))
        every { featureFlagDao.featureFlagsFlow(any()) } returns flow
        every { debugRepository.isDebugActivityEnabled() } returns false
        val featureFlagRepository = buildFeatureFlagRepositoryObject()
        // When
        runTest {
            val result = featureFlagRepository.featureFlags(listOf(featureFlagEntry1)).first()
            result isEqualTo expected
        }
    }

    @Test
    fun `Test forceRefreshAllFeatureFlags when debug menu is enabled`() {
        // Given
        val featureFlagEntry = FeatureFlagEntry.ALLIANZ_TRIP_INSURANCE
        val daoFeatureFlagModel = FeatureFlagModel(
                flagName = featureFlagEntry.flagName,
                flagBoolean = true,
                flagValue = "true",
                localValue = "true",
                remoteSource = FlagRemoteSource.Artifactory,
                remoteRawValue = "true"
        )
        // Create a flow that emits the FeatureFlagModel from Room DB
        val roomFlow = MutableStateFlow(listOf(daoFeatureFlagModel))
        // Create a list of FeatureFlagModel that is expected to be returned from the builder
        val expectedFeatureFlagModelList = listOf(daoFeatureFlagModel.copy(flagBoolean = false))
        // Mock the calls to the DAO and the builder
        every { featureFlagDao.featureFlagsFlow(any()) } returns roomFlow
        coEvery { featureFlagBuilder.build(any()) } returns Either.Success(expectedFeatureFlagModelList)
        // Mock the calls to the DAO for insert
        coEvery { featureFlagDao.insert(expectedFeatureFlagModelList) } answers {
            // Update the modelUpdateTime to the current time
            expectedFeatureFlagModelList[0].modelUpdateTime = ModelUpdateTime(System.currentTimeMillis())
            // Emit the expectedFeatureFlagModelList to the roomFlow
            testScope.launch {
                roomFlow.emit(expectedFeatureFlagModelList)
            }
        }
        every { debugRepository.isDebugActivityEnabled() } returns true
        every {
            featureFlagDao.featureFlagFlow(FeatureFlagEntry.MRT_CN_CLIENT_ID_ENABLED.flagName)
        } returns flowOf(
                FeatureFlagModel(
                        flagName = FeatureFlagEntry.MRT_CN_CLIENT_ID_ENABLED.flagName,
                        flagBoolean = true,
                        flagValue = FLAG_ON,
                        localValue = FLAG_ON,
                        remoteSource = FlagRemoteSource.Artifactory,
                        remoteRawValue = FLAG_ON
                )
        )
        // Create the FeatureFlagRepository object
        val featureFlagRepository = buildFeatureFlagRepositoryObject {
            MRTModelStateManager(mockk(relaxed = true), testScope)
        }
        // When
        runTest {
            val data = featureFlagRepository.forceRefreshAllFeatureFlags()
            // Then check if the data is of type LoadingState.Success and the value is the expectedFeatureFlagModelList
            data isEqualTo LoadingState.Success(expectedFeatureFlagModelList)
            // Verify that the DAO was called to get the feature flags
            coVerify {
                featureFlagDao.deleteUnsupportedFeatureFlags(any())
                featureFlagDao.insert(expectedFeatureFlagModelList)
            }
            verify { authManager.updateBasicToken(useCnClientId = true, force = true) }
        }
    }

    @Test
    fun `Test forceRefreshAllFeatureFlags when debug menu is disabled`() {
        // Given
        val featureFlagEntry = FeatureFlagEntry.ALLIANZ_TRIP_INSURANCE
        val daoFeatureFlagModel = FeatureFlagModel(
                flagName = featureFlagEntry.flagName,
                flagBoolean = true,
                flagValue = "true",
                localValue = "true",
                remoteSource = FlagRemoteSource.Artifactory,
                remoteRawValue = "true"
        )
        // Create a flow that emits the FeatureFlagModel from Room DB
        val roomFlow = MutableStateFlow(listOf(daoFeatureFlagModel))
        // Create a list of FeatureFlagModel that is expected to be returned from the builder
        val expectedFeatureFlagModelList = listOf(daoFeatureFlagModel.copy(flagBoolean = false))
        // Mock the calls to the DAO and the builder
        every { featureFlagDao.featureFlagsFlow(any()) } returns roomFlow
        coEvery { featureFlagBuilder.build(any()) } returns Either.Success(expectedFeatureFlagModelList)
        // Mock the calls to the DAO for insert
        coEvery { featureFlagDao.insert(expectedFeatureFlagModelList) } answers {
            // Update the modelUpdateTime to the current time
            expectedFeatureFlagModelList[0].modelUpdateTime = ModelUpdateTime(System.currentTimeMillis())
            // Emit the expectedFeatureFlagModelList to the roomFlow
            testScope.launch {
                roomFlow.emit(expectedFeatureFlagModelList)
            }
        }
        every { debugRepository.isDebugActivityEnabled() } returns false
        // Create the FeatureFlagRepository object
        val featureFlagRepository = buildFeatureFlagRepositoryObject {
            MRTModelStateManager(mockk(relaxed = true), testScope)
        }
        // When
        runTest {
            val data = featureFlagRepository.forceRefreshAllFeatureFlags()
            // Then check if the data is of type LoadingState.Success and the value is the expectedFeatureFlagModelList
            data isInstanceOf LoadingState.Error::class.java
            // Verify that the DAO was called to get the feature flags
            coVerify(exactly = 0) {
                featureFlagDao.deleteUnsupportedFeatureFlags(any())
                featureFlagDao.insert(expectedFeatureFlagModelList)
            }
            verify(exactly = 0) { authManager.updateBasicToken(any(), any()) }
        }
    }

    @Test
    fun `Test updateFeatureFlag`() {
        // Given
        val featureFlagEntry = FeatureFlagEntry.ALLIANZ_TRIP_INSURANCE
        val featureFlagModelUpdate = FeatureFlagModelUpdate(flagName = featureFlagEntry.flagName, localValue = "false")
        coEvery { featureFlagDao.updateFeatureFlagModel(any()) } returns 1
        val featureFlagRepository = buildFeatureFlagRepositoryObject()
        // When
        runTest {
            featureFlagRepository.updateFeatureFlag(featureFlagModelUpdate) isEqualTo 1
            coVerify {
                featureFlagDao.updateFeatureFlagModel(featureFlagModelUpdate)
            }
        }
    }

    @Test
    fun `Test insertOrUpdateFeatureFlag when feature flag doesn't exist in DAO`() {
        coEvery { featureFlagDao.featureFlag(any()) } returns null
        coEvery { featureFlagDao.insertAndReturnId(any()) } returns 1
        val featureFlagRepository = buildFeatureFlagRepositoryObject()
        // When
        runTest {
            featureFlagRepository.insertOrUpdateFeatureFlag(flagName = "featureFlagName", localValue = "false") isEqualTo 1
            coVerify {
                featureFlagDao.featureFlag(any())
                featureFlagDao.insertAndReturnId(any())
            }
        }
    }

    @Test
    fun `Test insertOrUpdateFeatureFlag when feature flag exists in DAO`() {
        val featureFlagModel = FeatureFlagModel(
            flagName = "featureFlagName",
                flagBoolean = true,
                flagValue = "true",
                localValue = "true",
                remoteSource = FlagRemoteSource.Artifactory,
                remoteRawValue = "true"
        )
        coEvery { featureFlagDao.featureFlag(any()) } returns featureFlagModel
        coEvery { featureFlagDao.updateFeatureFlagModel(any()) } returns 1
        val featureFlagRepository = buildFeatureFlagRepositoryObject()
        // When
        runTest {
            featureFlagRepository.insertOrUpdateFeatureFlag(flagName = "featureFlagName", localValue = "false") isEqualTo 1
            coVerify {
                featureFlagDao.featureFlag(any())
                featureFlagDao.updateFeatureFlagModel(any())
            }
        }
    }

    @Test
    fun `Test refreshAllFeatureFlags()`() {
        // Given
        val featureFlagEntry = FeatureFlagEntry.ALLIANZ_TRIP_INSURANCE
        val daoFeatureFlagModel = FeatureFlagModel(
                flagName = featureFlagEntry.flagName,
                flagBoolean = true,
                flagValue = "true",
                localValue = "true",
                remoteSource = FlagRemoteSource.Artifactory,
                remoteRawValue = "true"
        )
        // Create a flow that emits the FeatureFlagModel from Room DB
        val roomFlow = MutableStateFlow(listOf(daoFeatureFlagModel))
        // Create a list of FeatureFlagModel that is expected to be returned from the builder
        val expectedFeatureFlagModelList = listOf(daoFeatureFlagModel.copy(flagBoolean = false))
        // Mock the calls to the DAO and the builder
        every { featureFlagDao.featureFlagsFlow(any()) } returns roomFlow
        coEvery { featureFlagBuilder.build(any()) } returns Either.Success(expectedFeatureFlagModelList)
        // Mock the calls to the DAO for insert
        coEvery { featureFlagDao.insert(expectedFeatureFlagModelList) } answers {
            // Update the modelUpdateTime to the current time
            expectedFeatureFlagModelList[0].modelUpdateTime = ModelUpdateTime(System.currentTimeMillis())
            // Emit the expectedFeatureFlagModelList to the roomFlow
            testScope.launch {
                roomFlow.emit(expectedFeatureFlagModelList)
            }
        }
        every {
            featureFlagDao.featureFlagFlow(FeatureFlagEntry.MRT_CN_CLIENT_ID_ENABLED.flagName)
        } returns flowOf(
                FeatureFlagModel(
                        flagName = FeatureFlagEntry.MRT_CN_CLIENT_ID_ENABLED.flagName,
                        flagBoolean = true,
                        flagValue = FLAG_ON,
                        localValue = FLAG_ON,
                        remoteSource = FlagRemoteSource.Artifactory,
                        remoteRawValue = FLAG_ON
                )
        )
        // Create the FeatureFlagRepository object
        val featureFlagRepository = buildFeatureFlagRepositoryObject {
            MRTModelStateManager(mockk(relaxed = true), testScope)
        }
        // When
        runTest {
            val data = featureFlagRepository.refreshAllFeatureFlags()
            // Then check if the data is of type LoadingState.Success and the value is the expectedFeatureFlagModelList
            data isEqualTo LoadingState.Success(expectedFeatureFlagModelList)
            // Verify that the DAO was called to get the feature flags
            coVerify {
                featureFlagDao.deleteUnsupportedFeatureFlags(any())
                featureFlagDao.insert(expectedFeatureFlagModelList)
            }
        }
    }

    @Test
    fun `refreshAllFeatureFlags updates basic token from cn client id flag`() {
        val cnClientIdFlag = FeatureFlagModel(
                flagName = FeatureFlagEntry.MRT_CN_CLIENT_ID_ENABLED.flagName,
                flagBoolean = true,
                flagValue = FLAG_ON,
                localValue = FLAG_ON,
                remoteSource = FlagRemoteSource.Artifactory,
                remoteRawValue = FLAG_ON
        )
        val featureFlagEntry = FeatureFlagEntry.ALLIANZ_TRIP_INSURANCE
        val daoFeatureFlagModel = FeatureFlagModel(
                flagName = featureFlagEntry.flagName,
                flagBoolean = true,
                flagValue = "true",
                localValue = "true",
                remoteSource = FlagRemoteSource.Artifactory,
                remoteRawValue = "true"
        )
        val roomFlow = MutableStateFlow(listOf(daoFeatureFlagModel))
        val expectedFeatureFlagModelList = listOf(daoFeatureFlagModel.copy(flagBoolean = false))
        every { featureFlagDao.featureFlagsFlow(any()) } returns roomFlow
        every {
            featureFlagDao.featureFlagFlow(FeatureFlagEntry.MRT_CN_CLIENT_ID_ENABLED.flagName)
        } returns flowOf(cnClientIdFlag)
        coEvery { featureFlagBuilder.build(any()) } returns Either.Success(expectedFeatureFlagModelList)
        coEvery { featureFlagDao.insert(expectedFeatureFlagModelList) } answers {
            expectedFeatureFlagModelList[0].modelUpdateTime = ModelUpdateTime(System.currentTimeMillis())
            testScope.launch {
                roomFlow.emit(expectedFeatureFlagModelList)
            }
        }
        val featureFlagRepository = buildFeatureFlagRepositoryObject {
            MRTModelStateManager(mockk(relaxed = true), testScope)
        }
        runTest {
            featureFlagRepository.refreshAllFeatureFlags()
            verify { authManager.updateBasicToken(useCnClientId = true, force = false) }
        }
    }
}
