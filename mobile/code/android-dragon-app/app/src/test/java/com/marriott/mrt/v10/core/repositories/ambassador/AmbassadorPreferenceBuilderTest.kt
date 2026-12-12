package com.marriott.mrt.v10.core.repositories.ambassador

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidAmbassadorConciergeQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCustomerPreferenceExperienceQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCustomerQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidGetAmbassadorPersonalInfoPreferencesLookUpsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidGetAmbassadorPreferencesQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidGetAmbassadorServicePreferencesLookUpsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidGetPersonalInfoPreferncesQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidSaveAmbassadorServicePreferencesMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateAmbassadorExperiencePreferencesMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AmbassadorPersonalInfoLookupsFragment
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AmbassadorServiceLookupsFragment
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.LookupsFragment
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.ResponseMessage
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.ResponseStatus
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.BrandCodes
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.Brands
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CustomerPreferenceAmbassadorContactMethodOptions
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CustomerPreferenceAmbassadorContactTimeOptions
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CustomerPreferenceExperienceMusicOptions
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CustomerPreferenceExperienceOtherEventsOptions
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CustomerPreferenceExperienceSportsOptions
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CustomerPreferencePersonalInfoIndustryOccupationOptions
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CustomerPreferencePersonalInfoPetTypeOptions
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.LookupType
import com.marriott.mrt.bonvoy_api.gql.ApolloError
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.defaultDataList
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.networking.graphql_services.services.AmbassadorPreferencesGQLServices
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorConciergeAgentModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorPersonalInfoLookUpsModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorPersonalInfoModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorServiceModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorUserSelectedExperience
import io.mockk.coEvery
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.kotlin.any

class AmbassadorPreferenceBuilderTest : MarriottBaseBuilderTest<AmbassadorPreferenceBuilder>() {
    private val ambassadorPreferencesGQLServices: AmbassadorPreferencesGQLServices =
            mockk(relaxed = true)

    override fun builderProvider() = AmbassadorPreferenceBuilder(ambassadorPreferencesGQLServices)

    override fun setup() {
        super.setup()
        mockkStatic(LookupType::class)
    }

    override fun tearDown() {
        unmockkAll()
        super.tearDown()
    }

    @Test
    fun `given ambassadorPreferencesService request being called when response is success then validate the success response`() {
        //given
        coEvery {
            ambassadorPreferencesGQLServices.fetchAmbassadorServicesPreferences(
                    "customerId"
            )
        } returns Either.Success(mockkAmbassadorServicePreferencesSuccessGQLData())
        setupBuilder()

        runTest {
            //when
            val ambassadorPreferencesResponse = builder.buildAmbassadorServicePreferences(
                    existingModel = defaultData<AmbassadorServiceModel>(),
                    customerId = "customerId"
            ) as? Either.Success
            //then
            assert(ambassadorPreferencesResponse?.value != null)
            ambassadorPreferencesResponse?.verifySuccess()
            ambassadorPreferencesResponse?.value?.contactMethod?.baseServiceModel?.code isEqualTo "BOTH"
            ambassadorPreferencesResponse?.value?.contactMethod?.baseServiceModel?.value isEqualTo "BOTH"
            ambassadorPreferencesResponse?.value?.contactTimes?.get(0)?.baseServiceModel?.code isEqualTo "AFT"
            ambassadorPreferencesResponse?.value?.contactTimes?.get(0)?.baseServiceModel?.value isEqualTo "AFTERNOON"
            ambassadorPreferencesResponse?.value?.contactTimes?.get(1)?.baseServiceModel?.code isEqualTo "EVE"
            ambassadorPreferencesResponse?.value?.contactTimes?.get(1)?.baseServiceModel?.value isEqualTo "EVENING"
            ambassadorPreferencesResponse?.value?.favoriteBusinessBrands?.get(0)?.baseServiceModel?.code isEqualTo BrandCodes.AK.rawValue
            ambassadorPreferencesResponse?.value?.favoriteBusinessBrands?.get(0)?.baseServiceModel?.value isEqualTo Brands.AUTOGRAPH_COLLECTION.rawValue
            ambassadorPreferencesResponse?.value?.favoriteBusinessBrands?.get(1)?.baseServiceModel?.code isEqualTo BrandCodes.AR.rawValue
            ambassadorPreferencesResponse?.value?.favoriteBusinessBrands?.get(1)?.baseServiceModel?.value isEqualTo Brands.AC_HOTELS.rawValue
            ambassadorPreferencesResponse?.value?.favoriteLeisureBrands?.get(0)?.baseServiceModel?.code isEqualTo BrandCodes.CY.rawValue
            ambassadorPreferencesResponse?.value?.favoriteLeisureBrands?.get(0)?.baseServiceModel?.value isEqualTo Brands.COURTYARD.rawValue
            ambassadorPreferencesResponse?.value?.favoriteLeisureBrands?.get(1)?.baseServiceModel?.code isEqualTo BrandCodes.XE.rawValue
            ambassadorPreferencesResponse?.value?.favoriteLeisureBrands?.get(1)?.baseServiceModel?.value isEqualTo Brands.CITY_EXPRESS.rawValue
        }

    }

    @Test
    fun `given ambassadorPreferencesService request being called when response is success with hasError then validate the success response`() {
        //given
        coEvery {
            ambassadorPreferencesGQLServices.fetchAmbassadorServicesPreferences(
                    "customerId"
            )
        } returns Either.Success(mockkAmbassadorServicePreferencesSuccessGQLData(hasError = true))
        setupBuilder()

        runTest {
            //when
            val ambassadorPreferencesResponse = builder.buildAmbassadorServicePreferences(
                    existingModel = defaultData<AmbassadorServiceModel>(),
                    customerId = "customerId"
            ) as? Either.Success
            //then
            assert(ambassadorPreferencesResponse?.value != null)
            ambassadorPreferencesResponse?.verifySuccess()
        }

    }

    @Test
    fun `given ambassadorPreferencesService request being called when response is success with null preferences then validate the success response`() {
        //given
        coEvery {
            ambassadorPreferencesGQLServices.fetchAmbassadorServicesPreferences(
                    "customerId"
            )
        } returns Either.Success(
                defaultData<GQLResponse<AndroidGetAmbassadorPreferencesQuery.Data>>().copy(
                        response = null
                )
        )
        setupBuilder()

        runTest {
            //when
            val ambassadorPreferencesResponse = builder.buildAmbassadorServicePreferences(
                    existingModel = defaultData<AmbassadorServiceModel>(),
                    customerId = "customerId"
            ) as? Either.Success
            //then
            assert(ambassadorPreferencesResponse?.value != null)
            ambassadorPreferencesResponse?.verifySuccess()
        }

    }

    @Test
    fun `given ambassadorPreferencesService request being called when response is success with preferences data as nullable then validate the success response`() {
        //given
        coEvery {
            ambassadorPreferencesGQLServices.fetchAmbassadorServicesPreferences(
                    "customerId"
            )
        } returns Either.Success(
                defaultData<GQLResponse<AndroidGetAmbassadorPreferencesQuery.Data>>().copy(
                        response = defaultData<AndroidGetAmbassadorPreferencesQuery.Data>().copy(
                                customer = defaultData<AndroidGetAmbassadorPreferencesQuery.Customer>().copy(
                                        id = "id",
                                        featuresByGroup = defaultData<AndroidGetAmbassadorPreferencesQuery.FeaturesByGroup>().copy(
                                                ambassadorPreferences = defaultData<AndroidGetAmbassadorPreferencesQuery.AmbassadorPreferences>().copy(
                                                        bestContactTimes = null,
                                                        contactMethod = null,
                                                        favoriteBusinessBrands = null,
                                                        favoriteLeisureBrands = null
                                                )
                                        )
                                )
                        )
                )
        )
        setupBuilder()

        runTest {
            //when
            val ambassadorPreferencesResponse = builder.buildAmbassadorServicePreferences(
                    existingModel = defaultData<AmbassadorServiceModel>(),
                    customerId = "customerId"
            ) as? Either.Success
            //then
            assert(ambassadorPreferencesResponse?.value != null)
            ambassadorPreferencesResponse?.verifySuccess()
        }

    }

