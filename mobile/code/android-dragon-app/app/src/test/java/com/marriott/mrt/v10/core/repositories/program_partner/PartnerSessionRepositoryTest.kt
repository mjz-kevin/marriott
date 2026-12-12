package com.marriott.mrt.v10.core.repositories.program_partner

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.daos.hvmb.PartnerSessionDao
import com.marriott.mrt.v10.core.persistence.daos.hvmb.PartnerSessionRedirectDao
import com.marriott.mrt.v10.core.persistence.models.hvmb.PartnerSessionRedirect
import com.marriott.mrt.v10.core.repositories.MRTModelStateManager
import com.marriott.mrt.v10.features.web.seamless_auth.SeamlessAuthPartner
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Test

class PartnerSessionRepositoryTest : MarriottBaseTest() {
    private val partnerSessionBuilder: PartnerSessionBuilder = mockk(relaxed = true)
    private val partnerSessionDao: PartnerSessionDao = mockk(relaxed = true)
    private val partnerSessionRedirectDao: PartnerSessionRedirectDao = mockk(relaxed = true)
    private val mrtModelStateManager: MRTModelStateManager = mockk(relaxed = true)

    private fun getPartnerSessionRepository() =
            PartnerSessionRepository(
                    partnerSessionBuilder,
                    partnerSessionDao,
                    partnerSessionRedirectDao,
                    mrtModelStateManager
            )

    @Test
    fun `GIVEN repository initialized and PartnerSessionRedirect is Model not cached WHEN getRedirectUri called THEN return a successful PartnerSessionRedirect model from builder`() {
        val modelLambdaCapture = slot<() -> Flow<PartnerSessionRedirect>>()
        val builderLambdaCapture =
                slot<suspend (PartnerSessionRedirect?) -> Either<PartnerSessionRedirect, ApiError>>()
        val persistLambdaCapture = slot<suspend (PartnerSessionRedirect) -> Unit>()

        val expected = setupPartnerSessionRedirect()
        val repository = getPartnerSessionRepository()

        runTest {
            //when
            repository.getRedirectUri("requestUri", seamlessAuthPartner = SeamlessAuthPartner.HVMB)

            coVerify {
                mrtModelStateManager.mrtModelState(
                        model = capture(modelLambdaCapture),
                        modelBuilder = capture(builderLambdaCapture),
                        persist = capture(persistLambdaCapture),
                        cacheKey = any<String>()
                )
            }

            modelLambdaCapture.captured.invoke().firstOrNull() isEqualTo null
            builderLambdaCapture.captured.invoke(expected) isEqualTo Either.Success(expected)
            persistLambdaCapture.captured.invoke(expected) isEqualTo Unit
        }
    }

    @Test
    fun `GIVEN repository initialized and PartnerSessionRedirect is Model cached WHEN getRedirectUri called THEN return PartnerSessionRedirect model from Room`() {
        val modelLambdaCapture = slot<() -> Flow<PartnerSessionRedirect>>()
        val builderLambdaCapture =
                slot<suspend (PartnerSessionRedirect?) -> Either<PartnerSessionRedirect, ApiError>>()
        val persistLambdaCapture = slot<suspend (PartnerSessionRedirect) -> Unit>()

        val expected = setupPartnerSessionRedirect(cached = true)
        val repository = getPartnerSessionRepository()

        runTest {
            //when
            repository.getRedirectUri("requestUri", seamlessAuthPartner = SeamlessAuthPartner.HVMB)

            coVerify {
                mrtModelStateManager.mrtModelState(
                        model = capture(modelLambdaCapture),
                        modelBuilder = capture(builderLambdaCapture),
                        persist = capture(persistLambdaCapture),
                        cacheKey = any<String>()
                )
            }

            modelLambdaCapture.captured.invoke().firstOrNull() isEqualTo expected
            coVerify(exactly = 0) {
                builderLambdaCapture.captured.invoke(expected)
                persistLambdaCapture.captured.invoke(expected)
            }
        }
    }

    @Test
    fun `GIVEN repository initialized WHEN signOut() called THEN delete all partner sessions`() {
        val repository = getPartnerSessionRepository()
        runTest {
            repository.signOut()
            coVerify {
                partnerSessionDao.deleteAllPartnerSessions()
                partnerSessionRedirectDao.deleteAllPartnerRedirectUris()
            }
        }
    }

    private fun setupPartnerSessionRedirect(
            cached: Boolean = false,
            apiError: ApiError? = null
    ): PartnerSessionRedirect {
        val partnerSessionRedirect = DataDefaults.defaultData<PartnerSessionRedirect>()

        coEvery { partnerSessionRedirectDao.getPartnerRedirectUri() } returns
                if (cached) {
                    flowOf(
                            partnerSessionRedirect
                    )
                } else {
                    flowOf(null)
                }

        if (!cached) {
            coEvery {
                partnerSessionBuilder.buildAuthenticateUserForPartner(
                        requestUri = "requestUri",
                        seamlessAuthPartner = SeamlessAuthPartner.HVMB
                )
            } returns if (apiError == null) {
                Either.Success(partnerSessionRedirect)
            } else {
                Either.Failure(apiError)
            }

            coEvery { partnerSessionRedirectDao.deleteAllPartnerRedirectUris() } returns Unit

            coEvery { partnerSessionRedirectDao.insert(partnerSessionRedirect) } returns Unit
        }
        return partnerSessionRedirect
    }
}
