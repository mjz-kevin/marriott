package com.marriott.mrt.v10.features.loyalty.sub_features.nudges.annual_elite_program.view_model

sealed class AnnualEliteProgramEvent {
    object DismissDialog : AnnualEliteProgramEvent()
    object PromotionAndOffersClicked : AnnualEliteProgramEvent()
    data class CreditCardClicked(val url: String) : AnnualEliteProgramEvent()
    data class LearnMoreClicked(val url: String) : AnnualEliteProgramEvent()
}