    @Test
    fun `given ambassadorPreferencesService request being called when response is failure then validate the failure response`() {
        //given
        coEvery {
            ambassadorPreferencesGQLServices.fetchAmbassadorServicesPreferences(
                    "customerId"
            )
        } returns Either.Failure(reason = buildGQLError())
        setupBuilder()

        runTest {
            //when
            val ambassadorPreferencesResponse = builder.buildAmbassadorServicePreferences(
                    existingModel = defaultData<AmbassadorServiceModel>(),
                    customerId = "customerId"
            ) as? Either.Failure
            //then
            ambassadorPreferencesResponse?.verifyError(message = "GQL_error")
        }

    }

    @Test
    fun `given ambassadorServiceLookUps request being called when response is success then validate the success response`() {
        //given
        coEvery {
            ambassadorPreferencesGQLServices.fetchAmbassadorServiceLookUps()
        } returns Either.Success(mockkAmbassadorServiceLookUpsSuccessGQLData())
        setupBuilder()

        runTest {
            //when
            val ambassadorServiceLookupsResponse = builder.buildAmbassadorServiceLookUps() as? Either.Success
            //then
            assert(ambassadorServiceLookupsResponse?.value != null)
            ambassadorServiceLookupsResponse?.verifySuccess()
            ambassadorServiceLookupsResponse?.value?.contactTimeOptions?.get(0)?.baseLookUpsModel?.code isEqualTo "AFT"
            ambassadorServiceLookupsResponse?.value?.contactTimeOptions?.get(0)?.baseLookUpsModel?.label isEqualTo "Afternoon"
            ambassadorServiceLookupsResponse?.value?.contactTimeOptions?.get(1)?.baseLookUpsModel?.code isEqualTo "EVE"
            ambassadorServiceLookupsResponse?.value?.contactTimeOptions?.get(1)?.baseLookUpsModel?.label isEqualTo "Evening"
            ambassadorServiceLookupsResponse?.value?.contactMethodOptions?.get(0)?.baseLookUpsModel?.code isEqualTo "BOTH"
            ambassadorServiceLookupsResponse?.value?.contactMethodOptions?.get(0)?.baseLookUpsModel?.label isEqualTo "Both"
            ambassadorServiceLookupsResponse?.value?.contactMethodOptions?.get(1)?.baseLookUpsModel?.code isEqualTo "EML"
            ambassadorServiceLookupsResponse?.value?.contactMethodOptions?.get(1)?.baseLookUpsModel?.label isEqualTo "Email"
        }

    }

    @Test
    fun `given ambassadorServiceLookUps request being called when response is success with error then validate the error response`() {
        //given
        val message = "someMessage"
        val properties = null
        val tag = "someTag"
        coEvery {
            ambassadorPreferencesGQLServices.fetchAmbassadorServiceLookUps()
        } returns Either.Success(
            mockkAmbassadorServiceLookUpsSuccessGQLData(
                hasError = true,
                errors = listOf(buildApolloError())
        )
        )
        setupBuilder()

        runTest {
            //when
            val ambassadorServiceLookupsResponse = builder.buildAmbassadorServiceLookUps() as? Either.Success
            CrashReporter.logInfo(message, properties, tag)
            //then
            ambassadorServiceLookupsResponse?.verifyError(message = "GQL_error")
        }

    }

    @Test
    fun `given ambassadorServiceLookUps request being called when response is success with null error then validate the error response`() {
        //given
        val message = "someMessage"
        val properties = null
        val tag = "someTag"
        coEvery {
            ambassadorPreferencesGQLServices.fetchAmbassadorServiceLookUps()
        } returns Either.Success(
                mockkAmbassadorServiceLookUpsSuccessGQLData(
                        hasError = true,
                        errors = null
                )
        )
        setupBuilder()

        runTest {
            //when
            val ambassadorServiceLookupsResponse = builder.buildAmbassadorServiceLookUps() as? Either.Success
            CrashReporter.logInfo(message, properties, tag)
            //then
            ambassadorServiceLookupsResponse?.verifyError()
        }

    }

    @Test
    fun `given ambassadorServiceLookUps request being called when response is failure then validate the failure response`() {
        //given
        coEvery {
            ambassadorPreferencesGQLServices.fetchAmbassadorServiceLookUps()
        } returns Either.Failure(reason = buildGQLError())
        setupBuilder()

        runTest {
            //when
            val ambassadorServiceLookupsResponse =
                    builder.buildAmbassadorServiceLookUps() as? Either.Failure
            //then
            ambassadorServiceLookupsResponse?.verifyError(message = "GQL_error")
        }

    }

    @Test
    fun `given saveAmbassadorServicePreferences request being called when response is success then validate the success response`() {
        //given
        val mutationData = defaultData<AndroidSaveAmbassadorServicePreferencesMutation.Data>().copy(
                saveAmbassadorPreferences = defaultData<AndroidSaveAmbassadorServicePreferencesMutation.SaveAmbassadorPreferences>().copy(
                        status = listOf(
                                AndroidSaveAmbassadorServicePreferencesMutation.Status(
                                        __typename = "PasswordResetMutationStatus",
                                        responseStatus = ResponseStatus(
                                                code = "SUCCESS",
                                                httpStatus = 200,
                                                messages = emptyList()
                                        )
                                )
                        )
                )
        )
        coEvery {
            ambassadorPreferencesGQLServices.saveAmbassadorServicePreferences(
                    any()
            )
        } returns Either.Success(
                defaultData<GQLResponse<AndroidSaveAmbassadorServicePreferencesMutation.Data>>().copy(
                        response = mutationData
                )
        )
        setupBuilder()

        runTest {
            //when
            val saveAmbassadorServicePreferencesResponse = builder.saveAmbassadorServicePreferences(
                    defaultData<AmbassadorServiceModel>()
            ) as? Either.Success

            //then
            assert(saveAmbassadorServicePreferencesResponse?.value != null)
            saveAmbassadorServicePreferencesResponse?.verifySuccess()
        }
    }

    @Test
    fun `given saveAmbassadorServicePreferences request being called when response is success with hasError then validate the failure response`() {
        //given
        val mutationData = defaultData<AndroidSaveAmbassadorServicePreferencesMutation.Data>().copy(
                saveAmbassadorPreferences = defaultData<AndroidSaveAmbassadorServicePreferencesMutation.SaveAmbassadorPreferences>().copy(
                        status = listOf(
                                AndroidSaveAmbassadorServicePreferencesMutation.Status(
                                        __typename = "AmbassadorExperiencePreferencesStatus",
                                        responseStatus = ResponseStatus(
                                                code = "SUCCESS",
                                                httpStatus = 200,
                                                messages = listOf(
                                                        defaultData<ResponseStatus.Message>().copy(
                                                                user = defaultData<ResponseStatus.User>().copy(
                                                                        __typename = "User",
                                                                        responseMessage = defaultData<ResponseMessage>().copy(
                                                                                message = "User_GQL_Error"
                                                                        )
                                                                )
                                                        )
                                                )
                                        )
                                )
                        )
                )
        )
        coEvery {
            ambassadorPreferencesGQLServices.saveAmbassadorServicePreferences(
                    any()
            )
        } returns Either.Success(
                defaultData<GQLResponse<AndroidSaveAmbassadorServicePreferencesMutation.Data>>().copy(
                        hasError = true,
                        response = mutationData
                )
        )
        setupBuilder()

        runTest {
            //when
            val saveAmbassadorServicePreferencesResponse = builder.saveAmbassadorServicePreferences(
                    buildAmbassadorServiceModel()
            ) as? Either.Failure

            //then
            saveAmbassadorServicePreferencesResponse?.verifyError(message = "User_GQL_Error")
        }
    }

