package com.marriott.mrt.v10.core.networking.graphql_services.core

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidEAARefreshAccessTokenQuery
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.network.interceptors.InterceptorUtils
import com.marriott.mrt.core.network.interceptors.InterceptorUtils.HeaderKeys
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.util.AuthStatus
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.networking.NetworkUtils
import com.marriott.mrt.v10.core.repositories.signin.SignInRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject
import javax.inject.Provider
import javax.inject.Singleton

/**
 * This class implements the behaviour to automatically fetch the new access token if any of the GQL
 * query requires re-authentication
 */
@Singleton
class DSAPRefreshAuthenticator @Inject constructor(
        private val authManager: AuthManager,
        private val signInRepository: Provider<SignInRepository>
) : Authenticator {

    /**
     * This method will be called by OKHttp whenever it receives a 401 HTTP response status code.
     * When called, this method will attempt to use the DSAP refresh token to fetch a new
     * access/bearer token. If that is successful, the request will be modified with the new bearer
     * token value and returned so it can be retried. If the refresh token call fails or if the
     * request with the new token retry fails, this will prompt the user to sign in again and let
     * the 401 error pass through to the app.
     *
     * Note that this method is synchronized to ensure that asynchronous requests that all return a
     * 401 will not kick off multiple refresh token calls. Instead, the requests will pass through
     * this method one at a time. If the first request was able to use the refresh token to get a
     * new token, that new token will be applied to all subsequent requests. If the first request
     * failed to get a new token and the user has been prompted to sign in again, all subsequent
     * requests through here will pass through without needlessly retrying the refresh token call.
     */
    @Suppress("ReturnCount")
    @Synchronized
    override fun authenticate(route: Route?, response: Response): Request? {
        CrashReporter.leaveBreadCrumb(
                currentClass = DSAPRefreshAuthenticator::class.java,
                methodName = "authenticate",
                details = "Authenticator Trigger Hit"
        )

        // if we don't have refresh token, if this request doesn't have a bearer token, or if the
        // user has already been prompted to sign in due to a previous refresh failure then we
        // can't do anything else - let the 401 pass through
        if (authManager.refreshToken.isNullOrEmpty() ||
            !response.request.hasBearerToken() ||
            authManager.signInStatusFlow.value is AuthStatus.SignInRequired
        ) {
            CrashReporter.leaveBreadCrumb(
                    currentClass = DSAPRefreshAuthenticator::class.java,
                    methodName = "authenticate",
                    details = "Authenticator - refresh token is empty"
            )
            return null
        }

        // only retry the call once with the new access token, and there's nothing we can do if the
        // refresh call fails - prompt the user to sign in again and let the 401 pass through to app
        if (response.priorResponse != null || response.request.isEAARefreshAccessTokenRequest()) {
            CrashReporter.leaveBreadCrumb(
                    currentClass = DSAPRefreshAuthenticator::class.java,
                    methodName = "authenticate",
                    details = "Second attempt, forcing sign in"
            )
            requireSignIn()
            return null
        }

        val newRequest: Request? =
                modifyRequestWithNewAccessToken(
                        response.request,
                        signInRepository.get(),
                        authManager
                )
        return if (newRequest == null) {
            // could not modify request with new bearer/access token - require sign in again and
            // return null to let the 401 pass through to app
            requireSignIn()
            null
        } else {
            // request has been modified with a new bearer/access token - return it here to retry call
            newRequest
        }
    }

    /**
     * If we aren't able to use the refresh token to get a new access token, or if after getting the
     * new access token we still receive a 401, then we must ask the user to sign in again.
     */
    private fun requireSignIn() {
        authManager.postSignInStatus(AuthStatus.SignInRequired)
    }
}

/**
 * @return true if this Request is for the AndroidEAARefreshAccessToken GQL Operation
 */
fun Request.isEAARefreshAccessTokenRequest() =
        url.toString().contains(AndroidEAARefreshAccessTokenQuery.OPERATION_NAME, true)

