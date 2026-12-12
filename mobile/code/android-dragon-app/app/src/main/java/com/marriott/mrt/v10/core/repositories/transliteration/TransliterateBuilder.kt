package com.marriott.mrt.v10.core.repositories.transliteration

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidTransliterateQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.TransliterateInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.TransliterateSourceLanguage
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.TransliterateTargetLanguage
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.networking.graphql_services.services.UserGQLService
import com.marriott.mrt.v10.core.persistence.models.user.TransliterateResponse
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import javax.inject.Inject

/**
 * Builder to consume translated name..
 */
class TransliterateBuilder @Inject constructor(
        private val userGQLService: UserGQLService
) {

    suspend fun build(givenName: String, surname: String): Either<TransliterateResponse, ApiError> {
        val sourceText = listOf(givenName, surname)

        return when (
            val data = userGQLService.transliterate(
                    TransliterateInput(
                            sourceLanguage = TransliterateSourceLanguage.CHINESE,
                            targetLanguage = TransliterateTargetLanguage.ENGLISH,
                            sourceText = sourceText
                    ).toOptional()
            )
        ) {
            is Either.Success -> {
                if (!data.value.hasError) {
                    Either.Success(mapToTranslateResponse(data.value.response?.transliterate))
                } else {
                    Either.Failure(ApiError(data.value.error?.firstOrNull()?.message))
                }
            }

            is Either.Failure -> {
                Either.Failure(ApiError(data.reason.errors?.firstOrNull()?.message))
            }
        }
    }

    private fun mapToTranslateResponse(response: AndroidTransliterateQuery.Transliterate?): TransliterateResponse {
        return TransliterateResponse(
                givenName = response?.transliteratedText?.get(0).orEmpty(),
                lastName = response?.transliteratedText?.get(1).orEmpty()
        )
    }
}
