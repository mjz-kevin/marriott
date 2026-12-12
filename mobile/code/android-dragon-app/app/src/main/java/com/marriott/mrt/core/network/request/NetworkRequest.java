package com.marriott.mrt.core.network.request;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.WorkerThread;

import com.marriott.mrt.MainApplication;
import com.marriott.mrt.R;
import com.marriott.mrt.core.logging.TLogger;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.NetworkUtils;
import com.marriott.mrt.core.network.cache.CacheManager;
import com.marriott.mrt.core.network.interceptors.InterceptorUtils.HeaderKeys;
import com.marriott.mrt.core.network.response.HttpResponseStatus;
import com.marriott.mrt.core.network.response.Message;
import com.marriott.mrt.core.network.response.NetworkResponse;
import com.marriott.mrt.core.util.CrittercismUtils;
import com.marriott.mrt.core.util.StringConstants;
import com.marriott.mrt.v10.core.util.DeviceUtils;

import java.lang.reflect.Constructor;
import java.util.List;

import javax.net.ssl.SSLContext;

import okhttp3.Authenticator;
import okhttp3.CertificatePinner;
import okhttp3.Headers;
import okhttp3.Interceptor;
import retrofit2.Converter;
import retrofit2.Response;
import retrofit2.Retrofit;

/**
 * The base class for all network request objects. This object defines the behavior needed to make a
 * request and handle its {@link NetworkResponse}.
 *
 * @author Steven Byle
 */
public abstract class NetworkRequest<T extends NetworkResponse> {

    private static final String TAG = NetworkRequest.class.getSimpleName();
    private static final int INITIAL_LOCAL_VERSION = 1;

    private final Priority mPriority;
    private final Boolean mIsAsync;
    private final String mSenderTag;
    private final String mRequestTag;
    private final Boolean mCacheResponse;
    private final long mCacheExpiration;
    private final long mUpdateCacheExpiration;
    protected boolean mUseLastModified;
    private String mResponseTag;
    private Long mTimeOfRequest;
    private NetworkParams mNetworkParams;
    private NetworkResponseCallback mNetworkResponseCallback;
    private Retrofit mRestAdapter;
    private Context mAppContext;
    private Object mAdditionalResponseData;

    /**
     * Constructor to create a network request object.
     *
     * @param senderTag       the unique tag of the sender
     * @param priority        the priority of the request
     * @param isAsync         if the request should be processed asynchronously with other requests, otherwise it
     *                        will process synchronously and block subsequent requests until it finishes
     * @param cacheResponse   if the {@link NetworkResponse} should be cached once retrieved from the network
     * @param cacheExpiration
     * @param networkParams   optional set of parameters needed to make the request
     */
    protected NetworkRequest(String senderTag, Priority priority, Boolean isAsync,
                             Boolean cacheResponse, long cacheExpiration, long updateCacheExpiration,
                             NetworkParams networkParams) {
        mSenderTag = senderTag;
        mRequestTag = NetworkUtils.generateUniqueTag(getClass());
        mPriority = (priority != null) ? priority : Priority.NORMAL;
        mIsAsync = (isAsync != null) ? isAsync : false;
        mCacheResponse = (cacheResponse != null) ? cacheResponse : false;
        mCacheExpiration = cacheExpiration;
        mUpdateCacheExpiration = updateCacheExpiration;
        mNetworkParams = networkParams;
        mResponseTag = mRequestTag;
    }

    /**
     * The base URL for the service APIs. This can be changed per environment, to allow for easy
     * environment switching.
     *
     * @return the base URL of the service APIs
     */
    public abstract String getServicesBaseUrl();

    /**
     * The request interceptor that modifies and sets headers on the requests.
     *
     * @return the request interceptors
     */
    public abstract List<Interceptor> getRequestInterceptors();

    /**
     * The network interceptors that can inspect, modify, and hold this request and response.
     *
     * @return the network interceptors
     */
    public abstract List<Interceptor> getNetworkInterceptors();

