package com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador.repository

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidSaveAmbassadorServicePreferencesMutation
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.daos.ambassador.AmbassadorConciergeAgentDao
import com.marriott.mrt.v10.core.persistence.daos.ambassador.AmbassadorExperienceDao
import com.marriott.mrt.v10.core.persistence.daos.ambassador.AmbassadorPersonalInfoLookupDao
import com.marriott.mrt.v10.core.persistence.daos.ambassador.AmbassadorPersonalInfoPreferencesDao
import com.marriott.mrt.v10.core.persistence.daos.ambassador.AmbassadorServiceDao
import com.marriott.mrt.v10.core.persistence.daos.ambassador.AmbassadorServiceLookupsDao
import com.marriott.mrt.v10.core.persistence.daos.ambassador.AmbassadorUserSelectedExperienceDao
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorConciergeAgentModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorExperienceModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorPersonalInfoLookUpsModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorPersonalInfoModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorServiceLookUpsModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorServiceModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorUserSelectedExperience
import com.marriott.mrt.v10.core.repositories.MRTModelStateManager
import com.marriott.mrt.v10.core.repositories.ambassador.AmbassadorPreferenceBuilder
import com.marriott.mrt.v10.core.repositories.ambassador.AmbassadorPreferencesRepository
import com.marriott.mrt.v10.core.repositories.ambassador.GQLUpdateAmbassadorPersonalInfoBuilder
import com.marriott.mrt.v10.core.repositories.updateRemote
import com.marriott.mrt.v10.core.util.filterTerminalValues
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.coVerifyAll
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Test

