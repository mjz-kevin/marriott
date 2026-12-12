package com.marriott.mrt.core.network;

import static com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagModelKt.FLAG_ON;

import android.content.Context;
import android.text.TextUtils;

import androidx.annotation.WorkerThread;

import com.marriott.mrt.MainApplication;
import com.marriott.mrt.core.config.AppConstants;
import com.marriott.mrt.core.logging.TLogger;
import com.marriott.mrt.core.network.cache.CacheManager;
import com.marriott.mrt.core.network.request.NetworkRequest;
import com.marriott.mrt.core.network.request.RequestQueue;
import com.marriott.mrt.core.network.request.RequestQueueItem;
import com.marriott.mrt.core.network.response.NetworkResponse;
import com.marriott.mrt.core.util.DeviceUtils;
import com.marriott.mrt.core.util.MarriottCertificateManager;
import com.marriott.mrt.v10.core.dependency_injection.CustomEntryPoint;
import com.marriott.mrt.v10.core.dependency_injection.NetworkModule;
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry;
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository;

import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.inject.Inject;
import javax.inject.Named;
import javax.net.ssl.SSLContext;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.OkHttpClient.Builder;
import retrofit2.Retrofit;

/**
 * This class implements the mechanism to execute all network requests. All network requests
 * (extends {@link NetworkRequest}) are queued up in the queue maintained by {@link RequestQueue}
 * class. This implementation picks each request from the queue and executes it in background
 * according to the nature of the request - if request is asynchronous then request operation is
 * handed over to Retrofit and ithandles the request in its own worker thread; if synchronous,
 * background thread completes all the job.
 * <p>
 * This class uses the instance of {@link ExecutorService} to run the request in background.
 * Currently this implementation creates only one thread to complete all background jobs. but ,if
 * required, number of threads can be increased by changing {@link NetworkTaskExecutor#THREAD_COUNT}
 * value.
 *
 * @deprecated - 10.0 - legacy 9.x networking layer. Will be removed once all EAPIs are migrated to new pattern.
 */
@Deprecated
public class NetworkTaskExecutor implements Runnable {

    private static final String TAG = NetworkTaskExecutor.class.getSimpleName();
    private static final HashMap<String, Retrofit> mRetrofitHashMap = new HashMap<>();
    // keep thread count to 1 so the NetworkRequest async param works correctly
    private static final int THREAD_COUNT = 1;
    private final ExecutorService mExecutorService = Executors.newFixedThreadPool(THREAD_COUNT);

    @Inject
    @Named(NetworkModule.NETWORK_EXECUTOR_OKHTTP_CLIENT)
    OkHttpClient mOkHttpClient;

    @Inject
    CacheManager mCacheManager;

    @Inject
    FeatureFlagRepository mFeatureFlagRepository;


    private static final NetworkTaskExecutor INSTANCE = new NetworkTaskExecutor();

    /**
     * Constructor
     */
    private NetworkTaskExecutor() {
        CustomEntryPoint.Companion.component().inject(this);
    }

    public static NetworkTaskExecutor getInstance() {
        return INSTANCE;
    }

    /**
     * This method runs off the main UI thread, so it is OK to block and do long operations here.
     * This method will process every network request from the queue in the order of their priority
     * and make their corresponding network call, in a synchronous or asynchronous manner, depending
     * on the request settings. After all requests in the request queue have been sent, the service
     * destroys.
     */
    @WorkerThread
    private void executeNetworkJob() {
        Context applicationContext = MainApplication.getInstance().getApplicationContext();
        RequestQueueItem requestQueueItem;
        while ((requestQueueItem = RequestQueue.pollRequest()) != null) {

            NetworkRequest networkRequest = requestQueueItem.getNetworkRequest();
            if (networkRequest == null) {
                // protect against a null request being added to the queue
                continue;
            }

            NetworkResponse networkResponse = null;

            if (networkRequest.getCacheExpiration() != AppConstants.CACHE_EXPIRATION_NOW) {
                // try to get unexpired response from cache
                networkResponse = mCacheManager.getUnexpiredResponseFromCache(networkRequest,
                        networkRequest.getCacheExpiration());
            }

            if (networkResponse == null) {
                // no valid cached response - perform API call
                networkRequest.makeNetworkRequest(getRetrofitAdapter(networkRequest, mOkHttpClient),
                        applicationContext);
            } else {
                // send the cached response to the UI
                networkRequest.handleResponse(networkResponse);

                if (networkResponse.hasResponseExpired(networkRequest.getUpdateCacheExpiration())) {
                    // cached response is old - update in background
                    networkRequest.makeNetworkRequest(getRetrofitAdapter(networkRequest, mOkHttpClient),
                            applicationContext);
                }
            }
        }
    }

