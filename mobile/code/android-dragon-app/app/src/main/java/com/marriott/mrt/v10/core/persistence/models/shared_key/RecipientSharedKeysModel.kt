package com.marriott.mrt.v10.core.persistence.models.shared_key

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel

/**
 * Data model to hold the recipient's SharedKeyStatus
 *
 * @property recipientSharedKeyPrimaryKey - the SQLite primary key, do not modify
 * @property sharedKeys the list of [RecipientSharedKey] in this model.
 * @property count the number of shared keys
 */
@Entity
data class RecipientSharedKeysModel(
        @PrimaryKey val recipientSharedKeyPrimaryKey: String = "RecipientSharedKeysModel",
        val sharedKeys: List<RecipientSharedKey>,
        val count: Int
) : BaseModel(currentModelVersion = 1) {

    override fun equals(other: Any?): Boolean {
        return other is RecipientSharedKeysModel &&
                other.hashCode() == this.hashCode() &&
                other.modelUpdateTime == this.modelUpdateTime
    }

    override fun hashCode(): Int {
        var result = recipientSharedKeyPrimaryKey.hashCode()
        result = 31 * result + sharedKeys.hashCode()
        result = 31 * result + count
        return result
    }
}
