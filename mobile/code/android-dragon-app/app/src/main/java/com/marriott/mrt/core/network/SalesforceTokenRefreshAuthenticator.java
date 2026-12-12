package com.marriott.mrt.core.network;

import com.marriott.mrt.core.logging.TLogger;
import com.marriott.mrt.core.network.interceptors.InterceptorUtils;
import com.marriott.mrt.core.network.interceptors.InterceptorUtils.HeaderKeys;
import com.marriott.mrt.core.network.services.consumers.ConsumersService;
import com.marriott.mrt.core.network.services.consumers.request.ConsumersTokenRequest;
import com.marriott.mrt.core.network.services.consumers.request.ConsumersTokenRequest.ConsumersTokenRequestParams;
import com.marriott.mrt.core.network.services.consumers.response.ConsumersTokenResponse;
import com.marriott.mrt.core.network.services.consumers.response.TokenInfo;
import com.marriott.mrt.core.util.AuthManager;
import com.marriott.mrt.v10.core.dependency_injection.CustomEntryPoint;

import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.util.List;

import javax.inject.Inject;

import okhttp3.Authenticator;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.Route;
import retrofit2.Call;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Created by pchau561 on 6/26/17. This class handles the case when salesforce APIs refuse the
 * authentication token. Class handles the scenario in following way: 1) Makes the call to make
 * consumer api to get the salesforce token. 2) Makes the actual salesforce api call. 3) If
 * salesforce api still refuses the authentication token, then it makes another call to consumer api
 * with FLUSH value "true" so consumer API can flush out old token  and get new one from Salesforce.
 * 4) If success it preserves the token in {@link AuthManager} and makes the original call. 5) If
 * success then response is passed to caller. 6) If failed it tries for 4 times in order to find it
 * success. if all 4 retries are failed, failed response is delegated to caller.
 */

public class SalesforceTokenRefreshAuthenticator implements Authenticator {

    private static final String TAG = SalesforceTokenRefreshAuthenticator.class.getSimpleName();

    private static final int MAX_RETRY = 3;


    @Inject
    OkHttpClient mOkClient;

    @Inject
    GsonConverterFactory mGsonConverterFactory;

    @Inject
    AuthManager mAuthManager;

    @Inject
    public SalesforceTokenRefreshAuthenticator() {
        super();
    }

    @Override
    public Request authenticate(Route route, Response response) throws IOException {
        CustomEntryPoint.Companion.component().inject(this);
        String requestURL;
        if (response != null && response.request() != null && response.request().url() != null) {
            requestURL = response.request().url().toString();
            TLogger.d(TAG, "Authentication was challenged for request with URL: " + requestURL);
        }

        if (response == null) {
            TLogger.d(TAG, "Failed to request");
            return null;
        }

        if (responseCount(response) > MAX_RETRY) {
            TLogger.d(TAG, "Max authentication challenges reached. Failed to refresh token.");
            return null;
        }

        Request newRequest = response.request();
        ConsumersTokenResponse tokenResponse = requestSalesforceToken(response);
        boolean isProcessed = processSalesforceTokenResponse(tokenResponse);
        if (isProcessed) {
            newRequest = newRequest.newBuilder().header(HeaderKeys.AUTHORIZATION,
                    InterceptorUtils.getSalesforceAuthorization(mAuthManager, true))
                    .build();
        }
        return newRequest;
    }

    private ConsumersTokenResponse requestSalesforceToken(Response response) {
        ConsumersTokenRequest request = new ConsumersTokenRequest.Builder(null)
                .setConsumerId(mAuthManager.getCustomerId())
                .setFlush(responseCount(response) == 2)
                .setTypes(ConsumersTokenRequest.TYPE_CHAT_SALESFORCE)
                .setIsAsync(false)
                .setCacheResponse(true)
                .build();

        OkHttpClient.Builder okHttpClientBuilder = mOkClient.newBuilder();
        if (request.getRequestInterceptors() != null) {
            for (Interceptor interceptor : request.getRequestInterceptors()) {
                okHttpClientBuilder.addInterceptor(interceptor);
            }
        }
        // remove the authenticator for the login call to avoid a retry loop
        okHttpClientBuilder.authenticator(Authenticator.NONE);

        Retrofit.Builder restAdapterBuilder = new Retrofit.Builder()
                .baseUrl(request.getServicesBaseUrl())
                .addConverterFactory(mGsonConverterFactory);
        restAdapterBuilder.client(okHttpClientBuilder.build());

        Retrofit retrofit = restAdapterBuilder.build();

        ConsumersService services = retrofit.create(ConsumersService.class);
        ConsumersTokenRequestParams params = (ConsumersTokenRequestParams) request.getNetworkParams();
        retrofit2.Response<ConsumersTokenResponse> results;
        try {
            String consumerId = "";
            if (mAuthManager.getCustomerId() != null) {
                consumerId = mAuthManager.getCustomerId();
            }

            Call<ConsumersTokenResponse> call = services.getConsumersToken(consumerId, params.getQueryParams());
            results = call.execute();
        }
        catch (IOException e) {
            TLogger.e(TAG, e.getMessage(), e);
            return null;
        }

        return results.body();
    }

    private boolean processSalesforceTokenResponse(ConsumersTokenResponse response) {
        if (response == null || response.getTokenInfoList() == null
            || response.getTokenInfoList().isEmpty()) {
            return false;
        }

        List<TokenInfo> tokenInfoList = response.getTokenInfoList();
        TokenInfo tokenInfo = tokenInfoList.get(0);
        if (!StringUtils.isEmpty(tokenInfo.getAccessToken())) {
            mAuthManager.setSalesforceToken(tokenInfo.getAccessToken());
            mAuthManager.setSalesforceTokenExpiry(tokenInfo.getExpiresIn());
            return true;
        }
        return false;
    }

    private int responseCount(Response response) {
        int result = 1;
        while ((response = response.priorResponse()) != null) {
            result++;
        }
        TLogger.d(TAG, "Retry #: " + result + " of: " + MAX_RETRY);
        return result;
    }
}
