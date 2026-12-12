package com.marriott.mrt.v10.core.persistence.models.folio

data class FolioModel(
        val id: String,
        val rewardsNumber: String,
        val startDate: String?,
        val endDate: String?,
        val tripsItemBasicInformation: List<TripsBasicInformation>,
        val accommodations: List<Accommodations>?,
        val splits: List<Splits>?
)

data class TripsBasicInformation(
        val id: String = "",
        val confirmationNumber: String,
        val cancellationNumber: String = "",
        val startDate: String?,
        val endDate: String?,
        val creationDate: String?,
        val groupNumber: String = ""
)

data class Accommodations(
        val startDate: String?,
        val endDate: String?,
        val roomNumber: String,
        val amount: Amount
)

data class Splits(
        val totalCharges: Amount,
        val totalCredits: Amount,
        val items: List<Items>
)

data class Items(
        var transactionDate: String,
        var type: String,
        var description: String,
        var reference: String,
        val amount: Amount
)

data class Amount(
        val originCurrency: String,
        val originValue: Double,
        val originValueDecimalPoint: Int,
        val localeCurrency: String,
        val localeValue: Double,
        val localeValueDecimalPoint: Int
)
