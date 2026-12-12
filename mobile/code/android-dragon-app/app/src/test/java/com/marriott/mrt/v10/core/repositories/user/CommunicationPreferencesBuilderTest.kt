package com.marriott.mrt.v10.core.repositories.user

import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.defaultDataList
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.lookup.DataItem
import com.marriott.mrt.v10.core.persistence.models.lookup.LookupModel
import com.marriott.mrt.v10.core.persistence.models.user.UserCommunicationPreferencesModel
import com.marriott.mrt.v10.core.repositories.lookups.LookupsRepository
import com.marriott.mrt.v10.core.repositories.lookups.LookupsRequestInclude
import com.marriott.mrt.v10.utils.mockModelStateError
import com.marriott.mrt.v10.utils.mockModelStateSuccess
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class CommunicationPreferencesBuilderTest : MarriottBaseBuilderTest<CommunicationPreferencesBuilder>() {
    private val lookupsRepository: LookupsRepository = mockk(relaxed = true)

    override fun builderProvider() = CommunicationPreferencesBuilder(lookupsRepository)

    @Test
    fun `given mocked lookup model when communicationPref request being called and response is success then validate success response`() {
        //given
        mockkLookupModelSuccess()
        setupBuilder()

        runTest {
            //when
            val communicationPrefResponse = builder.build(
                    existingModel = defaultData<UserCommunicationPreferencesModel>(),
                    customerId = "customerId"
            ) as? Either.Success

            //then
            assert(communicationPrefResponse != null)
            communicationPrefResponse?.verifySuccess {
                customerId isEqualTo "customerId"
                communicationTypes.size isEqualTo 2
                communicationTypes[0].code isEqualTo "EML"
                communicationTypes[0].label isEqualTo "Email"
                communicationTypes[0].description isEqualTo "Email"
                availableLanguages.size isEqualTo 2
                availableLanguages[0].code isEqualTo "en"
                availableLanguages[0].name isEqualTo "US"
            }
        }
    }

    @Test
    fun `given mocked lookup model when communicationPref request being called and response is failure then validate failure response`() {
        //given
        mockkLookupModelFailure()
        setupBuilder()

        runTest {
            //when
            val communicationPrefResponse = builder.build(
                    existingModel = defaultData<UserCommunicationPreferencesModel>(),
                    customerId = "customerId"
            ) as? Either.Failure

            //then
            communicationPrefResponse?.verifyError(message = "Error fetching communication options")
        }
    }

    private fun mockkLookupModelSuccess() {
        every { lookupsRepository.languageTypes } returns mockModelStateSuccess(
                defaultData<LookupModel>().copy(
                        typeId = LookupsRequestInclude.LANGUAGE_TYPES,
                        dataItemList = defaultDataList<DataItem>(2) { _, obj ->
                            obj.copy(
                                    code = "en",
                                    label = "US",
                                    description = "English"
                            )
                        },
                        label = "Language"
                )
        )

        every { lookupsRepository.communicationOptionsTypes } returns mockModelStateSuccess(
                defaultData<LookupModel>().copy(
                        typeId = LookupsRequestInclude.COMMUNICATION_OPTIONS_TYPE_TYPES,
                        dataItemList = defaultDataList<DataItem>(2) { _, obj ->
                            obj.copy(
                                    code = "EML",
                                    label = "Email",
                                    description = "Email"
                            )
                        },
                        label = "CommunicationOptions"
                )
        )

    }

    private fun mockkLookupModelFailure() {
        every { lookupsRepository.languageTypes } returns mockModelStateError(null)
        every { lookupsRepository.communicationOptionsTypes } returns mockModelStateError(null)
    }
}
