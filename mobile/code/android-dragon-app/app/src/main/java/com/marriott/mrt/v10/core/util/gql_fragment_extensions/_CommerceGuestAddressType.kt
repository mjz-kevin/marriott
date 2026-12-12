package com.marriott.mrt.v10.core.util.gql_fragment_extensions

import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceGuestAddressType

private const val HOME_ADDRESS_TYPE_CODE = "H"
private const val BUSINESS_ADDRESS_TYPE_CODE = "B"

/**
 * Maps guest address type to address type code used in trips and modify flows.
 * When no mapping is available, return the rawValue
 */
fun CommerceGuestAddressType.toAddressTypeCode(): String = when (this) {
    CommerceGuestAddressType.HOME -> HOME_ADDRESS_TYPE_CODE
    CommerceGuestAddressType.BUSINESS -> BUSINESS_ADDRESS_TYPE_CODE
    CommerceGuestAddressType.DESTINATION,
    CommerceGuestAddressType.OTHER,
    CommerceGuestAddressType.UNKNOWN__ -> this.rawValue
}