    @Test
    fun `given saveAmbassadorServicePreferences request being called when response is failure then validate the failure response`() {
        //given
        coEvery {
            ambassadorPreferencesGQLServices.saveAmbassadorServicePreferences(
                    any()
            )
        } returns Either.Failure(
                reason = buildGQLError()
        )
        setupBuilder()

        runTest {
            //when
            val saveAmbassadorServicePreferencesResponse = builder.saveAmbassadorServicePreferences(
                    defaultData<AmbassadorServiceModel>()
            ) as? Either.Failure

            //then
            saveAmbassadorServicePreferencesResponse?.verifyError(message = "GQL_error")
        }
    }

    @Test
    fun `given getAmbassadorExperience request being called when response is success then validate the success response`() {
        //given
        coEvery {
            ambassadorPreferencesGQLServices.fetchAmbassadorExperienceLookUp(
                    type = LookupType.SPORTS_LIST,
                    typeTwo = LookupType.MUSIC_OPTIONS,
                    typeThree = LookupType.OTHER_EVENTS
            )
        } returns Either.Success(mockkAmbassadorExperienceSuccessGQLData())
        setupBuilder()

        runTest {
            //when
            val ambassadorExperienceLookups = builder.getAmbassadorExperience() as? Either.Success

            //then
            assert(ambassadorExperienceLookups != null)
            ambassadorExperienceLookups?.verifySuccess()
        }
    }

    @Test
    fun `given getAmbassadorExperience request being called when response is success with hasError then validate the success response`() {
        //given
        val message = "someMessage"
        val properties = null
        val tag = "someTag"
        coEvery {
            ambassadorPreferencesGQLServices.fetchAmbassadorExperienceLookUp(
                    type = LookupType.SPORTS_LIST,
                    typeTwo = LookupType.MUSIC_OPTIONS,
                    typeThree = LookupType.OTHER_EVENTS
            )
        } returns Either.Success(
                mockkAmbassadorExperienceSuccessGQLData(
                        hasError = true, errors = listOf(buildApolloError())
                )
        )
        setupBuilder()

        runTest {
            //when
            val ambassadorExperienceLookups = builder.getAmbassadorExperience() as? Either.Failure
            CrashReporter.logInfo(message, properties, tag)

            //then
            ambassadorExperienceLookups?.verifyError(message = "GQL_error")
        }
    }

    @Test
    fun `given getAmbassadorExperience request being called when response is success with hasError with null error then validate the success response`() {
        //given
        val message = "someMessage"
        val properties = null
        val tag = "someTag"
        coEvery {
            ambassadorPreferencesGQLServices.fetchAmbassadorExperienceLookUp(
                    type = LookupType.SPORTS_LIST,
                    typeTwo = LookupType.MUSIC_OPTIONS,
                    typeThree = LookupType.OTHER_EVENTS
            )
        } returns Either.Success(
                mockkAmbassadorExperienceSuccessGQLData(hasError = true, errors = null)
        )
        setupBuilder()

        runTest {
            //when
            val ambassadorExperienceLookups = builder.getAmbassadorExperience() as? Either.Failure
            CrashReporter.logInfo(message, properties, tag)

            //then
            ambassadorExperienceLookups?.verifyError()
        }
    }

    @Test
    fun `given getAmbassadorExperience request being called when response is failure then validate the failure response`() {
        //given
        coEvery {
            ambassadorPreferencesGQLServices.fetchAmbassadorExperienceLookUp(
                    type = LookupType.SPORTS_LIST,
                    typeTwo = LookupType.MUSIC_OPTIONS,
                    typeThree = LookupType.OTHER_EVENTS
            )
        } returns Either.Failure(reason = buildGQLError())
        setupBuilder()

        runTest {
            //when
            val ambassadorExperienceLookups = builder.getAmbassadorExperience() as? Either.Failure

            //then
            ambassadorExperienceLookups?.verifyError(message = "GQL_error")
        }
    }

    @Test
    fun `given getAmbassadorUserSelectedExperience request being called when response is success then validate the success response`() {
        //given
        coEvery {
            ambassadorPreferencesGQLServices.fetchAmbassadorUserSelectedExperience(
                    customerId = "customerId"
            )
        } returns Either.Success(mockkAmbassadorUserSelectedExperienceGQLData())
        setupBuilder()

        runTest {
            //when
            val ambassadorUserSelectedExperience = builder.getAmbassadorUserSelectedExperience(
                    customerId = "customerId"
            ) as? Either.Success

            //then
            assert(ambassadorUserSelectedExperience != null)
            ambassadorUserSelectedExperience?.verifySuccess()
        }
    }

    @Test
    fun `given getAmbassadorUserSelectedExperience request being called when response is success  with hasError then validate the success response`() {
        //given
        val message = "someMessage"
        val properties = null
        val tag = "someTag"
        coEvery {
            ambassadorPreferencesGQLServices.fetchAmbassadorUserSelectedExperience(
                    customerId = "customerId"
            )
        } returns Either.Success(
            mockkAmbassadorUserSelectedExperienceGQLData(
                hasError = true,
                errors = listOf(buildApolloError())
        )
        )
        setupBuilder()

        runTest {
            //when
            val ambassadorUserSelectedExperience = builder.getAmbassadorUserSelectedExperience(
                    customerId = "customerId"
            ) as? Either.Success
            CrashReporter.logInfo(message, properties, tag)

            //then
            ambassadorUserSelectedExperience?.verifySuccess()
        }
    }

    @Test
    fun `given getAmbassadorUserSelectedExperience request being called when response is success with hasError and null error value then validate the success response`() {
        //given
        val message = "someMessage"
        val properties = null
        val tag = "someTag"
        coEvery {
            ambassadorPreferencesGQLServices.fetchAmbassadorUserSelectedExperience(
                    customerId = "customerId"
            )
        } returns Either.Success(
                mockkAmbassadorUserSelectedExperienceGQLData(
                        hasError = true,
                        errors = null
                )
        )
        setupBuilder()

        runTest {
            //when
            val ambassadorUserSelectedExperience = builder.getAmbassadorUserSelectedExperience(
                    customerId = "customerId"
            ) as? Either.Success
            CrashReporter.logInfo(message, properties, tag)

            //then
            ambassadorUserSelectedExperience?.verifySuccess()
        }
    }

    @Test
    fun `given getAmbassadorUserSelectedExperience request being called when response is failure then validate the failure response`() {
        //given
        coEvery {
            ambassadorPreferencesGQLServices.fetchAmbassadorUserSelectedExperience(
                    customerId = "customerId"
            )
        } returns Either.Failure(buildGQLError())
        setupBuilder()

        runTest {
            //when
            val ambassadorUserSelectedExperience = builder.getAmbassadorUserSelectedExperience(
                    customerId = "customerId"
            ) as? Either.Failure

            //then
            ambassadorUserSelectedExperience?.verifyError(message = "GQL_error")
        }
    }