    /**
     * Get the {@link Retrofit} adapter for the given {@link NetworkRequest}. The adapter will be
     * created if necessary and cached for future calls.
     *
     * @param networkRequest
     * @param okHttpClient
     * @return the {@link Retrofit} adapter for the given {@link NetworkRequest}.
     */
    private Retrofit getRetrofitAdapter(NetworkRequest networkRequest, OkHttpClient okHttpClient) {
        String servicesBaseUrl = networkRequest.getServicesBaseUrl();
        List<Interceptor> requestInterceptors = networkRequest.getRequestInterceptors();
        List<Interceptor> networkInterceptors = networkRequest.getNetworkInterceptors();

        Retrofit retrofit = null;
        if (!TextUtils.isEmpty(servicesBaseUrl)) {
            String requestAdapterKey = networkRequest.getRetrofitKey();
            retrofit = mRetrofitHashMap.get(requestAdapterKey);
            // If the rest adapter doesn't exist, create a new one
            if (retrofit == null) {
                Retrofit.Builder restAdapterBuilder = new Retrofit.Builder()
                        .baseUrl(servicesBaseUrl)
                        .callbackExecutor(new NetworkCallBackExecutor())
                        .addConverterFactory(networkRequest.getResponseConverterFactory());
                OkHttpClient.Builder okHttpClientBuilder = okHttpClient.newBuilder();
                if (requestInterceptors != null) {
                    for (Interceptor interceptor : requestInterceptors) {
                        if (interceptor != null) {
                            okHttpClientBuilder.addInterceptor(interceptor);
                        }
                    }
                }
                if (networkInterceptors != null) {
                    for(Interceptor networkInterceptor : networkInterceptors) {
                        if (networkInterceptor != null) {
                            okHttpClientBuilder.addInterceptor(networkInterceptor);
                        }
                    }
                }
                if (networkRequest.getAuthenticator() != null) {
                    okHttpClientBuilder.authenticator(networkRequest.getAuthenticator());
                }
                checkForCertPinning(networkRequest, okHttpClientBuilder);
                restAdapterBuilder.client(okHttpClientBuilder.build());

                retrofit = restAdapterBuilder.build();
                mRetrofitHashMap.put(requestAdapterKey, retrofit);
            }

            TLogger.d(TAG, "onHandleIntent: requestAdapterKey = " + requestAdapterKey);
            TLogger.d(TAG, "onHandleIntent: mRetrofitHashMap = " + mRetrofitHashMap.size());
        }

        return retrofit;
    }

    private void checkForCertPinning(NetworkRequest networkRequest, Builder okHttpClientBuilder) {
        // Add certificate Pinning..
        //Return if FF is not enabled
        if (mFeatureFlagRepository.getFeatureFlagState(FeatureFlagEntry.CERT_PINNING_DISABLED, FLAG_ON)) {
            return;
        }
        // Check for pins first. IF pins are not available then we cannot proceed with cert pinning.
        if (networkRequest.getCertPinner() != null) {
            okHttpClientBuilder.certificatePinner(networkRequest.getCertPinner());
            // For lower environment builds we may want to override the Trust Manager
            if (!DeviceUtils.isProductionVersion()) {
                try {
                    okHttpClientBuilder.sslSocketFactory(SSLContext.getDefault().getSocketFactory(), MarriottCertificateManager.getInstance().systemDefaultTrustManager());
                } catch (NoSuchAlgorithmException e) {
                    TLogger.e(TAG, e.getMessage(), e);
                }
            }

        }
    }

    @Override
    public void run() {
        executeNetworkJob();
    }

    public void execute() {
        mExecutorService.submit(this);
    }
}