    /**
     * Method Returns the instance of class which implements {@link okhttp3.Authenticator}. This
     * implementation handles the cases where api refuse the authentication token. Implementor
     * handles the behavior in a way it gets the new token and make the call again.
     *
     * @return
     */
    public abstract Authenticator getAuthenticator();

    /**
     * Method returns an instance of class which implements {@link retrofit2.Converter.Factory}.
     * Possible implementations can  be either {@link retrofit2.converter.gson.GsonConverterFactory}
     * <p>
     * Object returned by this method is used to handle the response of this request.
     *
     * @return
     */
    public abstract Converter.Factory getResponseConverterFactory();

    /**
     * The Class type of the {@link NetworkResponse} that corresponds to this NetworkRequest.
     *
     * @return
     */
    public abstract Class<T> getNetworkResponseClass();

    /**
     * This method returns the instance of SSLcontext after loading the certificate. If any API has
     * to be supported with Certificate authentication, in the corresponding networkRequest class,
     * certificate has to be loaded and SSLcontext has to be returned after loading the certificate.
     * Refer: KafkaNetworkRequest.java on how to handle the certificate.
     *
     * @return
     */
    public SSLContext getCertificateSSLContext() {
        return null;
    }


    protected void onAuthenticationRequired() {

    }

    /**
     * Set a {@link NetworkResponseCallback} for this {@link NetworkRequest} to use. When set, the
     * callback will be used instead of the response queue database to notify any interested parties
     * of the response. This should ONLY be used when there is no UI lifecycle to worry about.
     *
     * @param networkResponseCallback
     */
    public void setNetworkResponseCallback(NetworkResponseCallback networkResponseCallback) {
        mNetworkResponseCallback = networkResponseCallback;
    }

    /**
     * Call to actually make the network call.
     *
     * @param restAdapter the rest adapter to make the call on
     * @param context     the context in which the request is happening
     */
    public void makeNetworkRequest(Retrofit restAdapter, Context context) {
        mRestAdapter = restAdapter;
        mAppContext = context.getApplicationContext();
        setTimeOfRequest();
    }

    /**
     * Attempt to get the Last-Modified value from the cached response for this request. Will be
     * null if mUseLastModified is false, there is no cached response, or it does not have a
     * Last-Modified value.
     * <p>
     * If a request wants to use If-Modified-Since, it must add the header to the request definition
     * and set mUseLastModified to true in the Builder.
     *
     * @return The Last-Modified value from the cached response for this request.
     */
    protected String getLastModified() {
        if (mUseLastModified) {
            NetworkResponse networkResponse = CacheManager.getInstance(mAppContext)
                    .getResponseFromCache(this);
            if (networkResponse != null) {
                return networkResponse.getLastModified();
            }
        }
        return null;
    }

    /**
     * Base handler for a successful HTTP response, 2XX status code. It injects the HTTP response
     * code onto the response object and saves it to the response queue.
     * <p>
     * This also handle non successful HTTP responses
     *
     * @param response The response returned by Retrofit.
     */
    public void onResponse(Response<T> response) {
        // handle API responses
        if (response != null) {
            if (response.isSuccessful()) {
                // populate successful NetworkResponse from Retrofit Response body and handle
                NetworkResponse networkResponse = null;
                try {
                    networkResponse = response.body() != null ? response.body()
                            : getNetworkResponseClass().newInstance();
                } catch (InstantiationException | IllegalAccessException e) {
                    TLogger.e(TAG, e.getMessage(), e);
                }

                handleSuccess(this, networkResponse, response);
            } else {
                if (response.code() == HttpResponseStatus.REDIRECTION_NOT_MODIFIED) {
                    // received a 304, indicating the response has not changed from our cached version
                    // fetch cached response and use that
                    NetworkResponse networkResponse = CacheManager.getInstance(mAppContext)
                            .getResponseFromCache(this);
                    if (networkResponse != null) {
                        // we have a cached response for this that is still valid - send that along
                        // set from cache to false so the time of response is updated in cache
                        networkResponse.setFromCache(false, new String[0]);
                        // treat the cached response as a new success, ignoring Retrofit response
                        handleSuccess(this, networkResponse, null);
                        return;
                    }
                }

                // populate failed NetworkResponse from Retrofit Response error body and handle
                NetworkResponse networkResponse = null;
                try {
                    if (response.errorBody() != null) {
                        networkResponse = GsonObject.fromJson(response.errorBody().string(),
                                getNetworkResponseClass());
                    }
                } catch (Exception e) {
                    TLogger.e(TAG, "Exception creating NetworkResponse from error body.", e);
                }

                handleFailure(this, response, networkResponse);
            }
        } else {
            // should never happen
            handleFailure(this, null, null);
        }
    }

