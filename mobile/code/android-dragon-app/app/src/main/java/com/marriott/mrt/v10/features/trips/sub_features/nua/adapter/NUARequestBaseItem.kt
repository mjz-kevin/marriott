package com.marriott.mrt.v10.features.trips.sub_features.nua.adapter

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback

/**
 * Base class for room items shown on the NUA Request Flow.
 */
abstract class NUARequestBaseItem(
        val nuaRequestAction: NUARequestActions
) : GenericItem() {

    override fun getItemActionCallback() = nuaRequestAction

    private val _imageUrl = MutableLiveData<String>()
    val imageUrl: LiveData<String> = _imageUrl

    private val _roomDetails = MutableLiveData<String>()
    val roomDetails: LiveData<String> = _roomDetails

    /**
     * Image Url to be shown
     */
    fun setImageUrl(url: String) {
        _imageUrl.value = url
    }

    /**
     * room Details to be shown.
     */
    fun setRoomDetails(roomDetails: String) {
        _roomDetails.value = roomDetails
    }

    interface NUARequestActions : GenericItemActionCallback {
        fun viewUpgradeRoomDetails(roomTypeId: String)
        fun viewCurrentRoomDetails()
    }
}
