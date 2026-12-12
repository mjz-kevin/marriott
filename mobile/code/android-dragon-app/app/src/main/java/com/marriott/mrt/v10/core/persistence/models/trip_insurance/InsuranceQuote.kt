package com.marriott.mrt.v10.core.persistence.models.trip_insurance

/**
 * Model used to populate Travel Insurance
 * section in Review Reservation Screen
 */
data class InsuranceQuote(
        val header: String?,
        val bullet1: String?,
        val bullet2: String?,
        val bullet3: String?,
        val optIn: String,
        val optOut: String,
        val disclaimer: String,
        val planAndPricingUrl: String,
        val insuranceProduct: InsuranceProduct? = null
)

/**
 * Trip Insurance product returned by Allianz (ecommerce) API
 * whether customer opts in or opts out of the insurance
 */
data class InsuranceProduct(
        val supplierCode: String,
        val quoteId: String,
        val productType: String,
        val productCode: String,
        val productName: String,
        val externalCode: String,
        val offerId: String,
        val premiumPrice: String,
        val cxId: String,
        val responseId: String,
        val pricingModelCode: String,
        val pricingModelDescription: String,
        val planAndPriceDetailUrl: String
)
