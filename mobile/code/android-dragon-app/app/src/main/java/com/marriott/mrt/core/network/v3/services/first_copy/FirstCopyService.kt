package com.marriott.mrt.core.network.v3.services.first_copy

import com.marriott.mrt.core.network.v3.services.first_copy.request.FirstCopyConsumerRequest
import com.marriott.mrt.core.network.v3.services.first_copy.request.FirstCopyReservationRequest
import com.marriott.mrt.core.network.v3.services.first_copy.response.FirstCopyResponse
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * API interface for managing First Copy services for Great Landing Project
 */
interface FirstCopyService {
    /**
     * This method is called before the API call is made to book a trip, when the device locale set to CN.
     * For Great Landing
     * @param body
     */
    @POST("/firstcopy/resv")
    suspend fun postFirstCopyReservation(@Body body: FirstCopyReservationRequest): FirstCopyResponse

    /**
     * This method is called before the API call is made to Enrol the new user, when the device locale set to CN.
     * For Great Landing
     * @param body
     */
    @POST("/firstcopy/loyl")
    suspend fun postFirstCopyConsumer(@Body body: FirstCopyConsumerRequest): FirstCopyResponse

}
