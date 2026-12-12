package com.marriott.mrt.v10.core.persistence.models.booking

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel

/**
 * Model used to display individual rate types model details.
 *
 * @param isDisplayed - Boolean flag that determines if the rate type should be displayed.
 *                      This flag is toggled when the user adds/deletes rates from their search.
 */
@Entity(indices = [Index(value = ["code", "customerId", "locale"], unique = true)])
data class RateTypeModel(
        val code: String,
        val displayName: String,
        val expiredCode: String = "",
        val displayPriority: DisplayPriority = MEDIUM_PRIORITY,
        val locale: String = "",
        val customerId: String = "",
        var isDefault: Boolean = false,
        var isDisplayed: Boolean = true,
        @PrimaryKey(autoGenerate = true) val id: Int = 0,
) : BaseModel(currentModelVersion = 2) {

    /**
     * Returns true if the user has manually entered this special rate.
     */
    fun isUserAddedRateCode(): Boolean = displayPriority == 1

    /**
     * Returns a Pair corresponding to this rate
     *      <UI friendly rate name, cluster code>
     */
    fun toNameCodePair(): Pair<String, String> = Pair(displayName, code)
}

typealias DisplayPriority = Int

const val HIGH_PRIORITY: DisplayPriority = 0
const val MEDIUM_PRIORITY: DisplayPriority = 1
const val LOW_PRIORITY: DisplayPriority = 2
