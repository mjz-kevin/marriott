package com.marriott.mrt.v10.model.property

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel

/**
 * Data model to hold the property policies info.
 */
@Entity
data class PropertyMessagesModel(
        @PrimaryKey
        val propertyCode: String,
        val propertyMessages: List<PropertyMessage>
) : BaseModel(currentModelVersion = 1) {

    /**
     * Get all of the messages with the 'alerts' category joined into a single string separated by
     * new lines. This will return null if there are no alert messages.
     */
    fun getAlertMessages(): String? =
            propertyMessages.filter { propertyMessage ->
                propertyMessage.categories.find { categories ->
                    MESSAGE_KEY.equals(
                            categories.code,
                            true
                    )
                } != null
            }.joinToString(separator = "\n\n") { it.message }.takeIf { it.isNotEmpty() }
}

/**
 * Data class to hold the property message.
 */
data class PropertyMessage(
        val message: String,
        val categories: List<PropertyMessageCategory>
)

/**
 * Data class to hold the category information of a property message.
 */
data class PropertyMessageCategory(
        val code: String,
        val description: String,
        val lookupURL: String
)

const val MESSAGE_KEY = "alerts"
