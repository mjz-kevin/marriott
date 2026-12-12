package com.marriott.mrt.v10.core.repositories.transliteration

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidTransliterateQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidTransliterateQuery.Transliterate
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.TransliterateInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.TransliterateSourceLanguage
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.TransliterateTargetLanguage
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.v10.core.networking.graphql_services.services.UserGQLService
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.kotlin.any

class TransliterateBuilderTest : MarriottBaseBuilderTest<TransliterateBuilder>() {
    private val userGQLService: UserGQLService = mockk(relaxed = true)

    override fun builderProvider(): TransliterateBuilder = TransliterateBuilder(userGQLService)

    @Test
    fun `given build request is called when hasError is true then verify GQL Error Response`() {
        //given
        val sourceText = listOf("xxxx", "xxx")
        val mockkTransliterateQueryDataResponse = mockTransliterateGQLData(true)
        coEvery {
            userGQLService.transliterate(
                    TransliterateInput(
                            TransliterateSourceLanguage.CHINESE,
                            sourceText,
                            TransliterateTargetLanguage.ENGLISH
                    ).toOptional()
            )
        } returns Either.Success(
                mockkTransliterateQueryDataResponse
        )
        setupBuilder()
        //when
        runTest {
            val gpcLookUpsResponse = builder.build(
                    givenName = "xxxx",
                    surname = "xxx"
            )
            //then
            gpcLookUpsResponse.verifyFailure()
        }
    }

    @Test
    fun `given build request is called when hasError is false then verify GQL success Response`() {
        //given
        val sourceText = listOf("xxxx", "xxx")
        val mockkTransliterateQueryDataResponse = mockTransliterateGQLData(false)
        coEvery {
            userGQLService.transliterate(
                    TransliterateInput(
                            TransliterateSourceLanguage.CHINESE,
                            sourceText,
                            TransliterateTargetLanguage.ENGLISH
                    ).toOptional()
            )
        } returns Either.Success(
                mockkTransliterateQueryDataResponse
        )
        setupBuilder()
        //when
        runTest {
            val gpcLookUpsResponse = builder.build(
                    givenName = "xxxx",
                    surname = "xxx"
            )
            //then
            gpcLookUpsResponse.verifySuccess()
        }
    }

    @Test
    fun `given build request is called when GQL return error then verify GQL failure response`() {
        //given
        val sourceText = listOf("xxxx", "xxx")
        coEvery {
            userGQLService.transliterate(
                    TransliterateInput(
                            TransliterateSourceLanguage.CHINESE,
                            sourceText,
                            TransliterateTargetLanguage.ENGLISH
                    ).toOptional()
            )
        } returns Either.Failure(
                reason = GQLError(operationName = "transliterate")
        )
        setupBuilder()
        //when
        runTest {
            val gpcLookUpsResponse = builder.build(
                    givenName = "xxxx",
                    surname = "xxx"
            )
            //then
            gpcLookUpsResponse.verifyFailure()
        }
    }

    private fun mockTransliterateGQLData(
            hasError: Boolean
    ): GQLResponse<AndroidTransliterateQuery.Data> {
        val transliterateQueryData =
                defaultData<AndroidTransliterateQuery.Data>()
                        .copy(
                                transliterate = Transliterate(
                                        sourceLanguage = any(),
                                        targetLanguage = any(),
                                        transliteratedText = any()
                                )
                        )
        val gqlResponse =
                defaultData<GQLResponse<AndroidTransliterateQuery.Data>>().copy(
                        response = transliterateQueryData,
                        hasError = hasError,
                        operationName = "transliterate"
                )
        return gqlResponse
    }
}
