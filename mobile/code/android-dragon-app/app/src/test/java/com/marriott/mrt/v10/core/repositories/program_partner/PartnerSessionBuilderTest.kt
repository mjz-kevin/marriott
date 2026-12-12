package com.marriott.mrt.v10.core.repositories.program_partner

import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.RetrofitEndpoint
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.v10.core.dependency_injection.NetworkEndpointModule
import com.marriott.mrt.v10.core.networking.program_partner.PartnerSessionService
import com.marriott.mrt.v10.core.networking.program_partner.ciam_response.PartnerSessionRedirectResponse
import com.marriott.mrt.v10.core.networking.program_partner.session_response.PartnerSessionResponse
import com.marriott.mrt.v10.core.networking.program_partner.session_response.SonderSessionResponse
import com.marriott.mrt.v10.core.repositories.signin.SignInRepository
import com.marriott.mrt.v10.features.web.seamless_auth.SeamlessAuthPartner
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import kotlinx.coroutines.test.runTest
import okhttp3.Headers.Companion.headersOf
import okhttp3.ResponseBody
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import retrofit2.Retrofit
import java.util.UUID
import javax.inject.Named

class PartnerSessionBuilderTest : MarriottBaseBuilderTest<PartnerSessionBuilder>() {
    @Named(NetworkEndpointModule.PARTNER_ENDPOINT)
    private val partnerSessionEndpoint: RetrofitEndpoint = mockk(relaxed = true)

    @Named(NetworkEndpointModule.MCOM_ENDPOINT)
    private val mcomSessionEndpoint: RetrofitEndpoint = mockk(relaxed = true)

    @Named(NetworkEndpointModule.QRV_CORPORATE_ENDPOINT)
    private val qrvCorporateSessionEndpoint: RetrofitEndpoint = mockk(relaxed = true)

    @Named(NetworkEndpointModule.MIDIDI_ENDPOINT)
    private val miDidiSessionEndpoint: RetrofitEndpoint = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)
    private val signInRepository: SignInRepository = mockk(relaxed = true)
    private val retrofit = mockk<Retrofit>()
    private val partnerSessionService = mockk<PartnerSessionService>()

    override fun builderProvider(): PartnerSessionBuilder = PartnerSessionBuilder(
        authManager = authManager,
        partnerSessionEndpoint = partnerSessionEndpoint,
        mcomSessionEndpoint = mcomSessionEndpoint,
        qrvCorporateSessionEndpoint = qrvCorporateSessionEndpoint,
        miDidiSessionEndpoint = miDidiSessionEndpoint,
        signInRepository = signInRepository
    )

    override fun setup() {
        super.setup()
        setupBuilder()
        mockkObject(SeamlessAuthPartner.HVMB)
        mockkObject(SeamlessAuthPartner.SONDER)
        coEvery { partnerSessionEndpoint.retrofitAdapter() } returns retrofit
        coEvery { partnerSessionEndpoint.service<PartnerSessionService>() } returns partnerSessionService
    }

    override fun tearDown() {
        unmockkAll()
        super.tearDown()
    }

    @Test
    fun `given builder is initialized when partner session is called for HVMB then verify GQL Success Response`() {
        //given
        setupPartnerSessionApiResponse(isHVMBSession = true)
        setupBuilder()

        runTest {
            //when
            val result = builder.buildPartnerSession(
                SeamlessAuthPartner.HVMB,
                ""
            )

            //then
            result.verifySuccess()
        }
    }

    @Test
    fun `given builder is initialized when partner session is called for SONDER then verify GQL Success Response`() {
        //given
        setupPartnerSessionApiResponse(isHVMBSession = false)
        setupBuilder()

        runTest {
            //when
            val result = builder.buildPartnerSession(
                SeamlessAuthPartner.SONDER,
                ""
            )

            //then
            result.verifySuccess()
        }
    }

    @Test
    fun `given builder is initialized when partner session is called for HVMB then verify GQL Error Response`() {
        //given
        setupPartnerSessionApiResponse(isHVMBSession = true)
        setupBuilder()

        runTest {
            //when
            val result = builder.buildPartnerSession(
                SeamlessAuthPartner.HVMB,
                ""
            ) as? Either.Failure

            //then
            result?.verifyError()
        }
    }

    @Test
    fun `given builder is initialized when authenticate user for partner is called then verify GQL Success Response`() {
        //given
        setupAuthenticateUserPartnerApiResponse()
        setupBuilder()

        runTest {
            //when
            val result = builder.buildAuthenticateUserForPartner(
                requestUri = "requestUri",
                seamlessAuthPartner = SeamlessAuthPartner.HVMB
            )

            //then
            result.verifySuccess()
        }
    }

    private fun setupAuthenticateUserPartnerApiResponse() {
        every { authManager.accessToken } returns "accessToken"
        mockkStatic(UUID::class)
        val fixedTraceId = "f1ef22d8-f23d-4787-976d-42901a831508"
        every { UUID.randomUUID().toString() } returns fixedTraceId
        val partnerSessionRedirectResponse =
            PartnerSessionRedirectResponse(
                redirectUri = "redirect_uri",
                authCode = "authorization_code",
                state = "state"
            )
        coEvery {
            partnerSessionService.authenticateUserForPartnerSession(
                fixedTraceId, requestUri = "requestUri", clientId = "hvmi", accessToken = "accessToken"
            )
        } returns Response.success(
            partnerSessionRedirectResponse,
            headersOf(
                "location", "location"
            )
        )
    }

    private fun setupPartnerSessionApiResponse(success: Boolean = true, isHVMBSession: Boolean) {
        if (success) {
            val partnerSessionResponse = PartnerSessionResponse(
                requestUri = "requestUri",
                expiresIn = 9999
            )
            val sonderSessionResponse = SonderSessionResponse(
                requestUri = "requestUri",
                expiresIn = 9999,
                clientId = "sonder"
            )
            if (isHVMBSession) {
                coEvery {
                    partnerSessionService.getHvmbSession(any(), any())
                } returns Response.success(partnerSessionResponse)
            } else {
                coEvery {
                    partnerSessionService.getSonderSession(any(), any())
                } returns Response.success(sonderSessionResponse)
            }
        } else {
            coEvery {
                partnerSessionService.getHvmbSession("traceId", channel = "MOBILE")
            } throws HttpException(
                Response.error<PartnerSessionResponse>(400, mockk<ResponseBody>(relaxed = true))
            )
        }
    }
}
