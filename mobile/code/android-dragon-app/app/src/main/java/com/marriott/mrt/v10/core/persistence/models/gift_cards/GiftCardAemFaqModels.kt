package com.marriott.mrt.v10.core.persistence.models.gift_cards

import com.google.gson.annotations.SerializedName

/* Sample FAQs response structure
{
    "FAQList" : {
        "items" : [ {
        "question" : "Do Marriott GiftCards expire?",
        "answer" : {
            "html" : "<p>No, Marriott GiftCards never expire. If you have a Promotional eGift Card, the expiration date is on the face of the card.</p>",
            "markdown" : "No, Marriott GiftCards never expire. If you have a Promotional eGift Card, the expiration date is on the face of the card.\n\n",
            "plaintext" : "No, Marriott GiftCards never expire. If you have a Promotional eGift Card, the expiration date is on the face of the card."
        }
        "category" : ["faq:gift-card"],
        "order" : 3,
        "_variation" : "master"
        } ]
    }
}
*/

/**
 * Model class to represent GiftCard FAQs response
 * @property faqsResponse, FAQList in response
 */
data class GiftCardAemFaqResponseModel(
    @SerializedName("FAQList") val faqsResponse: GiftCardAemFaqModels
)

/**
 * Model class to represent items in response
 * @property faqItems, items in FAQList i.e. list of question and answers
 */
data class GiftCardAemFaqModels(
    @SerializedName("items") val faqItems: List<GiftCardAemFaqModel>
)

/**
 * Model class to represent FAQ item
 * @property question
 * @property answer, answer in three different formats coming from AEM
 * @property order
 */
data class GiftCardAemFaqModel(
    @SerializedName("question") val question: String,
    @SerializedName("answer") val answer: GiftCardAemFaqAnswerModel,
    @SerializedName("order") val order: Int
)

/**
 * Model class to represent FAQ answers
 * @property html
 * @property markDown
 * @property plainText
 */
data class GiftCardAemFaqAnswerModel(
    @SerializedName("html") val html: String,
    @SerializedName("markdown") val markDown: String,
    @SerializedName("plaintext") val plainText: String
)
