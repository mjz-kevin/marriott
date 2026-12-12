package com.marriott.mrt.v10.core.persistence.daos.trips

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.marriott.mrt.v10.core.persistence.models.trips.OrderBasicInfo
import com.marriott.mrt.v10.core.persistence.models.trips.OrderDetails
import com.marriott.mrt.v10.core.persistence.models.trips.OrderModel
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationBasicInfo
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationDetails
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationMobileKeyInfo
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationStayInfo
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access [OrderModel] data.
 */
@Dao
interface OrderDao {

    @Transaction
    @Query(
        "SELECT * FROM OrderDetails WHERE customerId = :customerId AND primaryTripId = :confirmationNumber COLLATE NOCASE"
    )
    fun getOrder(customerId: String, confirmationNumber: String): Flow<OrderModel?>

    @Transaction
    @Query(
        "SELECT * FROM OrderDetails WHERE primaryTripId = :confirmationNumber COLLATE NOCASE"
    )
    suspend fun getOrder(confirmationNumber: String): OrderModel?

    @Query("DELETE FROM OrderDetails")
    suspend fun clearOrder()

    @Transaction
    suspend fun upsertOrder(order: OrderModel) {
        upsertOrderDetails(order.details)
        upsertOrderBasicInfo(order.basicInfo)
        upsertReservationDetailsList(order.reservations)
    }

    @Upsert
    suspend fun upsertOrderDetails(orderDetails: OrderDetails)

    @Upsert
    suspend fun upsertOrderBasicInfo(orderBasicInfo: OrderBasicInfo)

    @Upsert
    suspend fun upsertReservationBasicInfo(reservationBasicInfo: ReservationBasicInfo)

    @Upsert
    suspend fun upsertReservationStayInfo(reservationStayInfo: ReservationStayInfo)

    @Upsert
    suspend fun upsertReservationMobileKeyInfo(reservationMobileKeyInfo: ReservationMobileKeyInfo)

    @Transaction
    suspend fun upsertReservationDetailsList(resDetailsList: List<ReservationDetails>) {
        resDetailsList.forEach { reservationDetails ->
            upsertReservationBasicInfo(reservationDetails.basicInfo)
            reservationDetails.stayInfo?.let {
                upsertReservationStayInfo(it)
            }
            reservationDetails.mobileKeyInfo?.let {
                upsertReservationMobileKeyInfo(it)
            }
        }
    }
}