    /**
     * Base handler for a failed HTTP response. This handles execution failures like no internet
     * connectivity.
     *
     * @param networkResponse The specific network response to handle. Most likely Retrofit will not return a
     *                        NetworkResponse, so one of the appropriate type should be initialized and passed in.
     */
    public void onFailure(NetworkResponse networkResponse) {
        // handle execution failures like no internet connectivity
        handleFailure(this, null, networkResponse);
    }

    public void setTimeOfRequest() {
        mTimeOfRequest = System.currentTimeMillis();
    }

    public Priority getPriority() {
        return mPriority;
    }

    public NetworkResponseCallback getNetworkResponseCallback() {
        return mNetworkResponseCallback;
    }

    protected Retrofit getRestAdapter() {
        return mRestAdapter;
    }

    protected Context getAppContext() {
        return mAppContext;
    }

    protected Long getTimeOfRequest() {
        return mTimeOfRequest;
    }

    public NetworkParams getNetworkParams() {
        return mNetworkParams;
    }

    public String getSenderTag() {
        return mSenderTag;
    }

    public Boolean getIsAsync() {
        // hardcoding all 9.x legacy requests to true here so that if anything is blocking
        // the current thread (ex. runBlocking), the request will still execute
        return true;
    }

    public Boolean getCacheResponse() {
        return mCacheResponse;
    }

    public long getCacheExpiration() {
        return mCacheExpiration;
    }

    public long getUpdateCacheExpiration() {
        return mUpdateCacheExpiration;
    }

    public boolean useLastModified() {
        return mUseLastModified;
    }

    public String getRequestTag() {
        return mRequestTag;
    }

    public String getResponseTag() {
        return mResponseTag;
    }

    /**
     * Retrieve the {@link Object} with data to be processed as part of the {@link NetworkResponse}
     * expected for this particular {@link NetworkRequest}.
     */
    public Object getAdditionalResponseData() {
        return mAdditionalResponseData;
    }

    /**
     * Set an {@link Object} with data to be processed as part of the {@link NetworkResponse}
     * expected for this particular {@link NetworkRequest}.
     *
     * @param additionalResponseData
     */
    public void setAdditionalResponseData(Object additionalResponseData) {
        this.mAdditionalResponseData = additionalResponseData;
    }

    /**
     * Can be overridden and incremented if a change has occurred to the request / response that
     * makes the previous version invalid. Changing this will result in any previously cached
     * responses associated with this request being ignored.
     *
     * @return the version of this request / response
     */
    public int getLocalVersion() {
        return INITIAL_LOCAL_VERSION;
    }

    /**
     * Priority used to determine the order that a network request is processed.
     */
    public enum Priority {
        VERY_HIGH(1), HIGH(2), NORMAL(3), LOW(4), VERY_LOW(5);

        private int value;

        private Priority(int value) {
            this.value = value;
        }

        public int getValue() {
            return value;
        }
    }

