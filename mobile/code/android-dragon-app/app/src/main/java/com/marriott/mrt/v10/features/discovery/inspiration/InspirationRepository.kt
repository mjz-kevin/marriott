package com.marriott.mrt.v10.features.discovery.inspiration

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.util.toDefaultBaseUrlIfNeeded
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.persistence.models.dem.DEMModel
import com.marriott.mrt.v10.core.repositories.dem.DEMContentRepository
import com.marriott.mrt.v10.core.repositories.dem.DEMCustomizeContentRepository
import com.marriott.mrt.v10.core.repositories.dem.DEMParameter
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.discovery.inspiration.daily_poster.PosterTargetResponse
import com.marriott.mrt.v10.features.discovery.inspiration.daily_poster.page.PosterItem
import com.marriott.mrt.v10.features.discovery.inspiration.destination_cards.DestinationCardContent
import com.marriott.mrt.v10.features.discovery.inspiration.destination_cards.DestinationTargetResponse
import com.marriott.mrt.v10.features.discovery.inspiration.merchandising_cards.MerchandisingContent
import com.marriott.mrt.v10.features.discovery.inspiration.merchandising_cards.MerchandisingTargetResponse
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InspirationRepository @Inject constructor(
        private val demRepository: DEMContentRepository,
        private val demCustomizeRepository: DEMCustomizeContentRepository,
        private val dateResolver: MRTDateResolver
) {
    val tag: String? by lazy { InspirationRepository::class.simpleName }

    private val _inspirationResponsesStateFlow: MutableStateFlow<LoadingState<List<InspirationBaseTargetResponse>>> =
            MutableStateFlow(LoadingState.Loading())
    val inspirationResponsesStateFlow = _inspirationResponsesStateFlow.asStateFlow()

    suspend fun refreshInspirationContent(demList: List<DEMParameter>) {
        _inspirationResponsesStateFlow.emit(LoadingState.Loading())
        val models = try {
            demRepository.getDynamicContentFromNetwork(demList)
        } catch (_: CancellationException) {
            return
        }
        val responses = if (models == null) {
            emptyList()
        } else {
            ArrayList(processDEMModels(models, demList).values)
        }
        val inspirationResponses = processFallback(responses)
        _inspirationResponsesStateFlow.emit(LoadingState.Success(inspirationResponses))
    }

    suspend fun showLoading() {
        _inspirationResponsesStateFlow.emit(LoadingState.Loading())
    }

    private fun processFallback(list: List<InspirationBaseTargetResponse>): List<InspirationBaseTargetResponse> {
        var merchandisingTargetResponse: MerchandisingTargetResponse? = null
        var destinationTargetResponse: DestinationTargetResponse? = null
        var posterTargetResponse: PosterTargetResponse? = null
        list.forEach {
            when (it) {
                is MerchandisingTargetResponse -> merchandisingTargetResponse = it.fallbackIfInvalid {
                    buildFallbackMerchandisingResponse(it)
                }

                is DestinationTargetResponse -> destinationTargetResponse = it.fallbackIfInvalid {
                    buildFallbackDestinationResponse(it)
                }

                is PosterTargetResponse -> posterTargetResponse = it.fallbackIfInvalid {
                    buildFallbackPosterResponse(it)
                }
            }
        }
        // still need to use fallback data if response not exist
        return listOf(
                merchandisingTargetResponse ?: buildFallbackMerchandisingResponse(),
                destinationTargetResponse ?: buildFallbackDestinationResponse(),
                posterTargetResponse ?: buildFallbackPosterResponse()
        )
    }

    private fun buildFallbackMerchandisingResponse(
            original: MerchandisingTargetResponse? = null
    ): MerchandisingTargetResponse {
        val jsonElement = demCustomizeRepository.loadSourceContent(
                TargetMbox.Discover.INSPIRATION_MERCHANDISING.localResourceId
        )
        val contentList = demCustomizeRepository.parseSourceContent<MerchandisingContent>(
                jsonElement
        )
        return MerchandisingTargetResponse(
                adobeTargetKey = original?.adobeTargetKey ?: TargetMbox.Discover.INSPIRATION_MERCHANDISING.mbox,
                sourceSystem = original?.sourceSystem,
                sourceIdentifier = original?.sourceIdentifier.orEmpty(),
                contentList = contentList.withDefaultImageBaseUrl()
        )
    }

    private fun buildFallbackDestinationResponse(
            original: DestinationTargetResponse? = null
    ): DestinationTargetResponse {
        val jsonElement = demCustomizeRepository.loadSourceContent(
                TargetMbox.Discover.INSPIRATION_DESTINATION.localResourceId
        )
        val contentList = demCustomizeRepository.parseSourceContent<DestinationCardContent>(jsonElement)
        return DestinationTargetResponse(
                adobeTargetKey = original?.adobeTargetKey ?: TargetMbox.Discover.INSPIRATION_DESTINATION.mbox,
                sourceSystem = original?.sourceSystem,
                sourceIdentifier = original?.sourceIdentifier.orEmpty(),
                contentList = contentList.withDefaultImageBaseUrl()
        )
    }

    private fun buildFallbackPosterResponse(
            original: PosterTargetResponse? = null
    ): PosterTargetResponse {
        val jsonElement = demCustomizeRepository.loadSourceContent(
                TargetMbox.Discover.INSPIRATION_DAILY_POSTER.localResourceId
        )
        val contentList = demCustomizeRepository.parseSourceContent<PosterItem>(jsonElement)
        val dayOfMonth = LocalDate.now(ZoneId.systemDefault()).dayOfMonth
        return PosterTargetResponse(
                adobeTargetKey = original?.adobeTargetKey ?: TargetMbox.Discover.INSPIRATION_DAILY_POSTER.mbox,
                sourceSystem = original?.sourceSystem,
                sourceIdentifier = original?.sourceIdentifier.orEmpty(),
                contentList = contentList
                        ?.withDefaultImageBaseUrl()
                        ?.map { posterItem ->
                            // since only one record in fallback data, so update the day to today
                            posterItem.copy(dayOfMonth = dayOfMonth)
                        }
        )
    }

    private suspend fun processDEMModels(
            demModels: List<DEMModel>?,
            demParameters: List<DEMParameter>,
    ): Map<String, InspirationBaseTargetResponse> = withContext(Dispatchers.Default) {
        val map = LinkedHashMap<String, InspirationBaseTargetResponse>()
        demModels?.forEach { demModel ->
            TLogger.d(tag, "TARGET KEY ${demModel.adobeTargetKey}")

            demParameters
                    .find { demParameter ->
                        demParameter.targetName == demModel.adobeTargetKey
                    }
                    ?.let { demParameter ->
                        // convert demModel to inspiration response
                        try {
                            val inspirationTargetResponse = when (demModel.adobeTargetKey) {
                                TargetMbox.Discover.INSPIRATION_MERCHANDISING.mbox -> MerchandisingTargetResponse.toMerchandisingTargetResponse(
                                        demModel
                                )

                                TargetMbox.Discover.INSPIRATION_DESTINATION.mbox -> DestinationTargetResponse.toDestinationTargetResponse(
                                        demModel
                                )

                                TargetMbox.Discover.INSPIRATION_DAILY_POSTER.mbox -> PosterTargetResponse.toPosterTargetResponse(
                                        demModel
                                )

                                else -> return@let
                            }

                            inspirationTargetResponse.filterInvalidData()?.let {
                                map[demModel.adobeTargetKey] = it
                            }
                        } catch (e: Exception) {
                            CrashReporter.logWarning(
                                    title = "inspiration response parse error",
                                    message = "mobx name: ${demModel.adobeTargetKey}, error: ${e.message}",
                            )
                        }
                    }
        }
        map
    }

    private fun InspirationBaseTargetResponse?.filterInvalidData(): InspirationBaseTargetResponse? {
        val currentTime = System.currentTimeMillis()
        return this?.let {
            when (this) {
                is MerchandisingTargetResponse -> {
                    val unfilteredContentList = contentList
                    // Every merchandisingContent has a list of MerchandisingCardItem, need to go through every card item
                    // Every MerchandisingContent contains only valid MerchandisingCardItem
                    val filteredContentList = unfilteredContentList?.map { merchandisingContent ->
                        merchandisingContent.copy(
                                // content is the List<MerchandisingCardItem>, filter invalid items
                                content = merchandisingContent.content?.filterNot { merchandisingCardItem ->
                                    val expirationDate = merchandisingCardItem.expirationDate.parseOfferExpirationDate()
                                    expirationDate != null && expirationDate < currentTime
                                }
                        )
                    }
                    copy(contentList = filteredContentList)
                }

                is DestinationTargetResponse -> {
                    val unfilteredContentList = contentList
                    val filteredContentList = unfilteredContentList?.map { destinationCardContent ->
                        destinationCardContent.copy(
                                content = destinationCardContent.content?.filterNot { destinationCardItem ->
                                    val expirationDate = destinationCardItem.expirationDate.parseOfferExpirationDate()
                                    expirationDate != null && expirationDate < currentTime
                                }
                        )
                    }
                    copy(contentList = filteredContentList)
                }

                is PosterTargetResponse -> this

                else -> null
            }
        }
    }

    private fun String?.parseOfferExpirationDate(): Long? {
        return this?.let { offerExpiration ->
            try {
                dateResolver.getDateFormatter(R.string.DEM_CONTENT_EXPIRATION_TIMESTAMP).parse(offerExpiration)?.time
            } catch (e: Exception) {
                null
            }
        }
    }

    @JvmName("merchandisingWithDefaultImageBaseUrl")
    private fun List<MerchandisingContent>?.withDefaultImageBaseUrl(): List<MerchandisingContent>? =
            this?.map { merchandisingContent ->
                merchandisingContent.copy(
                        content = merchandisingContent.content?.map { cardItem ->
                            cardItem.copy(image = cardItem.image?.toDefaultBaseUrlIfNeeded())
                        },
                )
            }

    @JvmName("destinationWithDefaultImageBaseUrl")
    private fun List<DestinationCardContent>?.withDefaultImageBaseUrl(): List<DestinationCardContent>? =
            this?.map { destinationContent ->
                destinationContent.copy(
                        content = destinationContent.content?.map { cardItem ->
                            cardItem.copy(
                                    backgroundImage = cardItem.backgroundImage?.toDefaultBaseUrlIfNeeded(),
                                    cells = cardItem.cells?.map { cellItem ->
                                        cellItem.copy(image = cellItem.image?.toDefaultBaseUrlIfNeeded())
                                    },
                            )
                        },
                )
            }

    @JvmName("posterWithDefaultImageBaseUrl")
    private fun List<PosterItem>?.withDefaultImageBaseUrl(): List<PosterItem>? =
            this?.map { posterItem ->
                posterItem.copy(image = posterItem.image?.toDefaultBaseUrlIfNeeded())
            }

}
