package com.marriott.mrt.network.monitoring.api

/**
 * The supported export format for transactions file exports.
 */
enum class ExportFormat(val extension: String) {
    /** LOG Format with txt extension */
    LOG("txt"),

    /** HAR format with har extension */
    HAR("har"),
}