    /**
     * Base handler for a successful HTTP response, 2XX status code. It injects the HTTP response
     * code onto the response object and saves it to the response queue.
     */
    @WorkerThread
    private void handleSuccess(NetworkRequest networkRequest, final NetworkResponse networkResponse,
                               Response<T> response) {
        if (response != null) {
            if (response.raw() != null && response.raw().request() != null
                    && response.raw().request().url() != null
                    && response.raw().request().url().url() != null) {
                networkResponse.setRequestURL(
                        response.raw().request().url().url().toString());
            }

            networkResponse.setHttpStatusCode(response.code());

            Headers headers = response.headers();
            if (headers != null) {
                networkResponse.setETag(headers.get(HeaderKeys.ETAG));
                networkResponse.setLastModified(headers.get(HeaderKeys.LAST_MODIFIED));
                networkResponse.setXRequestedBy(headers.get(HeaderKeys.X_REQUESTED_BY));
            }
        } else {
            networkResponse.setHttpStatusCode(HttpResponseStatus.SUCCESS_OK);
        }

        if (!networkResponse.isFromCache()) {
            // Add current time to response
            networkResponse.setTimeOfResponse();

            // Should the response be cached
            if (networkRequest.getCacheResponse() && networkResponse.isResponseComplete()) {
                CacheManager.getInstance(MainApplication.getInstance())
                        .addResponseToCache(networkRequest, networkResponse);
            }
        }

        // Save to response queue
        handleResponse(networkResponse);
    }

    /**
     * Handle an unsuccessful HTTP response due to network failure, non-2XX status code, or
     * unexpected exception. It injects the HTTP response code onto the response object and saves it
     * to the response queue.
     */
    @WorkerThread
    private void handleFailure(NetworkRequest networkRequest,
                               Response<T> response, NetworkResponse networkResponse) {
        TLogger.d(TAG, "handleFailure: error = "
                + (response == null ? "No response" : response.errorBody()));

        if (networkResponse == null) {
            // something went wrong and we don't have a NetworkResponse
            // should never actually happen, just in place as a precaution
            try {
                // as a last resort, attempt reflection to initialize the NetworkResponse
                Constructor<T> constructor = getNetworkResponseClass().getConstructor();
                networkResponse = constructor.newInstance();
            } catch (Exception e) {
                TLogger.e(TAG, "Exception creating NetworkResponse using reflection.", e);
                // well reflection failed too
                // create a generic NetworkResponse so we can return something
                networkResponse = new NetworkResponse();
            }
        }

        // Store the error and HTTP response code to the response object
        if (response != null) {
            int httpStatusCode = response.code();
            String url = StringConstants.EMPTY_STRING;

            if (!HttpResponseStatus.isHttpStatusCodeSuccess(httpStatusCode)) {
                networkResponse.setHttpStatusCode(httpStatusCode);

                if (response.raw() != null && response.raw().request() != null
                        && response.raw().request().url() != null
                        && response.raw().request().url().url() != null) {
                    url = response.raw().request().url().url().toString();
                    //getting the URL for LoginRequest for Login Failure Response
                    networkResponse.setRequestURL(url);
                }

                String errorMessage = null;
                if (networkResponse.getFailureMessages() != null && !networkResponse.getFailureMessages().isEmpty()) {
                    errorMessage = networkResponse.getFailureMessages().get(0).getMessage();
                }
                if (errorMessage == null) {
                    errorMessage = response.message();
                }

                // If a 401 is returned, the user is logged out and RefreshAuthenticator failed to
                // fetch a new access token
                if (httpStatusCode == HttpResponseStatus.ERROR_UNAUTHORIZED
                        && networkRequest instanceof DSAPNetworkRequest) {
                    // Need manual authentication
                    onAuthenticationRequired();
                    TLogger.d(TAG, "handleFailure: NetworkRequest generated Invalid grant " +
                            "reason is: " + response.message());
                }
            } else {
                // There was a successful HTTP code, but an error occurred during parsing
                networkResponse.setHttpStatusCode(HttpResponseStatus.ERROR_PARSING);
            }
        } else {
            networkResponse.setHttpStatusCode(HttpResponseStatus.ERROR_RETROFIT);
        }

        //Add Error Message to response object for common error codes
        //and show the message in UI.
        addAppErrorMessage(networkResponse);

        // Log for analytics
        CrittercismUtils.logAptelligentBreadCrumbs(networkResponse, networkResponse.getClass(),
                networkRequest.getSenderTag());

        handleResponse(networkResponse);
    }

