package com.marriott.mrt.v10.core.persistence.models.room_product

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.booking.PaymentInfoModel
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProduct
import com.marriott.mrt.v10.core.persistence.models.reservation.RoomAddOn

/***
 * Contains some "extra" information about a specific room product.
 *
 * UXL: TODO: APP-28528 - DEEPA DTT UXL productById
 *     - HotelRoomAvailableAddOns
 *     - HotelRoomAcceptedPaymentMethod
 *
 * From products.available-add-ons:
 * @param addOns - the available add-ons that the user can select with this room product
 *                  ex. P8 = pet-friendly room
 *
 * From products.accepted-payment-methods:
 * @param paymentInfo - contains info about the accepted payment card types for this hotel
 *                      used for EAPI for all new and modify bookings. Used for DTT for only
 *                      non critical modify for all others use payment info from the cart.
 */
@Entity
data class ProductExtrasModel(
        @PrimaryKey val productId: String,
        val addOns: List<RoomAddOn>,
        // Add emptyList; Required for DTT; Too many places to add for non-dtt.
        val nonRoomProducts: List<NonRoomProduct> = emptyList(),
        val paymentInfo: PaymentInfoModel
) : BaseModel(currentModelVersion = 1)
