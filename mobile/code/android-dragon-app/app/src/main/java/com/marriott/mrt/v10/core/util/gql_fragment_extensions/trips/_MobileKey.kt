package com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips

import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidRecipientSharedMobileKey
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.v10.core.persistence.models.trips.SharedKeyInfoModel
import com.marriott.mrt.v10.core.repositories.shared_key.toSharedKeyStatus

/**
 * Maps an [AndroidRecipientSharedMobileKey] GraphQL fragment to a [SharedKeyInfoModel].
 *
 * Returns `null` if the key status cannot be resolved to a valid [SharedKeyStatus][com.marriott.mrt.v10.core.persistence.models.shared_key.SharedKeyStatus].
 *
 * @return a [SharedKeyInfoModel] representing the shared mobile key recipient, or `null`
 */
fun AndroidRecipientSharedMobileKey.toSharedKeyInfo() =
    status?.toSharedKeyStatus()?.let { keyStatus ->
        SharedKeyInfoModel(
            recipientNickName = recipient?.nickName.orEmpty(),
            recipientGivenName = recipient?.givenName.orEmpty(),
            recipientSurname = recipient?.surName.orEmpty(),
            sharedKeyToken = token.orEmpty(),
            sharedKeyStatus = keyStatus,
            sharedKeyDownloaded = key?.isKeyDownloaded.getOrFalse()
        )
    }
