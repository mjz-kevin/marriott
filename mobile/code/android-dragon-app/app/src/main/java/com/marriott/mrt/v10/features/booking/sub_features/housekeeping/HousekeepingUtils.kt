package com.marriott.mrt.v10.features.booking.sub_features.housekeeping

import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.booking.HousekeepingSelectionModel
import com.marriott.mrt.v10.core.persistence.models.booking.ReservationModel
import com.marriott.mrt.v10.core.persistence.models.reservation.RoomAddOn
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.util.DTTUtils
import com.marriott.mrt.v10.core.util.date.MRTDateResolverImpl
import com.marriott.mrt.v10.core.util.date.formatMs
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.common.RoomPreferenceCategory
import com.marriott.mrt.v10.model.property.HousekeepingType
import com.marriott.mrt.v10.model.property.PropertyHousekeepingModel
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Class to encapsulate some shared Housekeeping business logic.
 */
class HousekeepingUtils constructor(
        private val propertyRepository: PropertyRepository,
        private val contentResolver: MRTContentResolver
) {

    companion object {
        private val dateFormatter by lazy {
            SimpleDateFormat(MRTDateResolverImpl.API_DATE_FORMAT, Locale.getDefault())
        }
    }

    /**
     * Initializes the user's housekeeping selections
     * in the BookingModel (if not already there) based on the default
     * from the property's housekeeping plan, if supported.
     */
    suspend fun initHousekeepingSelections(
            propertyCode: String,
            numberOfRooms: Int,
            reservation: ReservationModel
    ): HousekeepingSelectionModel? =
            if (reservation.housekeeping == null) {
                // check if property supports housekeeping
                val housekeepingType = propertyRepository.getHousekeeping(propertyCode).observeProperty()
                        .filterTerminalValues().first().value()?.getHousekeepingType()

                housekeepingType?.let { hkType ->
                    // set default preferences based on housekeeping plan type defaults
                    val selections = initializeSelections(numberOfRooms, hkType)
                    HousekeepingSelectionModel(hkType, selections)
                }
            } else {
                null
            }

    /**
     * The user's housekeeping selections for all the room(s) that are a part of their reservation.
     * Maximum size is same as maximum number of rooms that can be booked with one reservation.
     * [com.marriott.mrt.v10.features.booking.sub_features.rooms_and_guests.view_model.RoomsAndGuestsViewModel.MAX_NUM_ROOMS]
     */
    private fun initializeSelections(numberOfRooms: Int, hkType: HousekeepingType) =
            mutableListOf<Boolean>().apply {
                for (i in 0 until numberOfRooms) {
                    add(hkType.defaultSelection)
                }
            }

    /**
     * Transforms the list of room add-ons from the cart response for UI display.
     * If this property does NOT support housekeeping, then the add-on list is untouched.
     *
     * Currently this is used to transform the valid Housekeeping add-ons returned from the cart
     * into user friendly, room preferences for display on the Preferences section.
     * [com.marriott.mrt.v10.model.property.PropertyHousekeepingModel.PLAN_A_OPT_OUT_ID]
     * [com.marriott.mrt.v10.model.property.PropertyHousekeepingModel.PLAN_B_OPT_IN_ID]
     *
     * Fake add-ons will be added to the list in order to display the default Housekeeping selection
     * based on the property's plan type. This is required because default housekeeping selections
     * are not sent to the api and so will not be displayed otherwise.
     * [com.marriott.mrt.v10.model.property.PropertyHousekeepingModel.PLAN_A_OPT_IN_ID_FAKE]
     * [com.marriott.mrt.v10.model.property.PropertyHousekeepingModel.PLAN_B_OPT_OUT_ID_FAKE]
     *
     * https://marriott.invisionapp.com/overview/Housekeeping-Phase-1-App-Designs-ckyxptfxi022q01yld3ata628/screens/65432012
     */
    fun adjustHousekeepingAddOnsForDisplay(
            addOns: List<RoomAddOn>,
            housekeepingType: HousekeepingType?,
            numberOfRooms: Int,
            startDate: String,
            endDate: String,
            isACRS: Boolean = false
    ): List<RoomAddOn> {
        // ensure we have the HousekeepingType, else return same list untouched
        val type = housekeepingType ?: return addOns

        // iterate over add-ons by room
        val addOnsToDisplay = mutableListOf<RoomAddOn>()
        val roomGroup = addOns.groupBy { it.ordinal }

        for (roomNumber in 1..numberOfRooms) {
            roomGroup[roomNumber.toString()]?.let { room ->
                var housekeepingAddOnFound = false
                room.map { addOn ->
                    when {
                        isHouseKeepingAddOn(addOn.id) && housekeepingAddOnFound -> {
                            // ignore because there shouldn't be more than one housekeeping add-on per room
                        }

                        isHouseKeepingAddOn(addOn.id) -> {
                            // add a transformed housekeeping add-on with the desired copy for UI
                            val transformed = getHousekeepingAddOn(
                                    type = type,
                                    roomNumber = roomNumber,
                                    isAccept = isHouseKeepingAcceptAddOn(addOn.id)
                                            ?: type.defaultSelection,
                                    startDate = startDate,
                                    endDate = endDate,
                                    isACRS = isACRS
                            )
                            addOnsToDisplay.add(transformed)
                            housekeepingAddOnFound = true
                        }

                        else -> {
                            // this is not a housekeeping add-on, proceed as normal with it
                            addOnsToDisplay.add(addOn)
                        }
                    }
                }

                if (!housekeepingAddOnFound) {
                    // no housekeeping add-ons found in this room, add a fake one
                    addFakeHousekeepingAddOn(addOnsToDisplay, type, roomNumber, startDate, endDate)
                }
            } ?: run {
                // no add-ons in this room, so add a fake housekeeping add on
                addFakeHousekeepingAddOn(addOnsToDisplay, type, roomNumber, startDate, endDate)
            }
        }

        return addOnsToDisplay
    }

    /**
     * Generates the Housekeeping Add-Ons based on the Plan Type offered at the property, if available.
     * This is used for the Cart request and does NOT include the fake add-ons used for display.
     */
    fun getApiReadyAddOns(booking: BookingModel): List<RoomAddOn> {
        booking.reservation.housekeeping?.let { housekeeping ->
            return housekeeping.selections.mapIndexed { index, isAccept ->
                getHousekeepingAddOn(
                        type = housekeeping.type,
                        roomNumber = index + 1,
                        isAccept = isAccept,
                        startDate = dateFormatter.formatMs(booking.search.startDate),
                        endDate = dateFormatter.formatMs(booking.search.endDate),
                        isACRS = DTTUtils.isPropertyACRS(booking.roomRate.uxlMigrationStatusHeader.getOrDefault())
                )
            }.mapNotNull {
                // removes the fake add-ons
                if (it.isFakeHouseKeepingAddOn()) null else it
            }
        }
        // no add-ons needed if housekeeping is not supported by this property
        return emptyList()
    }

    /**
     * Manually generates a Housekeeping Add-On with the real or fake ID.
     * This is needed to display the add-ons on ReviewRes.
     * https://marriott.invisionapp.com/overview/Housekeeping-Phase-1-App-Designs-ckyxptfxi022q01yld3ata628/screens/65432012
     *
     * TODO: APP-41395 - Clean up the ACRS logic after DTT migration is complete
     */
    private fun getHousekeepingAddOn(
            type: HousekeepingType,
            roomNumber: Int,
            isAccept: Boolean,
            startDate: String,
            endDate: String,
            isACRS: Boolean = false
    ): RoomAddOn {
        val housekeepingId = when {
            isAccept && isACRS -> type.dttOptInId
            isAccept && !isACRS -> type.optInId
            !isAccept && isACRS -> type.dttOptOutId
            else -> type.optOutId
        }

        return RoomAddOn(
                id = housekeepingId,
                ordinal = roomNumber.toString(),
                description = if (isAccept) {
                    contentResolver.getString(R.string.HOUSEKEEPING_PREFERENCE_ACCEPT_ADD_ON_NAME)
                } else {
                    contentResolver.getString(R.string.HOUSEKEEPING_PREFERENCE_DECLINE_ADD_ON_NAME)
                },
                categoryCode = RoomPreferenceCategory.HOUSEKEEPING.id,
                categoryDescription = RoomPreferenceCategory.HOUSEKEEPING.name,
                statusCode = null, // housekeeping prefs should always be shown as NOT guaranteed
                statusDescription = null,
                startDate = startDate,
                endDate = endDate
        )
    }

    /**
     * Adds a fake Housekeeping Add-On to this list with the default selection based on the plan type.
     */
    private fun addFakeHousekeepingAddOn(
            list: MutableList<RoomAddOn>,
            type: HousekeepingType,
            roomNumber: Int,
            startDate: String,
            endDate: String
    ) {
        val defaultFakeAddOn = getHousekeepingAddOn(type, roomNumber, type.defaultSelection, startDate, endDate)
        list.add(defaultFakeAddOn)
    }

    /**
     * @return whether this is a real housekeeping add-on one or not.
     */
    private fun RoomAddOn.isFakeHouseKeepingAddOn(): Boolean =
            this.id == PropertyHousekeepingModel.PLAN_A_OPT_IN_ID_FAKE ||
                    this.id == PropertyHousekeepingModel.PLAN_B_OPT_OUT_ID_FAKE

    /**
     * @return whether this housekeeping add-on is an Accept or Decline. Returns null if this is NOT a housekeeping add-on.
     */
    private fun isHouseKeepingAcceptAddOn(id: String): Boolean? = when (id) {
        PropertyHousekeepingModel.PLAN_A_OPT_IN_ID_FAKE, PropertyHousekeepingModel.PLAN_B_OPT_IN_ID, PropertyHousekeepingModel.DTT_PLAN_B_OPT_IN_ID -> true
        PropertyHousekeepingModel.PLAN_A_OPT_OUT_ID, PropertyHousekeepingModel.PLAN_B_OPT_OUT_ID_FAKE, PropertyHousekeepingModel.DTT_PLAN_A_OPT_OUT_ID -> false
        else -> null
    }
}

/**
 * @return whether if the add-on is a housekeeping one or not.
 */
fun isHouseKeepingAddOn(id: String): Boolean = PropertyHousekeepingModel.HOUSEKEEPING_ADD_ONS_IDS.contains(id)
