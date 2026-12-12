package com.marriott.mrt.core.network.services.config.response

import com.google.gson.annotations.SerializedName

/**
 * The elite benefits welcome gift content returned in [ContentResponse].
 *
 * @property welcomeGiftMessageKeys the benefit type a guest is eligible for based on property and rewards level
 * @property welcomeGiftMessageStrings the user-facing welcome gift message for a given benefit type
 */
class WelcomeGiftContentResponse {
    @SerializedName("Welcome_Gift_Message_Keys")
    val welcomeGiftMessageKeys: HashMap<String, String>? = null

    @SerializedName("Welcome_Gift_Message_Strings")
    val welcomeGiftMessageStrings: HashMap<String, String>? = null
}
