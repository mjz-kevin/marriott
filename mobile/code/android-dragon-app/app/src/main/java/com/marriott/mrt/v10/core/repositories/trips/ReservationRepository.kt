package com.marriott.mrt.v10.core.repositories.trips

import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.v10.core.persistence.daos.trips.OrderBasicInfoDao
import com.marriott.mrt.v10.core.persistence.daos.trips.OrderDao
import com.marriott.mrt.v10.core.persistence.daos.trips.OrderDetailsDao
import com.marriott.mrt.v10.core.persistence.daos.trips.ReservationBasicInfoDao
import com.marriott.mrt.v10.core.persistence.daos.trips.ReservationDetailsDao
import com.marriott.mrt.v10.core.persistence.daos.trips.ReservationMobileKeyInfoDao
import com.marriott.mrt.v10.core.persistence.daos.trips.ReservationStayInfoDao
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.ModelUpdateTime
import com.marriott.mrt.v10.core.persistence.models.addDefaultModelData
import com.marriott.mrt.v10.core.persistence.models.trips.OrderBasicInfo
import com.marriott.mrt.v10.core.persistence.models.trips.OrderDetails
import com.marriott.mrt.v10.core.persistence.models.trips.OrderModel
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationDetails
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationMobileKeyInfo
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationStayInfo
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripUpdateType
import com.marriott.mrt.v10.core.repositories.CACHE_EXP_FIFTEEN_MINUTES
import com.marriott.mrt.v10.core.repositories.CACHE_EXP_NONE
import com.marriott.mrt.v10.core.repositories.ExpiryPolicy
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.MRTModelStateManager
import com.marriott.mrt.v10.core.repositories.cachePolicyFifteenMinutes
import com.marriott.mrt.v10.core.repositories.cachePolicyNoExpire
import com.marriott.mrt.v10.core.repositories.cachePolicyTenMinutes
import com.marriott.mrt.v10.core.repositories.expiryCheckCachePolicy
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.features.trips.common.extensions.baseModels
import com.marriott.mrt.v10.features.trips.common.util.TripUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Default policies for [ReservationRepository].
 */
private val expirePolicy = cachePolicyNoExpire
private val orderRefreshPolicy = cachePolicyFifteenMinutes
private val reservationRefreshPolicy = cachePolicyTenMinutes

/**
 * This observer should only be used when retrieving Active/Canceled orders for a user.
 */
fun <T : BaseModel> MRTCustomerModelState<T>.observeOrders(): Flow<LoadingState<T>> =
    observe(expirePolicy, orderRefreshPolicy)

/**
 * This observer should only be used when retrieving a reservation information.
 * e.g. [ReservationStayInfo] [ReservationMobileKeyInfo]
 */
fun <T : BaseModel> MRTCustomerModelState<T>.observeStayReservationInfo(): Flow<LoadingState<T>> =
    observe(expirePolicy, reservationRefreshPolicy)

/**
 * Observes a single [OrderModel] with cache policies that validate ALL child
 * entities ([OrderDetails], [OrderBasicInfo], and each [ReservationBasicInfo]).
 */
fun MRTCustomerModelState<OrderModel>.observeOrderDetails(): Flow<LoadingState<OrderModel>> {
    val orderDetailsExpirePolicy: ExpiryPolicy<OrderModel> = {
        expiryCheckCachePolicy(it.baseModels(), CACHE_EXP_NONE)
    }
    val orderDetailsRefreshPolicy: ExpiryPolicy<OrderModel> = {
        expiryCheckCachePolicy(it.baseModels(), CACHE_EXP_FIFTEEN_MINUTES)
    }
    return observe(orderDetailsExpirePolicy, orderDetailsRefreshPolicy)
}

/**
 * Observes a single [ReservationDetails] with cache policies that validate ALL child
 * entities ([ReservationBasicInfo], [ReservationStayInfo], and [ReservationMobileKeyInfo]).
 */