    /**
     * Adds app specific meaningful error message to networkResponse object for common error codes
     * like NOT_FOUND, RETROFIT_ERROR, UNKNOWN_ERROR etc. This is added in networkResponse object in
     * general, so that the UI can display these messages directly to the user and need not handle
     * these common error in each fragment.
     *
     * @param networkResponse
     */
    private void addAppErrorMessage(NetworkResponse networkResponse) {
        int messageRes;
        switch (networkResponse.getHttpStatusCode()) {
            case HttpResponseStatus.ERROR_NOT_FOUND:
            case HttpResponseStatus.ERROR_INTERNAL_SERVER_ERROR:
                messageRes = R.string.API_ERROR_API_IS_DOWN_MESSAGE;
                break;

            case HttpResponseStatus.ERROR_RETROFIT:
                if (DeviceUtils.INSTANCE.isDeviceConnected(mAppContext)) {
                    messageRes = R.string.OOPS_SOMETHING_WENT_WRONG;
                } else {
                    messageRes = R.string.APP_OFFLINE;
                }
                break;

            default:
                messageRes = R.string.OOPS_SOMETHING_WENT_WRONG;
                break;

        }
        if (mAppContext != null) {
            Message message = new Message();
            message.setType(NetworkResponse.MESSAGE_TYPE_APP_ERROR);
            message.setMessage(mAppContext.getString(messageRes));
            if (networkResponse.getFailureMessages() != null) {
                networkResponse.getFailureMessages().add(message);
            }
        }
    }

    /**
     * Convenience method to save the response to the response queue database or notify the {@link
     * NetworkResponseCallback}. It only saves to the response queue if there is a sender tag and no
     * {@link NetworkResponseCallback}, otherwise there is no UI element that needs to handle the
     * response directly.
     *
     * @param networkResponse the network response to save
     */
    @WorkerThread
    public void handleResponse(NetworkResponse networkResponse) {
        if (getTimeOfRequest() == null) {
            // if we're handling a cached response, the request was never executed so set the current time
            setTimeOfRequest();
        }

        if (mNetworkResponseCallback != null) {
            // save to response queue
            // notify callback
            networkResponse.setRequestTag(getRequestTag());
            networkResponse.setAdditionalResponseData(getAdditionalResponseData());
            mNetworkResponseCallback.onNetworkResponse(networkResponse);
        }

        // modify the response tag so each response for this request can be uniquely identified
        // this allows a single request to send multiple responses to the UI so the UI can be
        // updated while a response is being built
        mResponseTag = mResponseTag + "|";
    }

    public CertificatePinner getCertPinner() {
        return null;
    }

    public String getRetrofitKey() {
        @NonNull String requestAdapterKey;

        @NonNull String authenticatorString;
        @Nullable Authenticator authenticator = getAuthenticator();
        if (authenticator != null) {
            authenticatorString = authenticator.toString();
        } else {
            authenticatorString = "";
        }

        @Nullable List<Interceptor> requestInterceptors = getRequestInterceptors();
        if (requestInterceptors == null) {
            requestAdapterKey = getServicesBaseUrl() + authenticatorString;
        } else {
            // Use a unique key for each server URL and header interceptor combination
            @NonNull StringBuilder requestInterceptorNamesBuilder = new StringBuilder();
            for (Interceptor interceptor : requestInterceptors) {
                if (interceptor != null) {
                    requestInterceptorNamesBuilder.append(interceptor.getClass().getSimpleName());
                }
            }
            requestAdapterKey = getServicesBaseUrl() + StringConstants.UNDERSCORE + requestInterceptorNamesBuilder + authenticatorString;
        }
        return requestAdapterKey;
    }

    public interface NetworkResponseCallback<T extends NetworkResponse> {
        void onNetworkResponse(@NonNull T networkResponse);
    }


}
