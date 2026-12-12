package com.marriott.mrt.v10.core.config

const val DEFAULT_CMS_SLUG = "master"

private const val CMS_SLUG_MAX_LENGTH = 64
private val CMS_SLUG_PATTERN = Regex("^[a-zA-Z0-9_-]{1,$CMS_SLUG_MAX_LENGTH}$")

/**
 * Known CMS GraphQL environments. Host overrides must match one of these endpoints so
 * debug settings (and SharedPreferences editors) cannot point the app at an arbitrary server.
 */
enum class CmsEnvironment(
    val label: String,
    val endpoint: String,
) {
    DEV("DEV", EndpointConstants.CMS.DEV),
    TEST("TEST", EndpointConstants.CMS.TEST),
    STG("STG", EndpointConstants.CMS.STG),
    PERF("PERF", EndpointConstants.CMS.PERF),
    PROD("PROD", EndpointConstants.CMS.PROD);

    companion object {
        fun fromEndpoint(endpoint: String?): CmsEnvironment? =
            entries.firstOrNull { it.endpoint == endpoint }

        fun isAllowedHost(host: String?): Boolean = fromEndpoint(host) != null

        fun isValidSlug(slug: String?): Boolean {
            val trimmed = slug?.trim().orEmpty()
            return trimmed.matches(CMS_SLUG_PATTERN)
        }
    }
}
