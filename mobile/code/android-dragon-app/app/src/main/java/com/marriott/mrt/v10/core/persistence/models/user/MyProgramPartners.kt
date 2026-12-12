package com.marriott.mrt.v10.core.persistence.models.user

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel

@Entity
data class MyProgramPartners(
        @PrimaryKey val altCustomerId: String,
        val relationships: List<Relationship>?,
        val cobrandPartners: List<CoBrandPartner>?
) : BaseModel(currentModelVersion = 1) {
    companion object {
        private const val UBER_RELATIONSHIP_CODE = "UBER"
        private const val STARBUCKS_RELATIONSHIP_CODE = "USSBUX"
    }

    fun isUberLinked(): Boolean {
        return this.relationships?.any {
            it.relationshipTypeCode == UBER_RELATIONSHIP_CODE
        } ?: false
    }

    fun isStarbucksLinked(): Boolean {
        return this.relationships?.any {
            it.relationshipTypeCode == STARBUCKS_RELATIONSHIP_CODE
        } ?: false
    }

    fun hasCoBrandPartners(): Boolean = this.cobrandPartners.isNullOrEmpty().not()
}

data class Relationship(
        val relationshipId: String,
        val relationshipTypeCode: String,
        val relatedEntityId: String,
)

data class CoBrandPartner(
        val code: String,
        val description: String,
        val label: String? = null
)
