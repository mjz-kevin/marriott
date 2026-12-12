package com.marriott.mrt.v10.core.repositories.user

import com.apollographql.apollo3.api.Optional
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidFolioQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidFoliosQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.FolioAccommodations
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.FolioBasicInformation
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.FolioSplit
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.FolioSplitItem
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.MonetaryAmountValues
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.FolioInput
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.networking.graphql_services.services.UserGQLService
import com.marriott.mrt.v10.core.persistence.models.folio.Accommodations
import com.marriott.mrt.v10.core.persistence.models.folio.Amount
import com.marriott.mrt.v10.core.persistence.models.folio.FolioModel
import com.marriott.mrt.v10.core.persistence.models.folio.Items
import com.marriott.mrt.v10.core.persistence.models.folio.Splits
import com.marriott.mrt.v10.core.persistence.models.folio.TripsBasicInformation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GQLFolioBuilder @Inject constructor(
        private val userGQLService: UserGQLService
) {

    /**
     * Return a single folio wrapped in a list.
     *
     * UXL returns an array of folio but the actual API returns a single item in the array.
     *
     * @param rewardsNumber member rewards number
     * @param startDate start date of folio stay
     * @param endDate end date of folio stay
     * @param propertyId the property id of folio
     * @return the list with single folio if successful, else error
     */
    suspend fun buildFolio(
            rewardsNumber: String,
            startDate: String,
            endDate: String,
            propertyId: String
    ): Either<List<FolioModel>, ApiError> = withContext(Dispatchers.IO) {
        val input = FolioInput(
                rewardsNumber = Optional.presentIfNotNull(rewardsNumber),
                startDate = Optional.presentIfNotNull(startDate),
                endDate = Optional.presentIfNotNull(endDate),
                propertyId = Optional.presentIfNotNull(propertyId)
        )

        when (val data = userGQLService.fetchFolio(input)) {
            is Either.Success -> {
                Either.Success(
                        mapFolioResponseToFolios(rewardsNumber, data.value.response)
                )
            }

            is Either.Failure -> {
                Either.Failure(data.reason.toApiError())
            }
        }
    }

    /**
     * Return multiple folios.
     *
     * @param rewardsNumber member rewards number
     * @param startDate start date of folio stay
     * @param endDate end date of folio stay
     * @param propertyId the property id of folio
     * @return the folios if successful, else error
     */
    suspend fun buildFolios(
            rewardsNumber: String,
            startDate: String,
            endDate: String,
            propertyId: String
    ): Either<List<FolioModel>, ApiError> = withContext(Dispatchers.IO) {
        val input = FolioInput(
                rewardsNumber = Optional.presentIfNotNull(rewardsNumber),
                startDate = Optional.presentIfNotNull(startDate),
                endDate = Optional.presentIfNotNull(endDate),
                propertyId = Optional.presentIfNotNull(propertyId)
        )

        when (val data = userGQLService.fetchFolios(input)) {
            is Either.Success -> {
                Either.Success(
                        mapFoliosResponseToFolios(
                                rewardsNumber,
                                data.value.response?.folios?.onFolioConnection?.edges
                        )
                )
            }

            is Either.Failure -> {
                Either.Failure(data.reason.toApiError())
            }
        }
    }

    private fun mapFolioResponseToFolios(
            rewardsNumber: String,
            folioResponse: AndroidFolioQuery.Data?
    ): List<FolioModel> {
        val folio = folioResponse?.folio
        val informationList = folio?.basicInformation?.map { it?.folioBasicInformation }
        val firstBasicInformation = informationList?.firstOrNull()
        val accommodations = folio?.accomodations?.map { it?.folioAccommodations }
        val splits = folio?.splits?.map { it?.folioSplit }

        return listOf(
                toFolioModel(
                        id = folio?.id,
                        rewardsNumber = rewardsNumber,
                        firstBasicInformation = firstBasicInformation,
                        informationList = informationList,
                        accommodations = accommodations,
                        splits = splits
                )
        )
    }

    private fun mapFoliosResponseToFolios(
            rewardsNumber: String,
            foliosResponse: List<AndroidFoliosQuery.Edge>?
    ): List<FolioModel> {
        return foliosResponse?.map { folio ->
            val informationList = folio.basicInformation?.map { it?.folioBasicInformation }
            val firstBasicInformation = informationList?.firstOrNull()
            val accommodations = folio.accomodations?.map { it?.folioAccommodations }
            val splits = folio.splits?.map { it?.folioSplit }

            toFolioModel(
                    id = folio.id,
                    rewardsNumber = rewardsNumber,
                    firstBasicInformation = firstBasicInformation,
                    informationList = informationList,
                    accommodations = accommodations,
                    splits = splits
            )
        } ?: emptyList()
    }

    private fun toFolioModel(
            id: String?,
            rewardsNumber: String,
            firstBasicInformation: FolioBasicInformation?,
            informationList: List<FolioBasicInformation?>?,
            accommodations: List<FolioAccommodations?>?,
            splits: List<FolioSplit?>?
    ): FolioModel {
        return FolioModel(
                id = id.getOrDefault("0"),
                rewardsNumber = rewardsNumber,
                startDate = firstBasicInformation?.startDate as? String,
                endDate = firstBasicInformation?.endDate as? String,
                tripsItemBasicInformation = getBasicInformationList(informationList),
                accommodations = getAccommodationsList(accommodations),
                splits = getSplitsList(splits)
        )
    }

    private fun getAccommodationsList(accommodations: List<FolioAccommodations?>?): List<Accommodations> {
        val accommodationsList = mutableListOf<Accommodations>()
        accommodations?.forEach { accommodation ->
            accommodationsList.add(
                    Accommodations(
                            startDate = accommodation?.startDate as? String,
                            endDate = accommodation?.endDate as? String,
                            roomNumber = accommodation?.roomNumber.getOrDefault(),
                            amount = getAmount(accommodation?.amount?.monetaryAmountValues)
                    )
            )
        }
        return accommodationsList
    }

    private fun getBasicInformationList(informationList: List<FolioBasicInformation?>?): List<TripsBasicInformation> {
        val basicInformationList = mutableListOf<TripsBasicInformation>()
        informationList?.forEach { information ->
            basicInformationList.add(
                    TripsBasicInformation(
                            confirmationNumber = information?.confirmationNumber.getOrDefault(),
                            startDate = information?.startDate as? String,
                            endDate = information?.endDate as? String,
                            creationDate = information?.creationDate as? String,
                            groupNumber = information?.groupNumber.getOrDefault()
                    )
            )
        }
        return basicInformationList
    }

    private fun getSplitsList(splits: List<FolioSplit?>?): List<Splits> {
        val splitsList = mutableListOf<Splits>()
        splits?.forEach { split ->
            splitsList.add(
                    Splits(
                            totalCharges = getCharges(split?.charges?.monetaryAmountValues),
                            totalCredits = getCredits(split?.credits?.monetaryAmountValues),
                            items = getItemList(
                                    split?.items?.map { it?.folioSplitItem }
                            )
                    )
            )
        }
        return splitsList
    }

    private fun getItemList(items: List<FolioSplitItem?>?): List<Items> {
        val itemList = mutableListOf<Items>()
        items?.forEach { item ->
            itemList.add(
                    Items(
                            transactionDate = item?.transactionDate as String,
                            type = item.type.getOrDefault(),
                            description = item.description.getOrDefault(),
                            reference = item.reference.getOrDefault(),
                            amount = getSplitAmount(item.amount?.monetaryAmountValues)
                    )
            )
        }
        return itemList
    }

    private fun getAmount(amount: MonetaryAmountValues?): Amount {
        return Amount(
                originCurrency = amount?.origin?.currency.getOrDefault(),
                originValue = amount?.origin?.value.getOrDefault().toDouble(),
                originValueDecimalPoint = amount?.origin?.valueDecimalPoint.getOrDefault(),
                localeCurrency = amount?.locale?.currency.getOrDefault(),
                localeValue = amount?.locale?.value.getOrDefault().toDouble(),
                localeValueDecimalPoint = amount?.locale?.valueDecimalPoint.getOrDefault()
        )
    }

    private fun getSplitAmount(amount: MonetaryAmountValues?): Amount {
        return Amount(
                originCurrency = amount?.origin?.currency.getOrDefault(),
                originValue = amount?.origin?.value.getOrDefault().toDouble(),
                originValueDecimalPoint = amount?.origin?.valueDecimalPoint.getOrDefault(),
                localeCurrency = amount?.locale?.currency.getOrDefault(),
                localeValue = amount?.locale?.value.getOrDefault().toDouble(),
                localeValueDecimalPoint = amount?.locale?.valueDecimalPoint.getOrDefault()
        )
    }

    private fun getCharges(charges: MonetaryAmountValues?): Amount {
        return Amount(
                originCurrency = charges?.origin?.currency.getOrDefault(),
                originValue = charges?.origin?.value.getOrDefault().toDouble(),
                originValueDecimalPoint = charges?.origin?.valueDecimalPoint.getOrDefault(),
                localeCurrency = charges?.locale?.currency.getOrDefault(),
                localeValue = charges?.locale?.value.getOrDefault().toDouble(),
                localeValueDecimalPoint = charges?.locale?.valueDecimalPoint.getOrDefault()
        )
    }

    private fun getCredits(credits: MonetaryAmountValues?): Amount {
        return Amount(
                originCurrency = credits?.origin?.currency.getOrDefault(),
                originValue = credits?.origin?.value.getOrDefault().toDouble(),
                originValueDecimalPoint = credits?.origin?.valueDecimalPoint.getOrDefault(),
                localeCurrency = credits?.locale?.currency.getOrDefault(),
                localeValue = credits?.locale?.value.getOrDefault().toDouble(),
                localeValueDecimalPoint = credits?.locale?.valueDecimalPoint.getOrDefault()
        )
    }
}
