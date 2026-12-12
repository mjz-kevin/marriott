package com.marriott.lockframework.v2.model

/**
 * Information on the mobile key enabled lock
 *
 * @param name - name of the lock, usually room number
 * @param serialNumber - serial number of the device
 * @param batteryStatus - the battery level for the device from (0-100)
 * @param firmwareVersion - the firmware version of the lock
 */
data class LockInfo(
        val name: String = "",
        val serialNumber: String = "",
        val batteryStatus: String = "",
        val firmwareVersion: String = ""
)
