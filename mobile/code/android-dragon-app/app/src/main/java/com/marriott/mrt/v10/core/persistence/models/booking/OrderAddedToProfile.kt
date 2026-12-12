package com.marriott.mrt.v10.core.persistence.models.booking

/**
 * A nav arg sent to the trips
 * page to determine if a guest
 * reservation was added to a user's
 * profile
 *
 * SUCCESS - guest reservation added successfully
 * FAILURE - guest reservation was not added successfully
 * NONE - no guest reservation was added (no action)
 */
enum class OrderAddedToProfile {
    SUCCESS, FAILURE, NONE
}
