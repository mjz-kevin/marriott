package com.marriott.mrt.v10.utils

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.MRTModelState
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf

/**
 * Utility that will quickly stub out a model state and the observe function so that the caller can
 * simply stub out repository with this value:
 * every { userRepository.rewards } returns mockCustomerModelStateSuccess(defaultData())
 */
fun <T> mockCustomerModelStateSuccess(
        toReturn: T,
): MRTCustomerModelState<T> {
    val mockedMS: MRTCustomerModelState<T> = mockk()
    every { mockedMS.observe(any(), any()) } returns flowOf(LoadingState.Success(toReturn))
    return mockedMS
}

/**
 * Utility that will quickly stub out a model state and the observe function so that the caller can
 * simply stub out repository with this value:
 * every { userRepository.rewards } returns mockModelStateSuccess(defaultData())
 */
fun <T> mockModelStateSuccess(
        toReturn: T
): MRTModelState<T> {
    val mockedMS: MRTModelState<T> = mockk()
    every { mockedMS.observe(any(), any()) } returns flowOf(LoadingState.Success(toReturn))
    return mockedMS
}

/**
 * Utility that will quickly stub out a model state and the observe function so that the caller can
 * simply stub out repository with this value:
 * every { userRepository.rewards } returns mockModelStateError()
 */
fun <T> mockModelStateError(
        apiError: ApiError? = null
): MRTModelState<T> {
    val mockedMS: MRTModelState<T> = mockk()
    every {
        mockedMS.observe(any(), any())
    } returns flowOf(
            LoadingState.Error(error = apiError ?: ApiError("general error"))
    )
    return mockedMS
}

/**
 * Utility that will quickly stub out a model state and the observe function so that the caller can
 * simply stub out repository with this value:
 * every { userRepository.rewards } returns mockCustomerModelStateError()
 */
fun <T> mockCustomerModelStateError(
        apiError: ApiError? = null,
): MRTCustomerModelState<T> {
    val mockedMS: MRTCustomerModelState<T> = mockk()
    every {
        mockedMS.observe(any(), any())
    } returns flowOf(
            LoadingState.Error(error = apiError ?: ApiError("general error"))
    )

    return mockedMS
}
