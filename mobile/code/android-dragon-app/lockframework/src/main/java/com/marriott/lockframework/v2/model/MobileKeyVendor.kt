package com.marriott.lockframework.v2.model

/**
 * The mobile key vendors supported by the framework
 *
 * @param id - the id associated to the vendor by MPG
 * @param vendorName - the vendor name
 */
enum class MobileKeyVendor(val id: Int, val vendorName: String) {
    SAFLOK(1, "Saflok"),
    VING(2, "Ving"),
    ONITY(3, "Onity");

    companion object {
        private val idMap = values().associateBy(MobileKeyVendor::id)
        fun byId(id: Int): MobileKeyVendor? = idMap[id]
        fun from(name: String?): MobileKeyVendor? {
            return values().find { vendor -> vendor.vendorName.equals(name, ignoreCase = true) }
        }
    }
}