    @Test
    fun `given saveAmbassadorExperiencePreferences request being called when response is success then validate the success response`() {
        //given
        val mutationData =
                defaultData<AndroidUpdateAmbassadorExperiencePreferencesMutation.Data>().copy(
                        saveCustomerExperiencePreferences = defaultData<AndroidUpdateAmbassadorExperiencePreferencesMutation.SaveCustomerExperiencePreferences>().copy(
                                status = listOf(
                                        AndroidUpdateAmbassadorExperiencePreferencesMutation.Status(
                                                __typename = "AmbassadorExperiencePreferencesStatus",
                                                responseStatus = ResponseStatus(
                                                        code = "SUCCESS",
                                                        httpStatus = 200,
                                                        messages = listOf(
                                                                defaultData<ResponseStatus.Message>().copy(
                                                                        user = defaultData<ResponseStatus.User>().copy(
                                                                                __typename = "User",
                                                                                responseMessage = defaultData<ResponseMessage>().copy(
                                                                                        message = "User_GQL_Error"
                                                                                )
                                                                        )
                                                                )
                                                        )
                                                )
                                        )
                                )
                        )
                )
        coEvery {
            ambassadorPreferencesGQLServices.saveAmbassadorExperiencePreferences(any())
        } returns Either.Success(
                defaultData<GQLResponse<AndroidUpdateAmbassadorExperiencePreferencesMutation.Data>>().copy(
                        response = mutationData
                )
        )
        setupBuilder()

        runTest {
            //when
            val saveAmbassadorExperiencePreferences = builder.saveAmbassadorExperiencePreferences(
                    customerId = "customerId",
                    list = buildAmbassadorUserSelectedExperienceModel()
            ) as? Either.Success

            //then
            assert(saveAmbassadorExperiencePreferences != null)
            saveAmbassadorExperiencePreferences?.verifySuccess()
        }
    }

    @Test
    fun `given saveAmbassadorExperiencePreferences request being called when response is success with hasError then validate the failure response`() {
        //given
        val mutationData =
                defaultData<AndroidUpdateAmbassadorExperiencePreferencesMutation.Data>().copy(
                        saveCustomerExperiencePreferences = defaultData<AndroidUpdateAmbassadorExperiencePreferencesMutation.SaveCustomerExperiencePreferences>().copy(
                                status = listOf(
                                        AndroidUpdateAmbassadorExperiencePreferencesMutation.Status(
                                                __typename = "AmbassadorExperiencePreferencesStatus",
                                                responseStatus = ResponseStatus(
                                                        code = "SUCCESS",
                                                        httpStatus = 200,
                                                        messages = listOf(
                                                                defaultData<ResponseStatus.Message>().copy(
                                                                        user = defaultData<ResponseStatus.User>().copy(
                                                                                __typename = "User",
                                                                                responseMessage = defaultData<ResponseMessage>().copy(
                                                                                        message = "User_GQL_Error"
                                                                                )
                                                                        )
                                                                )
                                                        )
                                                )
                                        )
                                )
                        )
                )
        coEvery {
            ambassadorPreferencesGQLServices.saveAmbassadorExperiencePreferences(any())
        } returns Either.Success(
                defaultData<GQLResponse<AndroidUpdateAmbassadorExperiencePreferencesMutation.Data>>().copy(
                        hasError = true,
                        response = mutationData
                )
        )
        setupBuilder()

        runTest {
            //when
            val saveAmbassadorExperiencePreferences = builder.saveAmbassadorExperiencePreferences(
                    customerId = "customerId",
                    list = buildAmbassadorUserSelectedExperienceModel()
            ) as? Either.Failure

            //then
            saveAmbassadorExperiencePreferences?.verifyError("User_GQL_Error")
        }
    }

    @Test
    fun `given saveAmbassadorExperiencePreferences request being called when response is failure then validate the failure response`() {
        //given
        coEvery {
            ambassadorPreferencesGQLServices.saveAmbassadorExperiencePreferences(any())
        } returns Either.Failure(reason = buildGQLError())
        setupBuilder()

        runTest {
            //when
            val saveAmbassadorExperiencePreferences = builder.saveAmbassadorExperiencePreferences(
                    customerId = "customerId",
                    list = buildAmbassadorUserSelectedExperienceModel()
            ) as? Either.Failure

            //then
            saveAmbassadorExperiencePreferences?.verifyError("GQL_error")
        }
    }

    @Test
    fun `given getPersonalInfoPreferences request being called when response is success then validate the success response`() {
        //given
        coEvery {
            ambassadorPreferencesGQLServices.fetchPersonalInfoPreferences(customerId = "customerId")
        } returns Either.Success(mockkAmbassadorPersonalInfoPreferencesGQLData())
        setupBuilder()

        runTest {
            //when
            val getPersonalInfoPreferences = builder.getPersonalInfoPreferences(
                    existingModel = defaultData<AmbassadorPersonalInfoModel>(),
                    customerId = "customerId"
            ) as? Either.Success
            //then
            assert(getPersonalInfoPreferences != null)
            getPersonalInfoPreferences?.verifySuccess()
        }
    }

    @Test
    fun `given getPersonalInfoPreferences request being called when response is success with nullable values then validate the success response`() {
        //given
        coEvery {
            ambassadorPreferencesGQLServices.fetchPersonalInfoPreferences(customerId = "customerId")
        } returns Either.Success(mockkAmbassadorPersonalInfoPreferencesGQLData(isNullable = true))
        setupBuilder()

        runTest {
            //when
            val getPersonalInfoPreferences = builder.getPersonalInfoPreferences(
                    existingModel = defaultData<AmbassadorPersonalInfoModel>(),
                    customerId = "customerId"
            ) as? Either.Success
            //then
            assert(getPersonalInfoPreferences != null)
            getPersonalInfoPreferences?.verifySuccess()
        }
    }

    @Test
    fun `given getPersonalInfoPreferences request being called when response is success with hasError then validate the success response`() {
        //given
        coEvery {
            ambassadorPreferencesGQLServices.fetchPersonalInfoPreferences(customerId = "customerId")
        } returns Either.Success(
            mockkAmbassadorPersonalInfoPreferencesGQLData(
                hasError = true,
                errors = listOf(buildApolloError())
        )
        )
        setupBuilder()

        runTest {
            //when
            val getPersonalInfoPreferences = builder.getPersonalInfoPreferences(
                    existingModel = defaultData<AmbassadorPersonalInfoModel>(),
                    customerId = "customerId"
            ) as? Either.Failure
            //then
            getPersonalInfoPreferences?.verifyError(message = "GQL_error")
        }
    }

    @Test
    fun `given getPersonalInfoPreferences request being called when response is failure then validate the failure response`() {
        //given
        coEvery {
            ambassadorPreferencesGQLServices.fetchPersonalInfoPreferences(customerId = "customerId")
        } returns Either.Failure(reason = buildGQLError())
        setupBuilder()

        runTest {
            //when
            val getPersonalInfoPreferences = builder.getPersonalInfoPreferences(
                    existingModel = defaultData<AmbassadorPersonalInfoModel>(),
                    customerId = "customerId"
            ) as? Either.Failure
            //then
            getPersonalInfoPreferences?.verifyError(message = "GQL_error")
        }
    }

