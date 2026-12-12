package com.marriott.mrt.v10.core.persistence.models.ambassador

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import kotlinx.parcelize.Parcelize

@Entity
data class AmbassadorPersonalInfoModel(
        @PrimaryKey val customerId: String,
        val preferredName: String? = null,
        val partner: String? = null,
        val industryOccupation: IndustryOccupation? = null,
        val pets: List<Pet>?,
        val children: List<Children>?
) : BaseModel(currentModelVersion = 1) {
    data class IndustryOccupation(val value: String, val code: String)

    @Parcelize
    data class Children(val name: String, val age: Int? = null) : Parcelable

    @Parcelize
    data class Pet(val name: String, val type: PetType?, val travelWithPet: TravelsWithPet?) : Parcelable

    @Parcelize
    data class PetType(val code: String, val value: String) : Parcelable

    @Parcelize
    data class TravelsWithPet(val code: String, val value: String) : Parcelable
}
