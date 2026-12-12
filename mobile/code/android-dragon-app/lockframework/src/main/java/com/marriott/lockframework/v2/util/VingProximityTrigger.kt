package com.marriott.lockframework.v2.util

import com.assaabloy.mobilekeys.api.ble.ManualOpeningTrigger
import com.assaabloy.mobilekeys.api.ble.OpeningTriggerAction
import com.assaabloy.mobilekeys.api.ble.OpeningType
import com.assaabloy.mobilekeys.api.ble.Reader
import com.marriott.mrt.core.logging.TLogger

class VingProximityTrigger : ManualOpeningTrigger() {
    override fun onScanReceived(reader: Reader?): OpeningTriggerAction =
            if (reader?.isInProximityRange == true) {
                TLogger.d("MK_Ving_Proximity_Trigger", "Lock in Range")
                OpeningTriggerAction.openReader(reader, OpeningType.PROXIMITY)
            } else {
                OpeningTriggerAction.noOpening()
            }
}