    @Test
    fun `given getPersonalInfoPreferences request being called when response is failure with null error then validate the failure response`() {
        //given
        coEvery {
            ambassadorPreferencesGQLServices.fetchPersonalInfoPreferences(customerId = "customerId")
        } returns Either.Failure(reason = GQLError(errors = null, operationName = null))
        setupBuilder()

        runTest {
            //when
            val getPersonalInfoPreferences = builder.getPersonalInfoPreferences(
                    existingModel = defaultData<AmbassadorPersonalInfoModel>(),
                    customerId = "customerId"
            ) as? Either.Failure
            //then
            getPersonalInfoPreferences?.verifyError(message = "Something went wrong")
        }
    }

    @Test
    fun `given getPersonalInfoLookUps request being called when response is success then validate the success response`() {
        //given
        coEvery {
            ambassadorPreferencesGQLServices.fetchAmbassadorPersonalInfoLookUps()
        } returns Either.Success(mockkSuccessPersonalInfoLookUpsGQLData())
        setupBuilder()

        runTest {
            //when
            val getPersonalInfoLookUps = builder.getPersonalInfoLookUps(
                    existingLookupModel = defaultData<AmbassadorPersonalInfoLookUpsModel>()
            ) as? Either.Success
            //then
            assert(getPersonalInfoLookUps != null)
            getPersonalInfoLookUps?.verifySuccess()
        }
    }

    @Test
    fun `given getPersonalInfoLookUps request being called when response is success with null values then validate the success response`() {
        //given
        coEvery {
            ambassadorPreferencesGQLServices.fetchAmbassadorPersonalInfoLookUps()
        } returns Either.Success(mockkSuccessPersonalInfoLookUpsGQLData(isNullable = true))
        setupBuilder()

        runTest {
            //when
            val getPersonalInfoLookUps = builder.getPersonalInfoLookUps(
                    existingLookupModel = defaultData<AmbassadorPersonalInfoLookUpsModel>()
            ) as? Either.Success
            //then
            assert(getPersonalInfoLookUps != null)
            getPersonalInfoLookUps?.verifySuccess()
        }
    }

    @Test
    fun `given getPersonalInfoLookUps request being called when response is success with hasError then validate the failure response`() {
        //given
        coEvery {
            ambassadorPreferencesGQLServices.fetchAmbassadorPersonalInfoLookUps()
        } returns Either.Success(mockkSuccessPersonalInfoLookUpsGQLData(hasError = true, errors = listOf(buildApolloError())))
        setupBuilder()

        runTest {
            //when
            val getPersonalInfoLookUps = builder.getPersonalInfoLookUps(
                    existingLookupModel = defaultData<AmbassadorPersonalInfoLookUpsModel>()
            ) as? Either.Failure
            //then
            getPersonalInfoLookUps?.verifyError(message = "GQL_error")
        }
    }

    @Test
    fun `given getPersonalInfoLookUps request being called when response is failure then validate the failure response`() {
        //given
        coEvery {
            ambassadorPreferencesGQLServices.fetchAmbassadorPersonalInfoLookUps()
        } returns Either.Failure(reason = buildGQLError())
        setupBuilder()

        runTest {
            //when
            val getPersonalInfoLookUps = builder.getPersonalInfoLookUps(
                    existingLookupModel = defaultData<AmbassadorPersonalInfoLookUpsModel>()
            ) as? Either.Failure
            //then
            getPersonalInfoLookUps?.verifyError(message = "GQL_error")
        }
    }

    @Test
    fun `given getPersonalInfoLookUps request being called when response is failure with null error then validate the failure response`() {
        //given
        coEvery {
            ambassadorPreferencesGQLServices.fetchAmbassadorPersonalInfoLookUps()
        } returns Either.Failure(reason = GQLError(errors = null, operationName = null))
        setupBuilder()

        runTest {
            //when
            val getPersonalInfoLookUps = builder.getPersonalInfoLookUps(
                    existingLookupModel = defaultData<AmbassadorPersonalInfoLookUpsModel>()
            ) as? Either.Failure
            //then
            getPersonalInfoLookUps?.verifyError()
        }
    }

    @Test
    fun `given getAgentInformation request being called when response is success then validate the success response`() {
        //given
        coEvery {
            ambassadorPreferencesGQLServices.fetchAgentInfo(customerId = "customerId")
        } returns Either.Success(mockkSuccessAgentInfoGQLData())
        setupBuilder()

        runTest {
            //when
            val getAgentInformation = builder.getAgentInformation(
                    existingModel = defaultData<AmbassadorConciergeAgentModel>(),
                    customerId = "customerId"
            ) as? Either.Success
            //then
            assert(getAgentInformation != null)
            getAgentInformation?.verifySuccess()
        }
    }

    @Test
    fun `given getAgentInformation request being called when response is success with hasError then validate the success response`() {
        //given
        coEvery {
            ambassadorPreferencesGQLServices.fetchAgentInfo(customerId = "customerId")
        } returns Either.Success(
            mockkSuccessAgentInfoGQLData(
                hasError = true,
                errors = listOf(buildApolloError())
        )
        )
        setupBuilder()

        runTest {
            //when
            val getAgentInformation = builder.getAgentInformation(
                    existingModel = defaultData<AmbassadorConciergeAgentModel>(),
                    customerId = "customerId"
            ) as? Either.Failure
            //then
            getAgentInformation?.verifyError(message = "GQL_error")
        }
    }

    @Test
    fun `given getAgentInformation request being called when response is success with null values then validate the success response`() {
        //given
        coEvery {
            ambassadorPreferencesGQLServices.fetchAgentInfo(customerId = "customerId")
        } returns Either.Success(mockkSuccessAgentInfoGQLData(isNullable = true))
        setupBuilder()

        runTest {
            //when
            val getAgentInformation = builder.getAgentInformation(
                    existingModel = defaultData<AmbassadorConciergeAgentModel>().copy(
                            customerId = "customerId",
                            agentName = "Steve Smith",
                            agentEmail = "agentInfo@marriott.com",
                            agentNumber = "+17860925346",
                            agentSupportTime = "9"
                    ),
                    customerId = "customerId"
            ) as? Either.Success
            //then
            assert(getAgentInformation != null)
            getAgentInformation?.verifySuccess()
        }
    }

    @Test
    fun `given getAgentInformation request being called when response is failure then validate the failure response`() {
        //given
        coEvery {
            ambassadorPreferencesGQLServices.fetchAgentInfo(customerId = "customerId")
        } returns Either.Failure(reason = buildGQLError())
        setupBuilder()

        runTest {
            //when
            val getAgentInformation = builder.getAgentInformation(
                    existingModel = defaultData<AmbassadorConciergeAgentModel>(),
                    customerId = "customerId"
            ) as? Either.Failure
            //then
            getAgentInformation?.verifyError(message = "GQL_error")
        }
    }

    @Test
    fun `given getAgentInformation request being called when response is failure with null error then validate the failure response`() {
        //given
        coEvery {
            ambassadorPreferencesGQLServices.fetchAgentInfo(customerId = "customerId")
        } returns Either.Failure(reason = GQLError(errors = null, operationName = null))
        setupBuilder()

        runTest {
            //when
            val getAgentInformation = builder.getAgentInformation(
                    existingModel = defaultData<AmbassadorConciergeAgentModel>(),
                    customerId = "customerId"
            ) as? Either.Failure
            //then
            getAgentInformation?.verifyError(message = "Something went wrong")
        }
    }

