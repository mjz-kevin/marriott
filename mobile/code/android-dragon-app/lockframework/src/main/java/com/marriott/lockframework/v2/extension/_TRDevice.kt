package com.marriott.lockframework.v2.extension

import com.marriott.lockframework.v2.model.LockInfo
import com.utc.fs.trframework.TRDevice

/**
 * Converts Onity TRDevice to [LockInfo]
 */
fun TRDevice.toLockInfo(): LockInfo = LockInfo(
        name = this.deviceName,
        serialNumber = this.serialNumber,
        batteryStatus = this.brokerBatteryLevel.toString()
)