fun MRTCustomerModelState<ReservationDetails>.observeReservationDetails(): Flow<LoadingState<ReservationDetails>> {
    val resDetailsExpirePolicy: ExpiryPolicy<ReservationDetails> = {
        expiryCheckCachePolicy(it.baseModels(), CACHE_EXP_NONE)
    }
    val resDetailsRefreshPolicy: ExpiryPolicy<ReservationDetails> = {
        expiryCheckCachePolicy(it.baseModels(), CACHE_EXP_FIFTEEN_MINUTES)
    }
    return observe(resDetailsExpirePolicy, resDetailsRefreshPolicy)
}

/**
 * Repository that provides accessors for Order
 */
@Singleton
class ReservationRepository @Inject constructor(
    private val orderDao: OrderDao,
    private val orderDetailsDao: OrderDetailsDao,
    private val orderBasicDao: OrderBasicInfoDao,
    private val reservationBasicInfoDao: ReservationBasicInfoDao,
    private val reservationDetailsDao: ReservationDetailsDao,
    private val reservationStayInfoDao: ReservationStayInfoDao,
    private val reservationMobileKeyInfoDao: ReservationMobileKeyInfoDao,
    private val reservationDetailsBuilder: ReservationDetailsBuilder,
    private val reservationStayInfoBuilder: ReservationStayInfoBuilder,
    private val reservationMobileKeyInfoBuilder: ReservationMobileKeyInfoBuilder,
    private val ordersBuilder: OrdersBuilder,
    private val orderDetailsBuilder: OrderDetailsBuilder,
    private val mrtModelStateManager: MRTModelStateManager
) {

    /**
     * Retrieves a list of orders based on the provided [TripStatus].
     */
    fun getOrders(
        status: TripStatus
    ): MRTCustomerModelState<List<OrderBasicInfo>> = mrtModelStateManager.mrtCustomerModelStateList(
        model = {
            val isActive = status == TripStatus.ACTIVE
            orderBasicDao.getOrders(isActive = isActive)
        },
        modelBuilder = { _, customerId ->
            ordersBuilder.build(status, customerId)
        },
        persist = { list ->
            updateOrders(isActive = status == TripStatus.ACTIVE, list)
        },
        cacheKey = "${status.name} Orders",
        sort = {
            it.sortedBy { basicInfo ->
                try {
                    LocalDate.parse(basicInfo.startDate, DateTimeFormatter.ISO_LOCAL_DATE)
                        .toEpochDay()
                } catch (_: DateTimeParseException) {
                    LocalDate.now().toEpochDay()
                }
            }
        }
    )

    /**
     * Retrieves detailed information about a specific order using its primary confirmation number.
     */
    fun getOrderDetails(
        confirmationNumber: String,
        propertyCode: String? = null
    ): MRTCustomerModelState<OrderModel> = mrtModelStateManager.mrtCustomerModelStateNoBase(
        model = { customerId ->
            orderDao.getOrder(
                customerId = customerId,
                confirmationNumber = confirmationNumber
            )
        },
        modelBuilder = { existingModel, customerId ->
            orderDetailsBuilder.build(
                confirmationNumber = confirmationNumber,
                customerId = customerId,
                propertyCode = propertyCode,
                existingModel = existingModel
            )
        },
        persist = {
            orderDao.upsertOrder(it)
        },
        cacheKey = "$confirmationNumber OrderModel"
    )

    /**
     * Retrieves detailed information about a specific reservation in an order using its confirmation number.
     */
    fun getReservationDetails(
        confirmationNumber: String,
        propertyCode: String? = null
    ): MRTCustomerModelState<ReservationDetails> = mrtModelStateManager.mrtCustomerModelStateNoBase(
        model = { customerId ->
            reservationDetailsDao.getReservationDetails(
                confirmationNumber = confirmationNumber
            )
        },
        modelBuilder = { existingModel, customerId ->
            reservationDetailsBuilder.build(
                confirmationNumber = confirmationNumber,
                customerId = customerId,
                propertyCode = propertyCode,
                existingModel = existingModel
            )
        },
        persist = {
            reservationDetailsDao.upsertReservationDetails(it)
        },
        cacheKey = "$confirmationNumber ReservationDetails"
    )

    /**
     * Retrieves stay information for the primary reservation associated with the provided [OrderBasicInfo].
     */
    fun getPrimaryStayInfoByOrderBasic(orderBasicInfo: OrderBasicInfo) = getReservationStayInfo(
        confirmationNumber = orderBasicInfo.primaryTripId,
        arrivalDate = orderBasicInfo.startDate,
        propertyCode = orderBasicInfo.propertyCode
    )

    /**
     * Retrieves mobile key information for the primary reservation associated with the provided [OrderBasicInfo].
     */
    fun getReservationMobileKeyInfo(
        confirmationNumber: String,
        arrivalDate: String,
        propertyCode: String
    ): MRTCustomerModelState<ReservationMobileKeyInfo> = mrtModelStateManager.mrtCustomerModelState(
        model = { customerId ->
            reservationMobileKeyInfoDao.getReservationMobileKeyInfo(confirmationNumber)
        },
        modelBuilder = { existingModel, _ ->
            reservationMobileKeyInfoBuilder.build(
                confirmationNumber = confirmationNumber,
                deviceId = DeviceUtils.Application.getGuestServiceDeviceId(),
                arrivalDate = arrivalDate,
                propertyCode = propertyCode
            )
        },
        persist = {
            reservationMobileKeyInfoDao.update(it)
        },
        cacheKey = "$confirmationNumber ReservationMobileKeyInfo"
    )

    /**
     * Retrieves OSD stay information for a specific reservation using its confirmation number.
     */
    fun getReservationStayInfo(
        confirmationNumber: String,
        arrivalDate: String,
        propertyCode: String
    ): MRTCustomerModelState<ReservationStayInfo> = mrtModelStateManager.mrtCustomerModelState(
        model = { customerId ->
            reservationStayInfoDao.getReservationStayInfo(confirmationNumber)
        },
        modelBuilder = { existingModel, _ ->
            reservationStayInfoBuilder.build(
                confirmationNumber = confirmationNumber,
                deviceId = DeviceUtils.Application.getGuestServiceDeviceId(),
                arrivalDate = arrivalDate,
                propertyCode = propertyCode,
                existingModel = existingModel
            )
        },
        persist = {
            reservationStayInfoDao.update(it)
        },
        cacheKey = "$confirmationNumber ReservationStayInfo"
    )

    /**
     * Clearing data from database when user signs out
     */
    suspend fun signOut() {
        orderBasicDao.clearBasicOrders()
        orderDetailsDao.clearOrderDetails()
        reservationDetailsDao.clearReservationDetails()
    }

    /**
     * Checks the existing cached trip ids against the current orders retrieved from the API.
     * New orders are stubbed in the [OrderDetails] table for future retrieval.
     * Stale orders that are no longer present in the current orders are removed from the cache.
     * Finally, the current orders are inserted/updated in the [OrderBasicInfo] table.
     *
     * @param isActive Indicates whether the orders are active or canceled.
     * @param currentOrders The list of current orders retrieved from the network.
     */
    private suspend fun updateOrders(isActive: Boolean, currentOrders: List<OrderBasicInfo>) {
        val cachedTripIds = orderBasicDao.getPrimaryTripIds(isActive = isActive).toSet()
        val currentTrips = currentOrders.toSet()
        if (isActive) {
            stubNewOrderDetails(cachedTripIds, currentTrips)
        }
        removeStaleOrders(cachedTripIds, currentTrips)
        orderBasicDao.insert(currentOrders)
    }

    /**
     * When receiving new basic orders, a [OrderDetails]
     * stub is generated with the orderId, tripId, and uxlMigrationStatus. This allows for retrieval
     * of the entire OrderModel as well as `uxlMigrationStatus` always being up to date.
     */
    private suspend fun stubNewOrderDetails(
        cachedTripIds: Set<String>,
        currentTrips: Set<OrderBasicInfo>
    ) {
        val newTrips = currentTrips.filter { it.primaryTripId !in cachedTripIds }

        val orderDetailStubs = newTrips.map { basicOrder ->
            OrderDetails(
                orderId = basicOrder.orderId,
                primaryTripId = basicOrder.primaryTripId,
                customerId = null,
                numberOfRooms = null,
                fees = null,
                pointsGrandTotal = null,
                grandTotal = null,
                totalTaxes = null,
                uxlMigrationStatus = TripUtils.propertyCodeToMigrationStatus(
                    basicOrder.propertyCode
                ),
            ).addDefaultModelData().apply {
                //The stubs should not be considered for caching, set to be expired.
                modelUpdateTime = ModelUpdateTime(Instant.EPOCH.toEpochMilli())
            }
        }
        orderDetailsDao.insertNewOrderDetails(orderDetailStubs)
    }

    /**
     * Removes any stale orders that are no longer returned from the OrderByStatus call.
     *
     * @param cachedTripIds The previously cached trips ids.
     * @param currentTrips The currently retrieved trips.
     */
    private suspend fun removeStaleOrders(
        cachedTripIds: Set<String>,
        currentTrips: Set<OrderBasicInfo>
    ) {
        val currentIds = currentTrips.map { it.primaryTripId }.toSet()
        val staleIds = cachedTripIds - currentIds

        TLogger.d("***", "STALE ORDERS REMOVED: $staleIds")
        orderBasicDao.deleteByTripIds(staleIds)
        orderDetailsDao.deleteByTripIds(staleIds)
    }

    /**
     * Sets all the trip updates for a given confirmation number to read.
     *
     * @param confirmationNumber - the trip id of the updates to be marked as read.
     */
    suspend fun setReservationUpdatesRead(confirmationNumber: String) = reservationDetailsDao
        .fetchReservationDetails(confirmationNumber)?.let {
            val readUpdates = it.basicInfo.updates.mapValues { updateEntry ->
                val update = updateEntry.value
                update.copy(isRead = true)
            }
            reservationDetailsDao.updateReservationUpdates(confirmationNumber, updates = readUpdates)
        }

    /**
     * Sets the given update type for the given confirmation number to read.
     *
     * @param confirmationNumber - the trip id associated to the update to be marked as read
     * @param tripUpdateType - the specific update type to be marked as read.
     */
    suspend fun setReadForReservationUpdateType(
        confirmationNumber: String,
        tripUpdateType: TripUpdateType
    ) = reservationDetailsDao
        .getReservationDetails(confirmationNumber).first().let { reservationDetails ->
            reservationDetails?.basicInfo?.updates?.get(tripUpdateType)?.copy(isRead = true)
                ?.let { readUpdate ->
                    val updates =
                        reservationDetails.basicInfo.updates.toMutableMap().apply {
                            this[tripUpdateType] = readUpdate
                        }
                    reservationDetailsDao.updateReservationUpdates(
                        confirmationNumber,
                        updates = updates
                    )
                }
        }

    /**
     * Determines if there are any unread updates for the given confirmation number.
     * This does not make any API calls and reads from the Room DB.
     *
     * @param confirmationNumber - the trip id to check for unread updates
     */
    fun hasUnreadReservationUpdate(confirmationNumber: String): Flow<Boolean> = reservationDetailsDao
        .getReservationDetails(
            confirmationNumber = confirmationNumber
        ).map { reservationDetails ->
            val unreadFlags = reservationDetails?.basicInfo?.updates?.values?.map { it.isRead }
            unreadFlags?.contains(false).getOrFalse()
        }

    /**
     * Determines if there are any unread updates for user's active trips.
     * This does not make any API calls and reads from the Room DB.
     */
    fun hasUnreadActiveReservationUpdates(): Flow<Boolean> =
        reservationBasicInfoDao.getActivePrimaryReservationInfos()
            .map { reservationBasicInfos ->
                val updates = reservationBasicInfos.flatMap { info ->
                    info.updates.values.map { it.isRead }
                }
                updates.contains(false)
            }

    /**
     * Get Order details from DB
     */
    suspend fun getOrderDetailsFromDB(confirmationNumber: String) =
        orderDao.getOrder(confirmationNumber)
}