    private fun mockkAmbassadorServicePreferencesSuccessGQLData(
            hasError: Boolean = false
    ): GQLResponse<AndroidGetAmbassadorPreferencesQuery.Data> {
        val customerDetails = defaultData<AndroidGetAmbassadorPreferencesQuery.Customer>().copy(
                id = "customerId",
                featuresByGroup = defaultData<AndroidGetAmbassadorPreferencesQuery.FeaturesByGroup>().copy(
                        ambassadorPreferences = defaultData<AndroidGetAmbassadorPreferencesQuery.AmbassadorPreferences>().copy(
                                bestContactTimes = defaultData<AndroidGetAmbassadorPreferencesQuery.BestContactTimes>().copy(
                                        contactTimes = buildBestContactTimes()
                                ),
                                contactMethod = defaultData<AndroidGetAmbassadorPreferencesQuery.ContactMethod>().copy(
                                        code = "BOTH",
                                        value = CustomerPreferenceAmbassadorContactMethodOptions.BOTH
                                ),
                                favoriteBusinessBrands = defaultData<AndroidGetAmbassadorPreferencesQuery.FavoriteBusinessBrands>().copy(
                                        businessBrands = buildBusinessBrands()
                                ),
                                favoriteLeisureBrands = defaultData<AndroidGetAmbassadorPreferencesQuery.FavoriteLeisureBrands>().copy(
                                        leisureBrands = buildLeisureBrands()
                                )
                        )
                )
        )
        val ambassadorPreferencesResponse =
                defaultData<AndroidGetAmbassadorPreferencesQuery.Data>().copy(
                        customer = customerDetails
                )
        val gqlResponse =
                defaultData<GQLResponse<AndroidGetAmbassadorPreferencesQuery.Data>>().copy(
                        response = ambassadorPreferencesResponse,
                        hasError = hasError
                )
        return gqlResponse
    }

    private fun mockkAmbassadorServiceLookUpsSuccessGQLData(
            hasError: Boolean = false,
            errors: List<ApolloError>? = null
    ): GQLResponse<AndroidGetAmbassadorServicePreferencesLookUpsQuery.Data> {
        val ambassadorServiceLookUpsResponse =
                defaultData<AndroidGetAmbassadorServicePreferencesLookUpsQuery.Data>().copy(
                        contactMethodOptions = defaultData<AndroidGetAmbassadorServicePreferencesLookUpsQuery.ContactMethodOptions>().copy(
                                __typename = "ContactMethodOptions",
                                ambassadorServiceLookupsFragment = defaultData<AmbassadorServiceLookupsFragment>().copy(
                                        lookups = buildAmbassadorServiceLookUp(isContactMethod = true)
                                )
                        ),
                        contactTimeOptions = defaultData<AndroidGetAmbassadorServicePreferencesLookUpsQuery.ContactTimeOptions>().copy(
                                __typename = "ContactTimeOptions",
                                ambassadorServiceLookupsFragment = defaultData<AmbassadorServiceLookupsFragment>().copy(
                                        lookups = buildAmbassadorServiceLookUp()
                                )
                        )
                )
        val gqlResponse =
                defaultData<GQLResponse<AndroidGetAmbassadorServicePreferencesLookUpsQuery.Data>>().copy(
                        response = ambassadorServiceLookUpsResponse,
                        hasError = hasError,
                        error = errors
                )
        return gqlResponse
    }

    private fun mockkAmbassadorExperienceSuccessGQLData(
            hasError: Boolean = false,
            errors: List<ApolloError>? = emptyList()
    ): GQLResponse<AndroidCustomerQuery.Data> {
        val ambassadorExperienceResponse = defaultData<AndroidCustomerQuery.Data>().copy(
                musicOptions = defaultData<AndroidCustomerQuery.MusicOptions>().copy(
                        __typename = "MusicOptions",
                        lookupsFragment = defaultData<LookupsFragment>().copy(
                                lookups = defaultDataList<LookupsFragment.Lookup>(3) { _, obj ->
                                    obj.copy(
                                            code = "MO",
                                            description = "MusicOptions",
                                            label = "MusicOptions"
                                    )
                                }
                        )
                ),
                sportsOption = defaultData<AndroidCustomerQuery.SportsOption>().copy(
                        __typename = "MusicOptions",
                        lookupsFragment = defaultData<LookupsFragment>().copy(
                                lookups = defaultDataList<LookupsFragment.Lookup>(3) { _, obj ->
                                    obj.copy(
                                            code = "SO",
                                            description = "SportsOption",
                                            label = "SportsOption"
                                    )
                                }
                        )
                ),
                otherEvents = defaultData<AndroidCustomerQuery.OtherEvents>().copy(
                        __typename = "MusicOptions",
                        lookupsFragment = defaultData<LookupsFragment>().copy(
                                lookups = defaultDataList<LookupsFragment.Lookup>(3) { _, obj ->
                                    obj.copy(
                                            code = "OE",
                                            description = "OtherEvents",
                                            label = "OtherEvents"
                                    )
                                }
                        )
                )
        )
        val gqlResponse = defaultData<GQLResponse<AndroidCustomerQuery.Data>>().copy(
                hasError = hasError,
                error = errors,
                response = ambassadorExperienceResponse
        )
        return gqlResponse
    }

    private fun mockkAmbassadorUserSelectedExperienceGQLData(
            hasError: Boolean = false,
            errors: List<ApolloError>? = emptyList()
    ): GQLResponse<AndroidCustomerPreferenceExperienceQuery.Data> {
        val ambassadorUserSelectedExperienceResponse =
                defaultData<AndroidCustomerPreferenceExperienceQuery.Data>().copy(
                        customer = defaultData<AndroidCustomerPreferenceExperienceQuery.Customer>().copy(
                                featuresByGroup = defaultData<AndroidCustomerPreferenceExperienceQuery.FeaturesByGroup>().copy(
                                        experience = defaultData<AndroidCustomerPreferenceExperienceQuery.Experience>().copy(
                                                liveEvents = defaultData<AndroidCustomerPreferenceExperienceQuery.LiveEvents>().copy(
                                                        sports = buildSports(),
                                                        music = buildMusics(),
                                                        otherEvents = buildOtherEvents()
                                                )
                                        )
                                )
                        )
                )
        val gqlResponse = defaultData<GQLResponse<AndroidCustomerPreferenceExperienceQuery.Data>>().copy(
                response = ambassadorUserSelectedExperienceResponse,
                hasError = hasError,
                error = errors
        )
        return gqlResponse
    }

    private fun mockkAmbassadorPersonalInfoPreferencesGQLData(
            hasError: Boolean = false,
            errors: List<ApolloError>? = emptyList(),
            isNullable: Boolean = false
    ): GQLResponse<AndroidGetPersonalInfoPreferncesQuery.Data> {
        val ambassadorPersonalInfoPreferencesResponse =
                defaultData<AndroidGetPersonalInfoPreferncesQuery.Data>().copy(
                        customer = defaultData<AndroidGetPersonalInfoPreferncesQuery.Customer>().copy(
                                featuresByGroup = defaultData<AndroidGetPersonalInfoPreferncesQuery.FeaturesByGroup>().copy(
                                        personalInfo = defaultData<AndroidGetPersonalInfoPreferncesQuery.PersonalInfo>().copy(
                                                children = if (isNullable.not()) {
                                                    defaultData<AndroidGetPersonalInfoPreferncesQuery.Children>().copy(
                                                            value = buildChildren()
                                                    )
                                                } else {
                                                    null
                                                },
                                                preferredName = defaultData<AndroidGetPersonalInfoPreferncesQuery.PreferredName>().copy(
                                                        value = "PreferredName"
                                                ),
                                                partner = defaultData<AndroidGetPersonalInfoPreferncesQuery.Partner>().copy(
                                                        value = "Partner"
                                                ),
                                                industryOccupation = defaultData<AndroidGetPersonalInfoPreferncesQuery.IndustryOccupation>().copy(
                                                        code = "AVIATION",
                                                        value = CustomerPreferencePersonalInfoIndustryOccupationOptions.AVIATION
                                                ),
                                                pets = if (isNullable.not()) {
                                                    defaultData<AndroidGetPersonalInfoPreferncesQuery.Pets>().copy(
                                                            value = buildPets()
                                                    )
                                                } else {
                                                    null
                                                }
                                        )
                                )
                        )
                )
        val gqlResponse =
                defaultData<GQLResponse<AndroidGetPersonalInfoPreferncesQuery.Data>>().copy(
                        response = ambassadorPersonalInfoPreferencesResponse,
                        hasError = hasError,
                        error = errors
                )
        return gqlResponse
    }