/**
 * This method will return a modified version of the [request] if a new bearer/access token is
 * available to use. If a new bearer/access token that differs from the one in [request] was already
 * fetched, this will use that one. If no new bearer/access token is already available, this will
 * attempt to use the refresh token to fetch a new one via [signInRepository].
 *
 * If [request] does not contain a bearer/access token or if no new bearer/access token could be
 * successfully fetched, this will return null.
 *
 * Note that this method is synchronized to prevent asynchronous network requests from
 * simultaneously using the refresh token to fetch a new bearer/access token, resulting in duplicate
 * network calls and unnecessary backend load. Instead, each request will proceed through one at a
 * time. If the first request already fetched a new bearer/access token, the requests queued behind
 * it will just reuse the new token instead of fetching an additional one from the backend.
 */
@Synchronized
internal fun modifyRequestWithNewAccessToken(
        request: Request,
        signInRepository: SignInRepository,
        authManager: AuthManager
): Request? {
    val authorizationHeader = request.header(HeaderKeys.AUTHORIZATION).orEmpty()
    val bearerToken = NetworkUtils.getAuthorizationBearerToken(authorizationHeader)
    if (bearerToken.isNullOrEmpty()) {
        // this request has no bearer/access token, so there's nothing a refresh token
        // can do to resolve an access issue - return null since there's no modification we
        // can make to the request
        CrashReporter.leaveBreadCrumb(
                currentClass = DSAPRefreshAuthenticator::class.java,
                methodName = "modifyRequestWithNewAccessToken",
                details = "No bearer token found in request - nothing refresh token can do"
        )
        return null
    }

    val refreshTokenLoadingState = if (!authManager.accessToken.equals(bearerToken)) {
        // bearer token has already been updated by a previous request after this request
        // was made - return Success here and apply the new bearer token below
        CrashReporter.leaveBreadCrumb(
                currentClass = DSAPRefreshAuthenticator::class.java,
                methodName = "modifyRequestWithNewAccessToken",
                details = "Access token already updated - continue with call"
        )
        LoadingState.Success(Unit)
    } else if (authManager.signInStatusFlow.value is AuthStatus.SignInRequired) {
        // user has already been prompted to sign in again, likely do to a previously failed
        // refresh token call - avoid duplicate calls and return an error status
        CrashReporter.leaveBreadCrumb(
                currentClass = DSAPRefreshAuthenticator::class.java,
                methodName = "modifyRequestWithNewAccessToken",
                details = "Refresh call previously failed - don't retry"
        )
        LoadingState.Error()
    } else {
        // attempt to get a new bearer/access token using the refresh token - if successful,
        // this will update AuthManager and return a Success state
        CrashReporter.leaveBreadCrumb(
                currentClass = DSAPRefreshAuthenticator::class.java,
                methodName = "modifyRequestWithNewAccessToken",
                details = "Starting refresh token call"
        )
        // expire the token so DSAPNetworkInterceptor will force subsequent requests to wait for
        // this refresh token response if this was an unexpected/not-expired 401
        authManager.setExpiresIn(0)

        runBlocking(Dispatchers.IO) {
            signInRepository.signInWithRefreshToken()
        }
    }

    return if (refreshTokenLoadingState is LoadingState.Success) {
        // new access/bearer token available - update request headers with it and return request
        CrashReporter.leaveBreadCrumb(
                currentClass = DSAPRefreshAuthenticator::class.java,
                methodName = "modifyRequestWithNewAccessToken",
                details = "Updating request with new bearer token"
        )
        request.newBuilder().apply {
            val basic =
                    NetworkUtils.getAuthorizationBasicToken(authorizationHeader, true)

            removeHeader(HeaderKeys.AUTHORIZATION)
            addHeader(
                    HeaderKeys.AUTHORIZATION,
                    InterceptorUtils.getAuthorization(authManager, basic, true)
            )
        }.build()
    } else {
        // failed to get new bearer using refresh token - nothing else we can do so return null
        null
    }
}
