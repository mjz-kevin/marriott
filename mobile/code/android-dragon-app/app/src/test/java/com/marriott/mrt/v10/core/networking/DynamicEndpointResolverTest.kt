package com.marriott.mrt.v10.core.networking

import com.marriott.mrt.core.config.AppConfig
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.v10.core.config.EndpointConstants
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.junit.Assert.assertEquals
import org.junit.Test
import java.net.URI

class DynamicEndpointResolverTest : MarriottBaseTest() {

    private val featureFlagRepository: FeatureFlagRepository = mockk()
    private val configRepository: ConfigRepository = mockk()

    /** IO scope matches app wiring so resolve work is not trapped on the single test thread. */
    private val testApplicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Test
    fun `when flag disabled static app config endpoints are used`() {
        every {
            featureFlagRepository.getFeatureFlagState(FeatureFlagEntry.MRT_DYNAMIC_HOST_FEATURE)
        } returns false

        val resolver = DynamicEndpointResolver(
            featureFlagRepository,
            configRepository,
            testApplicationScope,
        )
        assertEquals(AppConfig.DSAP_API_BASE_URL, resolver.dsapBaseUrl())
        assertEquals(AppConfig.MRT_GQL_ENDPOINT, resolver.gqlEndpoint())
    }

    @Test
    fun `when dynamic host is blank static app config endpoints are used`() {
        stubFlagOn()
        coEvery { configRepository.getDynamicHostUrl() } returns "   "

        val resolver = DynamicEndpointResolver(
            featureFlagRepository,
            configRepository,
            testApplicationScope,
        )
        assertEquals(AppConfig.DSAP_API_BASE_URL, resolver.dsapBaseUrl())
        assertEquals(AppConfig.MRT_GQL_ENDPOINT, resolver.gqlEndpoint())
        coVerify(exactly = 1) { configRepository.getDynamicHostUrl() }
    }

    @Test
    fun `when dynamic host is valid eapi and gql use same host`() {
        stubFlagOn()
        coEvery { configRepository.getDynamicHostUrl() } returns "https://dynamic-host.example.com"

        val resolver = DynamicEndpointResolver(
            featureFlagRepository,
            configRepository,
            testApplicationScope,
        )
        assertEquals("https://dynamic-host.example.com", resolver.dsapBaseUrl())
        assertEquals(
            "https://dynamic-host.example.com${EndpointConstants.GQL.GQL_PATH}",
            resolver.gqlEndpoint()
        )
        assertEquals("dynamic-host.example.com", URI.create(resolver.dsapBaseUrl()).host.orEmpty())
        assertEquals("dynamic-host.example.com", URI.create(resolver.gqlEndpoint()).host.orEmpty())
        coVerify(exactly = 1) { configRepository.getDynamicHostUrl() }
    }

    private fun stubFlagOn() {
        every {
            featureFlagRepository.getFeatureFlagState(FeatureFlagEntry.MRT_DYNAMIC_HOST_FEATURE)
        } returns true
    }
}