    private fun mockkSuccessPersonalInfoLookUpsGQLData(
            hasError: Boolean = false,
            errors: List<ApolloError>? = emptyList(),
            isNullable: Boolean = false
    ): GQLResponse<AndroidGetAmbassadorPersonalInfoPreferencesLookUpsQuery.Data> {
        val personalInfoLookUpsResponse = defaultData<AndroidGetAmbassadorPersonalInfoPreferencesLookUpsQuery.Data>().copy(
                industryOccupationList = defaultData<AndroidGetAmbassadorPersonalInfoPreferencesLookUpsQuery.IndustryOccupationList>().copy(
                        __typename = "IndustryOccupationList",
                        ambassadorPersonalInfoLookupsFragment = defaultData<AmbassadorPersonalInfoLookupsFragment>().copy(
                                lookups = if (isNullable.not()) {
                                    defaultDataList<AmbassadorPersonalInfoLookupsFragment.Lookup>(10) { _, obj ->
                                        obj.copy(
                                                code = "IN",
                                                description = "Industry",
                                                label = "Industry"
                                        )
                                    }
                                } else {
                                    null
                                }
                        )
                ),
                petsTypeList = defaultData<AndroidGetAmbassadorPersonalInfoPreferencesLookUpsQuery.PetsTypeList>().copy(
                        __typename = "PetsTypeList",
                        ambassadorPersonalInfoLookupsFragment = defaultData<AmbassadorPersonalInfoLookupsFragment>().copy(
                                lookups = if (isNullable.not()) {
                                    defaultDataList<AmbassadorPersonalInfoLookupsFragment.Lookup>(3) { _, obj ->
                                        obj.copy(
                                                code = "PET",
                                                description = "Pet",
                                                label = "Pet"
                                        )
                                    }
                                } else {
                                    null
                                }
                        )
                ),
                petsOptionsList = defaultData<AndroidGetAmbassadorPersonalInfoPreferencesLookUpsQuery.PetsOptionsList>().copy(
                        __typename = "PetsTypeList",
                        ambassadorPersonalInfoLookupsFragment = defaultData<AmbassadorPersonalInfoLookupsFragment>().copy(
                                lookups = if (isNullable.not()) {
                                    defaultDataList<AmbassadorPersonalInfoLookupsFragment.Lookup>(3) { _, obj ->
                                        obj.copy(
                                                code = "PET_OPTIONS",
                                                description = "Pet Options",
                                                label = "Pet Options"
                                        )
                                    }
                                } else {
                                    null
                                }
                        )
                )
        )
        val gqlResponse = defaultData<GQLResponse<AndroidGetAmbassadorPersonalInfoPreferencesLookUpsQuery.Data>>().copy(
                response = personalInfoLookUpsResponse,
                hasError = hasError,
                error = errors
        )
        return gqlResponse
    }

    private fun mockkSuccessAgentInfoGQLData(
            hasError: Boolean = false,
            errors: List<ApolloError>? = emptyList(),
            isNullable: Boolean = false
    ): GQLResponse<AndroidAmbassadorConciergeQuery.Data> {
        val agentInfoResponse = defaultData<AndroidAmbassadorConciergeQuery.Data>().copy(
                customer = defaultData<AndroidAmbassadorConciergeQuery.Customer>().copy(
                        loyaltyInformation = defaultData<AndroidAmbassadorConciergeQuery.LoyaltyInformation>().copy(
                                rewards = defaultData<AndroidAmbassadorConciergeQuery.Rewards>().copy(
                                        ambassadorInfo = if (isNullable.not()) {
                                            defaultData<AndroidAmbassadorConciergeQuery.AmbassadorInfo>().copy(
                                                    email = "agentInfo@marriott.com",
                                                    name = "Steve Smith",
                                                    phone = "+17860925346",
                                                    workHours = defaultDataList<AndroidAmbassadorConciergeQuery.WorkHour>(
                                                        2
                                                    ) { _, obj ->
                                                        obj.copy(schedule = "9")
                                                    }
                                            )
                                        } else {
                                            null
                                        }
                                )
                        )
                )
        )
        val gqlResponse = defaultData<GQLResponse<AndroidAmbassadorConciergeQuery.Data>>().copy(
                response = agentInfoResponse,
                hasError = hasError,
                error = errors
        )
        return gqlResponse
    }

    private fun buildAmbassadorServiceModel() = defaultData<AmbassadorServiceModel>().copy(
            customerId = "customerId",
            contactMethod = defaultData<AmbassadorServiceModel.ContactMethod>().copy(
                    baseServiceModel = defaultData<AmbassadorServiceModel.BaseServiceModel>().copy(
                            code = "BOTH",
                            value = "Both"
                    )
            ),
            contactTimes = listOf(
                    defaultData<AmbassadorServiceModel.ContactTime>().copy(
                            baseServiceModel = defaultData<AmbassadorServiceModel.BaseServiceModel>().copy(
                                    code = "MOR",
                                    value = "Morning"
                            )
                    )
            ),
            favoriteBusinessBrands = listOf(
                    defaultData<AmbassadorServiceModel.BusinessBrand>().copy(
                            baseServiceModel = defaultData<AmbassadorServiceModel.BaseServiceModel>().copy(
                                    code = "AK",
                                    value = "AUTOGRAPH_COLLECTION"
                            )
                    )
            ),
            favoriteLeisureBrands = listOf(
                    defaultData<AmbassadorServiceModel.LeisureBrand>().copy(
                            baseServiceModel = defaultData<AmbassadorServiceModel.BaseServiceModel>().copy(
                                    code = "AK",
                                    value = "AUTOGRAPH_COLLECTION"
                            )
                    )
            )
    )

    private fun buildAmbassadorUserSelectedExperienceModel() = listOf(
            defaultData<AmbassadorUserSelectedExperience>().copy(
                    label = "Sports",
                    events = listOf(
                            defaultData<AmbassadorUserSelectedExperience.Events>().copy(
                                    code = "GOLF",
                                    label = "GOLF"
                            ),
                            defaultData<AmbassadorUserSelectedExperience.Events>().copy(
                                    code = "CRICKET",
                                    label = "CRICKET"
                            )
                    )
            ),
            defaultData<AmbassadorUserSelectedExperience>().copy(
                    label = "Music",
                    events = listOf(
                            defaultData<AmbassadorUserSelectedExperience.Events>().copy(
                                    code = "POP",
                                    label = "POP"
                            ),
                            defaultData<AmbassadorUserSelectedExperience.Events>().copy(
                                    code = "JAZZ",
                                    label = "JAZZ"
                            )
                    )
            ),
            defaultData<AmbassadorUserSelectedExperience>().copy(
                    label = "Other events",
                    events = listOf(
                            defaultData<AmbassadorUserSelectedExperience.Events>().copy(
                                    code = "DINING_EVENTS",
                                    label = "DINING_EVENTS"
                            ),
                            defaultData<AmbassadorUserSelectedExperience.Events>().copy(
                                    code = "FASHION_SHOWS",
                                    label = "FASHION_SHOWS"
                            )
                    )
            )
    )