class AmbassadorPreferencesRepositoryTest : MarriottBaseTest() {
    private val ambassadorServiceDao: AmbassadorServiceDao = mockk(relaxed = true)
    private val ambassadorServiceLookUpsDao: AmbassadorServiceLookupsDao = mockk(relaxed = true)
    private val ambassadorPreferenceBuilder: AmbassadorPreferenceBuilder = mockk(relaxed = true)
    private val personalInfoPreferencesDao: AmbassadorPersonalInfoPreferencesDao =
            mockk(relaxed = true)
    private val agentDao: AmbassadorConciergeAgentDao = mockk(relaxed = true)
    private val personalInfoLookupDao: AmbassadorPersonalInfoLookupDao = mockk(relaxed = true)
    private val ambassadorExperienceLookUpDao: AmbassadorExperienceDao = mockk(relaxed = true)
    private val ambassadorExperienceDao: AmbassadorUserSelectedExperienceDao = mockk(relaxed = true)
    private val gqlUpdateAmbassadorPersonalInfoBuilder: GQLUpdateAmbassadorPersonalInfoBuilder =
            mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)
    private val mrtModelStateManager: MRTModelStateManager = mockk(relaxed = true)

    private fun setupRepository() = AmbassadorPreferencesRepository(
            ambassadorServiceDao,
            ambassadorServiceLookUpsDao,
            ambassadorPreferenceBuilder,
            personalInfoPreferencesDao,
            agentDao,
            personalInfoLookupDao,
            ambassadorExperienceLookUpDao,
            ambassadorExperienceDao,
            gqlUpdateAmbassadorPersonalInfoBuilder,
            authManager,
            mrtModelStateManager
    )

    @Test
    fun `GIVEN user is Ambassador AND AmbassadorPersonalInfoLookUpsModel is NOT cached WHEN personalInfoLookups is executed THEN return a successful AmbassadorPersonalInfoLookUpsModel model from builder`() {
        val modelLambdaCapture = slot<() -> Flow<AmbassadorPersonalInfoLookUpsModel>>()
        val modelBuilderLambdaCapture =
                slot<
                        suspend (
                                AmbassadorPersonalInfoLookUpsModel?
                        ) -> Either<AmbassadorPersonalInfoLookUpsModel, ApiError>
                        >()
        val persistLambdaCapture = slot<suspend (AmbassadorPersonalInfoLookUpsModel) -> Unit>()

        val expected = setupAmbassadorPersonalInfoLookUpsModel()
        val repository = setupRepository()

        runTest {
            repository.personalInfoLookups

            coVerify {
                mrtModelStateManager.mrtModelState(
                        model = capture(modelLambdaCapture),
                        modelBuilder = capture(modelBuilderLambdaCapture),
                        persist = capture(persistLambdaCapture),
                        cacheKey = any<String>()
                )
            }

            //Then
            modelLambdaCapture.captured.invoke().firstOrNull() isEqualTo null
            modelBuilderLambdaCapture.captured.invoke(null) isEqualTo Either.Success(
                    expected
            )
            persistLambdaCapture.captured.invoke(expected) isEqualTo Unit
        }
    }

    @Test
    fun `GIVEN user is Ambassador AND AmbassadorPersonalInfoLookUpsModel is cached WHEN personalInfoLookups is executed THEN return a successful AmbassadorPersonalInfoLookUpsModel model from Room`() {
        val modelLambdaCapture = slot<() -> Flow<AmbassadorPersonalInfoLookUpsModel>>()
        val modelBuilderLambdaCapture =
                slot<
                        suspend (
                                AmbassadorPersonalInfoLookUpsModel?
                        ) -> Either<AmbassadorPersonalInfoLookUpsModel, ApiError>
                        >()
        val persistLambdaCapture = slot<suspend (AmbassadorPersonalInfoLookUpsModel) -> Unit>()

        val expected = setupAmbassadorPersonalInfoLookUpsModel(cached = true)
        val repository = setupRepository()

        runTest {
            //when
            repository.personalInfoLookups

            //Then
            coVerify {
                mrtModelStateManager.mrtModelState(
                        model = capture(modelLambdaCapture),
                        modelBuilder = capture(modelBuilderLambdaCapture),
                        persist = capture(persistLambdaCapture),
                        cacheKey = any<String>()
                )
            }

            modelLambdaCapture.captured.invoke().firstOrNull() isEqualTo expected

            coVerify(exactly = 0) {
                modelBuilderLambdaCapture.captured.invoke(null)
                persistLambdaCapture.captured.invoke(expected)
            }
        }
    }

    @Test
    fun `GIVEN user is Ambassador AND AmbassadorConciergeAgentModel is NOT cached WHEN getAgentInfo is executed THEN return a successful AmbassadorConciergeAgentModel model from builder`() {
        val modelLambdaCapture = slot<(String) -> Flow<AmbassadorConciergeAgentModel>>()
        val modelBuilderLambdaCapture =
                slot<
                        suspend (
                                AmbassadorConciergeAgentModel?,
                                String
                        ) -> Either<AmbassadorConciergeAgentModel, ApiError>
                        >()
        val persistLambdaCapture = slot<suspend (AmbassadorConciergeAgentModel) -> Unit>()

        val expected = setupAmbassadorConciergeAgentModel()
        val repository = setupRepository()

        runTest {
            repository.getAgentInfo()

            coVerify {
                mrtModelStateManager.mrtCustomerModelState(
                        model = capture(modelLambdaCapture),
                        modelBuilder = capture(modelBuilderLambdaCapture),
                        persist = capture(persistLambdaCapture),
                        cacheKey = any<String>()
                )
            }

            //Then
            modelLambdaCapture.captured.invoke("customerId").firstOrNull() isEqualTo null
            modelBuilderLambdaCapture.captured.invoke(null, "customerId") isEqualTo Either.Success(
                    expected
            )
            persistLambdaCapture.captured.invoke(expected) isEqualTo Unit
        }
    }

    @Test
    fun `GIVEN user is Ambassador AND AmbassadorConciergeAgentModel is cached WHEN getAgentInfo is executed THEN return a successful AmbassadorConciergeAgentModel model from Room`() {
        val modelLambdaCapture = slot<(String) -> Flow<AmbassadorConciergeAgentModel>>()
        val modelBuilderLambdaCapture =
                slot<
                        suspend (
                                AmbassadorConciergeAgentModel?,
                                String
                        ) -> Either<AmbassadorConciergeAgentModel, ApiError>
                        >()
        val persistLambdaCapture = slot<suspend (AmbassadorConciergeAgentModel) -> Unit>()

        val expected = setupAmbassadorConciergeAgentModel(cached = true)
        val repository = setupRepository()

        runTest {
            //when
            repository.getAgentInfo()

            //Then
            coVerify {
                mrtModelStateManager.mrtCustomerModelState(
                        model = capture(modelLambdaCapture),
                        modelBuilder = capture(modelBuilderLambdaCapture),
                        persist = capture(persistLambdaCapture),
                        cacheKey = any<String>()
                )
            }

            modelLambdaCapture.captured.invoke("customerId").firstOrNull() isEqualTo expected

            coVerify(exactly = 0) {
                modelBuilderLambdaCapture.captured.invoke(null, "")
                persistLambdaCapture.captured.invoke(expected)
            }
        }
    }

    @Test
    fun `GIVEN user is Ambassador AND AmbassadorPersonalInfoModel is NOT cached WHEN personalInfoPreference is executed THEN return a successful AmbassadorPersonalInfoModel model from builder`() {
        val modelLambdaCapture = slot<(String) -> Flow<AmbassadorPersonalInfoModel>>()
        val modelBuilderLambdaCapture =
                slot<suspend (AmbassadorPersonalInfoModel?, String) -> Either<AmbassadorPersonalInfoModel, ApiError>>()
        val persistLambdaCapture = slot<suspend (AmbassadorPersonalInfoModel) -> Unit>()

        val expected = setupAmbassadorPersonalInfoModel()
        val repository = setupRepository()

        runTest {
            repository.personalInfoPreference

            coVerify {
                mrtModelStateManager.mrtCustomerModelState(
                        model = capture(modelLambdaCapture),
                        modelBuilder = capture(modelBuilderLambdaCapture),
                        persist = capture(persistLambdaCapture),
                        cacheKey = any<String>()
                )
            }

            //Then
            modelLambdaCapture.captured.invoke("customerId").firstOrNull() isEqualTo null
            modelBuilderLambdaCapture.captured.invoke(null, "customerId") isEqualTo Either.Success(
                    expected
            )
            persistLambdaCapture.captured.invoke(expected) isEqualTo Unit
        }
    }

    @Test
    fun `GIVEN user is Ambassador AND AmbassadorPersonalInfoModel is cached WHEN personalInfoPreference is executed THEN return a successful AmbassadorPersonalInfoModel model from Room`() {
        val modelLambdaCapture = slot<(String) -> Flow<AmbassadorPersonalInfoModel>>()
        val modelBuilderLambdaCapture =
                slot<suspend (AmbassadorPersonalInfoModel?, String) -> Either<AmbassadorPersonalInfoModel, ApiError>>()
        val persistLambdaCapture = slot<suspend (AmbassadorPersonalInfoModel) -> Unit>()

        val expected = setupAmbassadorPersonalInfoModel(cached = true)
        val repository = setupRepository()

        runTest {
            //when
            repository.personalInfoPreference

            //Then
            coVerify {
                mrtModelStateManager.mrtCustomerModelState(
                        model = capture(modelLambdaCapture),
                        modelBuilder = capture(modelBuilderLambdaCapture),
                        persist = capture(persistLambdaCapture),
                        cacheKey = any<String>()
                )
            }

            modelLambdaCapture.captured.invoke("customerId").firstOrNull() isEqualTo expected

            coVerify(exactly = 0) {
                modelBuilderLambdaCapture.captured.invoke(null, "")
                persistLambdaCapture.captured.invoke(expected)
            }
        }
    }

    @Test
    fun `GIVEN user is Ambassador AND AmbassadorServiceModel is NOT cached WHEN ambassadorServicesPreferences is executed THEN return a successful AmbassadorServiceModel model from builder`() {
        val modelLambdaCapture = slot<(String) -> Flow<AmbassadorServiceModel>>()
        val modelBuilderLambdaCapture =
                slot<suspend (AmbassadorServiceModel?, String) -> Either<AmbassadorServiceModel, ApiError>>()
        val persistLambdaCapture = slot<suspend (AmbassadorServiceModel) -> Unit>()

        val expected = setupAmbassadorServiceModel()
        val repository = setupRepository()

        runTest {
            repository.ambassadorServicesPreferences

            coVerify {
                mrtModelStateManager.mrtCustomerModelState(
                        model = capture(modelLambdaCapture),
                        modelBuilder = capture(modelBuilderLambdaCapture),
                        persist = capture(persistLambdaCapture),
                        cacheKey = any<String>()
                )
            }

            //Then
            modelLambdaCapture.captured.invoke("customerId").firstOrNull() isEqualTo null
            modelBuilderLambdaCapture.captured.invoke(null, "customerId") isEqualTo Either.Success(
                    expected
            )
            persistLambdaCapture.captured.invoke(expected) isEqualTo Unit
        }
    }

    @Test
    fun `GIVEN user is Ambassador AND AmbassadorServiceModel is cached WHEN ambassadorServicesPreferences is executed THEN return a successful AmbassadorServiceModel model from Room`() {
        val modelLambdaCapture = slot<(String) -> Flow<AmbassadorServiceModel>>()
        val modelBuilderLambdaCapture =
                slot<suspend (AmbassadorServiceModel?, String) -> Either<AmbassadorServiceModel, ApiError>>()
        val persistLambdaCapture = slot<suspend (AmbassadorServiceModel) -> Unit>()

        val expected = setupAmbassadorServiceModel(cached = true)
        val repository = setupRepository()

        runTest {
            //when
            repository.ambassadorServicesPreferences

            //Then
            coVerify {
                mrtModelStateManager.mrtCustomerModelState(
                        model = capture(modelLambdaCapture),
                        modelBuilder = capture(modelBuilderLambdaCapture),
                        persist = capture(persistLambdaCapture),
                        cacheKey = any<String>()
                )
            }

            modelLambdaCapture.captured.invoke("customerId").firstOrNull() isEqualTo expected

            coVerify(exactly = 0) {
                modelBuilderLambdaCapture.captured.invoke(null, "")
                persistLambdaCapture.captured.invoke(expected)
            }
        }
    }

    @Test
    fun `GIVEN user is Ambassador AND AmbassadorServiceLookUpsModel is NOT cached WHEN ambassadorServiceLookUps is executed THEN return a successful AmbassadorServiceLookUpsModel model from builder`() {
        val modelLambdaCapture = slot<() -> Flow<AmbassadorServiceLookUpsModel>>()
        val modelBuilderLambdaCapture =
                slot<suspend (AmbassadorServiceLookUpsModel?) -> Either<AmbassadorServiceLookUpsModel, ApiError>>()
        val persistLambdaCapture = slot<suspend (AmbassadorServiceLookUpsModel) -> Unit>()

        val expected = setupAmbassadorServiceLookUpsModel()
        val repository = setupRepository()

        runTest {
            repository.ambassadorServiceLookUps

            coVerify {
                mrtModelStateManager.mrtModelState(
                        model = capture(modelLambdaCapture),
                        modelBuilder = capture(modelBuilderLambdaCapture),
                        persist = capture(persistLambdaCapture),
                        cacheKey = any<String>()
                )
            }

            //Then
            modelLambdaCapture.captured.invoke().firstOrNull() isEqualTo null
            modelBuilderLambdaCapture.captured.invoke(null) isEqualTo Either.Success(
                    expected
            )
            persistLambdaCapture.captured.invoke(expected) isEqualTo Unit
        }
    }

    @Test
    fun `GIVEN user is Ambassador AND AmbassadorServiceLookUpsModel is cached WHEN ambassadorServiceLookUps is executed THEN return a successful AmbassadorServiceLookUpsModel model from Room`() {
        val modelLambdaCapture = slot<() -> Flow<AmbassadorServiceLookUpsModel>>()
        val modelBuilderLambdaCapture =
                slot<suspend (AmbassadorServiceLookUpsModel?) -> Either<AmbassadorServiceLookUpsModel, ApiError>>()
        val persistLambdaCapture = slot<suspend (AmbassadorServiceLookUpsModel) -> Unit>()

        val expected = setupAmbassadorServiceLookUpsModel(cached = true)
        val repository = setupRepository()

        runTest {
            repository.ambassadorServiceLookUps

            coVerify {
                mrtModelStateManager.mrtModelState(
                        model = capture(modelLambdaCapture),
                        modelBuilder = capture(modelBuilderLambdaCapture),
                        persist = capture(persistLambdaCapture),
                        cacheKey = any<String>()
                )
            }

            //Then
            modelLambdaCapture.captured.invoke().firstOrNull() isEqualTo expected

            coVerify(exactly = 0) {
                modelBuilderLambdaCapture.captured.invoke(null)
                persistLambdaCapture.captured.invoke(expected)
            }
        }
    }

    @Test
    fun `GIVEN user is Ambassador AND AmbassadorExperienceModel is NOT cached WHEN getExperiencesLookUp is executed THEN return a successful AmbassadorExperienceModel model from builder`() {
        val sortLambdaCapture =
                slot<(List<AmbassadorExperienceModel>) -> List<AmbassadorExperienceModel>>()
        val modelLambdaCapture = slot<() -> Flow<List<AmbassadorExperienceModel>>>()
        val modelBuilderLambdaCapture =
                slot<suspend (List<AmbassadorExperienceModel>?) -> Either<List<AmbassadorExperienceModel>, ApiError>>()
        val persistLambdaCapture = slot<suspend (List<AmbassadorExperienceModel>) -> Unit>()

        val expected = setupAmbassadorExperienceModel()
        val repository = setupRepository()

        runTest {
            repository.getExperiencesLookUp
            coVerify {
                mrtModelStateManager.mrtModelStateList(
                        capture(sortLambdaCapture),
                        capture(modelLambdaCapture),
                        capture(modelBuilderLambdaCapture),
                        capture(persistLambdaCapture),
                        any<String>()
                )
            }
            //Then
            modelLambdaCapture.captured.invoke().firstOrNull() isEqualTo null
            modelBuilderLambdaCapture.captured.invoke(null) isEqualTo Either.Success(
                    expected
            )
            persistLambdaCapture.captured.invoke(expected) isEqualTo Unit
        }
    }

    @Test
    fun `GIVEN user is Ambassador AND AmbassadorExperienceModel is cached WHEN getExperiencesLookUp is executed THEN return a successful AmbassadorExperienceModel model from builder`() {
        val sortLambdaCapture =
                slot<(List<AmbassadorExperienceModel>) -> List<AmbassadorExperienceModel>>()
        val modelLambdaCapture = slot<() -> Flow<List<AmbassadorExperienceModel>>>()
        val modelBuilderLambdaCapture =
                slot<suspend (List<AmbassadorExperienceModel>?) -> Either<List<AmbassadorExperienceModel>, ApiError>>()
        val persistLambdaCapture = slot<suspend (List<AmbassadorExperienceModel>) -> Unit>()

        val expected = setupAmbassadorExperienceModel(cached = true)
        val repository = setupRepository()

        runTest {
            repository.getExperiencesLookUp
            coVerify {
                mrtModelStateManager.mrtModelStateList(
                        capture(sortLambdaCapture),
                        capture(modelLambdaCapture),
                        capture(modelBuilderLambdaCapture),
                        capture(persistLambdaCapture),
                        any<String>()
                )
            }
            //Then
            modelLambdaCapture.captured.invoke().firstOrNull() isEqualTo expected
            sortLambdaCapture.captured.invoke(expected) isEqualTo expected

            coVerify(exactly = 0) {
                modelBuilderLambdaCapture.captured.invoke(null)
                persistLambdaCapture.captured.invoke(expected)
            }
        }
    }

    @Test
    fun `GIVEN AmbassadorServiceModel WHEN updateAmbassadorServicePreferences called THEN verify LoadingState`() {
        val ambassadorServiceModel = DataDefaults.defaultData<AmbassadorServiceModel>()
        val preferencesReturn =
                DataDefaults.defaultData<AndroidSaveAmbassadorServicePreferencesMutation.SaveAmbassadorPreferences>()
        val preferences = DataDefaults.defaultData<AmbassadorServiceModel>()
        coEvery {
            ambassadorPreferenceBuilder.saveAmbassadorServicePreferences(ambassadorServiceModel)
        } returns Either.Success(preferencesReturn)

        coEvery {
            ambassadorServiceDao.insert(preferences)
        } returns Unit

        val repository = setupRepository()
        runTest {
            //when
            repository.updateAmbassadorServicePreferences(ambassadorServiceModel)
            //then

            val returnedValue = updateRemote(
                    updateRemote = {
                        Either.Success(
                                preferences
                        )
                    },
                    updateLocal = {}
            ).filterTerminalValues().firstOrNull()
            assert(returnedValue is LoadingState.Success)
        }
    }

    @Test
    fun `GIVEN AmbassadorUserSelectedExperience WHEN updateAmbassadorExperiencePreferences called THEN verify LoadingState`() {
        val ambassadorUserSelectedExperienceList = DataDefaults.defaultDataList<AmbassadorUserSelectedExperience>(2)
        coEvery {
            ambassadorPreferenceBuilder.saveAmbassadorExperiencePreferences("customerId", ambassadorUserSelectedExperienceList)
        } returns Either.Success(Unit)

        coEvery {
            ambassadorExperienceDao.insert(ambassadorUserSelectedExperienceList)
        } returns Unit

        val repository = setupRepository()
        runTest {
            //when
            repository.updateAmbassadorExperiencePreferences(ambassadorUserSelectedExperienceList)
            //then

            val returnedValue = updateRemote(
                    updateRemote = {
                        Either.Success(
                                Unit
                        )
                    },
                    updateLocal = {}
            ).filterTerminalValues().firstOrNull()
            assert(returnedValue is LoadingState.Success)
        }
    }

    @Test
    fun `GIVEN AmbassadorPersonalInfoModel WHEN updateAmbassadorPersonalInfoRequest called THEN verify LoadingState`() {
        val ambassadorPersonalInfoModel = DataDefaults.defaultData<AmbassadorPersonalInfoModel>()
        coEvery {
            gqlUpdateAmbassadorPersonalInfoBuilder.submitAmbassadorPersonalInfoRequest(
                    any<List<AmbassadorPersonalInfoModel.Children>>(),
                    any<String>(),
                    any<AmbassadorPersonalInfoModel.IndustryOccupation>(),
                    any<String>(),
                    any<List<AmbassadorPersonalInfoModel.Pet>>(),
                    any<String>()
            )
        } returns Either.Success(Unit)

        coEvery {
            personalInfoPreferencesDao.insert(ambassadorPersonalInfoModel)
        } returns Unit

        val repository = setupRepository()
        runTest {
            //when
            repository.updateAmbassadorPersonalInfoRequest(ambassadorPersonalInfoModel)
            //then

            val returnedValue = updateRemote(
                    updateRemote = {
                        Either.Success(
                                Unit
                        )
                    },
                    updateLocal = {}
            ).filterTerminalValues().firstOrNull()
            assert(returnedValue is LoadingState.Success)
        }
    }

    @Test
    fun `GIVEN user is Ambassador AND AmbassadorUserSelectedExperience is NOT cached WHEN getUserSelectedExperiences is executed THEN return a successful AmbassadorUserSelectedExperience model from builder`() {
        val sortLambdaCapture =
                slot<(List<AmbassadorUserSelectedExperience>) -> List<AmbassadorUserSelectedExperience>>()
        val modelLambdaCapture = slot<(String) -> Flow<List<AmbassadorUserSelectedExperience>>>()
        val modelBuilderLambdaCapture =
                slot<
                        suspend (
                                List<AmbassadorUserSelectedExperience>?,
                                String
                        ) -> Either<List<AmbassadorUserSelectedExperience>, ApiError>
                        >()
        val persistLambdaCapture = slot<suspend (List<AmbassadorUserSelectedExperience>) -> Unit>()

        val expected = setupAmbassadorUserSelectedExperience()
        val repository = setupRepository()

        runTest {
            repository.getUserSelectedExperiences
            coVerify {
                mrtModelStateManager.mrtCustomerModelStateList(
                        capture(sortLambdaCapture),
                        capture(modelLambdaCapture),
                        capture(modelBuilderLambdaCapture),
                        capture(persistLambdaCapture),
                        any<String>()
                )
            }
            //Then
            modelLambdaCapture.captured.invoke("customerId").firstOrNull() isEqualTo null
            modelBuilderLambdaCapture.captured.invoke(null, "customerId") isEqualTo Either.Success(
                    expected
            )
            persistLambdaCapture.captured.invoke(expected) isEqualTo Unit
        }
    }

    @Test
    fun `GIVEN user is Ambassador AND AmbassadorUserSelectedExperience is cached WHEN getExperiencesLookUp is executed THEN return a successful AmbassadorUserSelectedExperience model from builder`() {
        val sortLambdaCapture =
                slot<(List<AmbassadorUserSelectedExperience>) -> List<AmbassadorUserSelectedExperience>>()
        val modelLambdaCapture = slot<(String) -> Flow<List<AmbassadorUserSelectedExperience>>>()
        val modelBuilderLambdaCapture =
                slot<
                        suspend (
                                List<AmbassadorUserSelectedExperience>?,
                                String
                        ) -> Either<List<AmbassadorUserSelectedExperience>, ApiError>
                        >()
        val persistLambdaCapture = slot<suspend (List<AmbassadorUserSelectedExperience>) -> Unit>()

        val expected = setupAmbassadorUserSelectedExperience(cached = true)
        val repository = setupRepository()

        runTest {
            //when
            repository.getUserSelectedExperiences
            //then
            coVerify {
                mrtModelStateManager.mrtCustomerModelStateList(
                        capture(sortLambdaCapture),
                        capture(modelLambdaCapture),
                        capture(modelBuilderLambdaCapture),
                        capture(persistLambdaCapture),
                        any<String>()
                )
            }
            modelLambdaCapture.captured.invoke("customerId").firstOrNull() isEqualTo expected
            sortLambdaCapture.captured.invoke(expected) isEqualTo expected

            coVerify(exactly = 0) {
                modelBuilderLambdaCapture.captured.invoke(null, "customerId")
                persistLambdaCapture.captured.invoke(expected)
            }
        }
    }

    @Test
    fun `GIVEN repository initialized WHEN clicked Sign out THEN clean all cache data`() {
        val repository = setupRepository()
        runTest {
            //when
            repository.signOut()
            //then
            coVerifyAll {
                ambassadorServiceDao.clearAll()
                ambassadorServiceLookUpsDao.clearAll()
                ambassadorExperienceLookUpDao.clearAll()
                ambassadorExperienceDao.clearAll()
                agentDao.clearAll()
                personalInfoPreferencesDao.clearAll()
                personalInfoLookupDao.clearAll()
            }
        }
    }

    private fun setupAmbassadorConciergeAgentModel(
            cached: Boolean = false,
            apiError: ApiError? = null
    ): AmbassadorConciergeAgentModel {
        val ambassadorConciergeAgentModel =
                DataDefaults.defaultData<AmbassadorConciergeAgentModel>()

        coEvery {
            agentDao.ambassadorConciergeAgentModelFlow("customerId")
        } returns if (cached) {
            flowOf(ambassadorConciergeAgentModel)
        } else {
            flowOf(null)
        }

        if (!cached) {
            coEvery {
                ambassadorPreferenceBuilder.getAgentInformation(null, "customerId")
            } returns if (apiError == null) {
                Either.Success(ambassadorConciergeAgentModel)
            } else {
                Either.Failure(apiError)
            }

            coEvery {
                agentDao.insert(ambassadorConciergeAgentModel)
            } returns Unit

        }
        return ambassadorConciergeAgentModel
    }

    private fun setupAmbassadorPersonalInfoLookUpsModel(
            cached: Boolean = false,
            apiError: ApiError? = null
    ): AmbassadorPersonalInfoLookUpsModel {
        val ambassadorPersonalInfoLookUpsModel =
                DataDefaults.defaultData<AmbassadorPersonalInfoLookUpsModel>()

        coEvery {
            personalInfoLookupDao.getAmbassadorPersonalInfoLookupsFlow(
                    "AmbassadorPersonalInfoLookUp"
            )
        } returns if (cached) {
            flowOf(ambassadorPersonalInfoLookUpsModel)
        } else {
            flowOf(null)
        }

        if (!cached) {
            coEvery {
                ambassadorPreferenceBuilder.getPersonalInfoLookUps(null)
            } returns if (apiError == null) {
                Either.Success(ambassadorPersonalInfoLookUpsModel)
            } else {
                Either.Failure(apiError)
            }

            coEvery {
                personalInfoLookupDao.insert(ambassadorPersonalInfoLookUpsModel)
            } returns Unit

        }
        return ambassadorPersonalInfoLookUpsModel
    }

    private fun setupAmbassadorPersonalInfoModel(
            cached: Boolean = false,
            apiError: ApiError? = null
    ): AmbassadorPersonalInfoModel {
        val ambassadorPersonalInfoModel = DataDefaults.defaultData<AmbassadorPersonalInfoModel>()

        coEvery {
            personalInfoPreferencesDao.ambassadorPersonalInfoPreferencesFlow("customerId")
        } returns if (cached) {
            flowOf(ambassadorPersonalInfoModel)
        } else {
            flowOf(null)
        }

        if (!cached) {
            coEvery {
                ambassadorPreferenceBuilder.getPersonalInfoPreferences(null, "customerId")
            } returns if (apiError == null) {
                Either.Success(ambassadorPersonalInfoModel)
            } else {
                Either.Failure(apiError)
            }

            coEvery {
                personalInfoPreferencesDao.insert(ambassadorPersonalInfoModel)
            } returns Unit

        }
        return ambassadorPersonalInfoModel
    }

    private fun setupAmbassadorServiceModel(
            cached: Boolean = false,
            apiError: ApiError? = null
    ): AmbassadorServiceModel {
        val ambassadorServiceModel = DataDefaults.defaultData<AmbassadorServiceModel>()

        coEvery {
            ambassadorServiceDao.ambassadorServiceFlow("customerId")
        } returns if (cached) {
            flowOf(ambassadorServiceModel)
        } else {
            flowOf(null)
        }

        if (!cached) {
            coEvery {
                ambassadorPreferenceBuilder.buildAmbassadorServicePreferences(null, "customerId")
            } returns if (apiError == null) {
                Either.Success(ambassadorServiceModel)
            } else {
                Either.Failure(apiError)
            }

            coEvery {
                ambassadorServiceDao.insert(ambassadorServiceModel)
            } returns Unit

        }
        return ambassadorServiceModel
    }

    private fun setupAmbassadorExperienceModel(
            cached: Boolean = false,
            apiError: ApiError? = null
    ): List<AmbassadorExperienceModel> {
        val ambassadorExperienceModelList =
                DataDefaults.defaultDataList<AmbassadorExperienceModel>(2)

        coEvery {
            ambassadorExperienceLookUpDao.getAmbassadorExperienceFlow()
        } returns (
                if (cached) {
                    flowOf(ambassadorExperienceModelList)
                } else {
                    flowOf(null)
                }
                ) as Flow<List<AmbassadorExperienceModel>>

        if (!cached) {
            coEvery {
                ambassadorPreferenceBuilder.getAmbassadorExperience()
            } returns
                    if (apiError == null) {
                        Either.Success(ambassadorExperienceModelList)
                    } else {
                        Either.Failure(apiError)
                    }

            coEvery {
                ambassadorExperienceLookUpDao.insert(ambassadorExperienceModelList)
            } returns Unit
        }
        return ambassadorExperienceModelList
    }

    private fun setupAmbassadorUserSelectedExperience(
            cached: Boolean = false,
            apiError: ApiError? = null
    ): List<AmbassadorUserSelectedExperience> {
        val ambassadorExperienceModelList =
                DataDefaults.defaultDataList<AmbassadorUserSelectedExperience>(2)

        coEvery {
            ambassadorExperienceDao.getAmbassadorExperienceFlow()
        } returns (
                if (cached) {
                    flowOf(ambassadorExperienceModelList)
                } else {
                    flowOf(null)
                }
                ) as Flow<List<AmbassadorUserSelectedExperience>>

        if (!cached) {
            coEvery {
                ambassadorPreferenceBuilder.getAmbassadorUserSelectedExperience("customerId")
            } returns
                    if (apiError == null) {
                        Either.Success(ambassadorExperienceModelList)
                    } else {
                        Either.Failure(apiError)
                    }

            coEvery {
                ambassadorExperienceDao.insert(ambassadorExperienceModelList)
            } returns Unit
        }
        return ambassadorExperienceModelList
    }

    private fun setupAmbassadorServiceLookUpsModel(
            cached: Boolean = false,
            apiError: ApiError? = null
    ): AmbassadorServiceLookUpsModel {
        val ambassadorServiceLookUpsModel =
                DataDefaults.defaultData<AmbassadorServiceLookUpsModel>()

        coEvery {
            ambassadorServiceLookUpsDao.getAmbassadorServiceLookupsFlow(
                    label = "AmbassadorServiceLookUp"
            )
        } returns if (cached) {
            flowOf(ambassadorServiceLookUpsModel)
        } else {
            flowOf(null)
        }

        if (!cached) {
            coEvery {
                ambassadorPreferenceBuilder.buildAmbassadorServiceLookUps()
            } returns if (apiError == null) {
                Either.Success(ambassadorServiceLookUpsModel)
            } else {
                Either.Failure(apiError)
            }

            coEvery {
                ambassadorServiceLookUpsDao.insert(ambassadorServiceLookUpsModel)
            } returns Unit

        }
        return ambassadorServiceLookUpsModel
    }

}