    private fun buildChildren() = listOf(
            defaultData<AndroidGetPersonalInfoPreferncesQuery.Value>().copy(
                    age = 10,
                    lastModifiedDate = any(),
                    name = "child_1"
            ),
            defaultData<AndroidGetPersonalInfoPreferncesQuery.Value>().copy(
                    age = 12,
                    lastModifiedDate = any(),
                    name = "child_2"
            )
    )

    private fun buildPets() = listOf(
            defaultData<AndroidGetPersonalInfoPreferncesQuery.Value1>().copy(
                    petName = "Cat",
                    petType = defaultData<AndroidGetPersonalInfoPreferncesQuery.PetType>().copy(
                            code = "CAT",
                            value = CustomerPreferencePersonalInfoPetTypeOptions.CAT
                    )
            ),
            defaultData<AndroidGetPersonalInfoPreferncesQuery.Value1>().copy(
                    petName = "Dog",
                    petType = defaultData<AndroidGetPersonalInfoPreferncesQuery.PetType>().copy(
                            code = "GOG",
                            value = CustomerPreferencePersonalInfoPetTypeOptions.DOG
                    )
            )
    )

    private fun buildSports() = listOf(
            defaultData<AndroidCustomerPreferenceExperienceQuery.Sport>().copy(
                    value = CustomerPreferenceExperienceSportsOptions.GOLF,
                    code = "GOLF"
            ),
            defaultData<AndroidCustomerPreferenceExperienceQuery.Sport>().copy(
                    value = CustomerPreferenceExperienceSportsOptions.CRICKET,
                    code = "CRICKET"
            ),
            defaultData<AndroidCustomerPreferenceExperienceQuery.Sport>().copy(
                    value = CustomerPreferenceExperienceSportsOptions.RUGBY,
                    code = "CRICKET"
            )
    )

    private fun buildMusics() = listOf(
            defaultData<AndroidCustomerPreferenceExperienceQuery.Music>().copy(
                    value = CustomerPreferenceExperienceMusicOptions.POP,
                    code = "POP"
            ),
            defaultData<AndroidCustomerPreferenceExperienceQuery.Music>().copy(
                    value = CustomerPreferenceExperienceMusicOptions.HIP_HOP,
                    code = "HIP_HOP"
            ),
            defaultData<AndroidCustomerPreferenceExperienceQuery.Music>().copy(
                    value = CustomerPreferenceExperienceMusicOptions.JAZZ,
                    code = "JAZZ"
            )
    )

    private fun buildOtherEvents() = listOf(
            defaultData<AndroidCustomerPreferenceExperienceQuery.OtherEvent>().copy(
                    value = CustomerPreferenceExperienceOtherEventsOptions.DINING_EVENTS,
                    code = "DINING_EVENTS"
            ),
            defaultData<AndroidCustomerPreferenceExperienceQuery.OtherEvent>().copy(
                    value = CustomerPreferenceExperienceOtherEventsOptions.FASHION_SHOWS,
                    code = "FASHION_SHOWS"
            ),
            defaultData<AndroidCustomerPreferenceExperienceQuery.OtherEvent>().copy(
                    value = CustomerPreferenceExperienceOtherEventsOptions.AWARD_SHOWS,
                    code = "AWARD_SHOWS"
            )
    )

    private fun buildBestContactTimes() = listOf(
            defaultData<AndroidGetAmbassadorPreferencesQuery.ContactTime>().copy(
                    code = "AFT",
                    value = CustomerPreferenceAmbassadorContactTimeOptions.AFTERNOON
            ),
            defaultData<AndroidGetAmbassadorPreferencesQuery.ContactTime>().copy(
                    code = "EVE",
                    value = CustomerPreferenceAmbassadorContactTimeOptions.EVENING
            ),
            defaultData<AndroidGetAmbassadorPreferencesQuery.ContactTime>().copy(
                    code = "MOR",
                    value = CustomerPreferenceAmbassadorContactTimeOptions.MORNING
            )
    )

    private fun buildBusinessBrands() = listOf(
            defaultData<AndroidGetAmbassadorPreferencesQuery.BusinessBrand>().copy(
                    code = BrandCodes.AK,
                    value = Brands.AUTOGRAPH_COLLECTION
            ),
            defaultData<AndroidGetAmbassadorPreferencesQuery.BusinessBrand>().copy(
                    code = BrandCodes.AR,
                    value = Brands.AC_HOTELS
            ),
            defaultData<AndroidGetAmbassadorPreferencesQuery.BusinessBrand>().copy(
                    code = BrandCodes.BG,
                    value = Brands.BULGARI
            ),
    )

    private fun buildLeisureBrands() = listOf(
            defaultData<AndroidGetAmbassadorPreferencesQuery.LeisureBrand>().copy(
                    code = BrandCodes.CY,
                    value = Brands.COURTYARD
            ),
            defaultData<AndroidGetAmbassadorPreferencesQuery.LeisureBrand>().copy(
                    code = BrandCodes.XE,
                    value = Brands.CITY_EXPRESS
            ),
            defaultData<AndroidGetAmbassadorPreferencesQuery.LeisureBrand>().copy(
                    code = BrandCodes.DE,
                    value = Brands.DELTA_HOTELS_AND_RESORTS
            ),
    )

    private fun buildAmbassadorServiceLookUp(
            isContactMethod: Boolean = false
    ): List<AmbassadorServiceLookupsFragment.Lookup> = if (isContactMethod) {
        listOf(
                defaultData<AmbassadorServiceLookupsFragment.Lookup>().copy(
                        code = "BOTH",
                        description = "Both",
                        label = "Both"
                ),
                defaultData<AmbassadorServiceLookupsFragment.Lookup>().copy(
                        code = "EML",
                        description = "Email",
                        label = "Email"
                ),
                defaultData<AmbassadorServiceLookupsFragment.Lookup>().copy(
                        code = "PH",
                        description = "Phone",
                        label = "Phone"
                ),
                defaultData<AmbassadorServiceLookupsFragment.Lookup>().copy(
                        code = "NONE",
                        description = "None",
                        label = "None"
                )
        )
    } else {
        listOf(
                defaultData<AmbassadorServiceLookupsFragment.Lookup>().copy(
                        code = "AFT",
                        description = "Afternoon",
                        label = "Afternoon"
                ),
                defaultData<AmbassadorServiceLookupsFragment.Lookup>().copy(
                        code = "EVE",
                        description = "Evening",
                        label = "Evening"
                ),
                defaultData<AmbassadorServiceLookupsFragment.Lookup>().copy(
                        code = "MOR",
                        description = "Morning",
                        label = "Morning"
                ),
                defaultData<AmbassadorServiceLookupsFragment.Lookup>().copy(
                        code = "NC",
                        description = "Prefer not to be contacted",
                        label = "Prefer not to be contacted"
                )
        )
    }

    private fun buildGQLError() = GQLError(
            errors = listOf(buildApolloError()),
            operationName = "AmbassadorPreferencesService"
    )

    private fun buildApolloError() = ApolloError(
            message = "GQL_error",
            locations = any(),
            path = any(),
            extensions = mapOf(Pair("httpStatus", "403")),
            nonStandardFields = any()
    )
}
