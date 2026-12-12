package com.marriott.mrt.core.network.interceptors;

import android.content.Context;

import com.marriott.mrt.core.network.interceptors.InterceptorUtils.HeaderKeys;
import com.marriott.mrt.core.network.interceptors.InterceptorUtils.HeaderValues;
import com.marriott.mrt.core.util.AuthManager;
import com.marriott.mrt.core.util.CrittercismUtils;

import java.io.IOException;

import javax.inject.Inject;

import dagger.hilt.android.qualifiers.ApplicationContext;
import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

/**
 * Request interceptor that attaches global headers for all {@link com.marriott.mrt.core.network.request.MPGNetworkRequest}
 * sent with {@link com.marriott.mrt.core.network.NetworkService}.
 *
 * @author jgarduno
 */
public class MPGRequestInterceptor implements Interceptor {

    private Context mContext;
    private AuthManager mAuthManager;

    @Inject
    public MPGRequestInterceptor(@ApplicationContext Context context, AuthManager authManager) {
        mContext = context;
        mAuthManager = authManager;
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request original = chain.request();
        Request.Builder requestBuilder = original.newBuilder();

        // Add in static headers
        requestBuilder.addHeader(HeaderKeys.ACCEPT, HeaderValues.ACCEPT_APPLICATION_JSON)
                .addHeader(HeaderKeys.CONTENT_TYPE, HeaderValues.ACCEPT_APPLICATION_JSON)
                .addHeader(HeaderKeys.X_DEVICE_ID, HeaderValues.getXDeviceIdAndroid(mContext))
                .addHeader(HeaderKeys.MESSAGE_ID, HeaderValues.MESSAGE_ID_DEBUG)
                .addHeader(HeaderKeys.USER_AGENT, InterceptorUtils.getAppUserAgent());

        // Add in dynamic headers
        requestBuilder.addHeader(HeaderKeys.ACCEPT_LANGUAGE, InterceptorUtils.getLanguageLocale());

        // only include basic and bearer tokens on encrypted requests
        if (original.isHttps()) {
            requestBuilder.addHeader(HeaderKeys.AUTHORIZATION,
                    InterceptorUtils.getAuthorization(mAuthManager,
                            HeaderValues.AUTHORIZATION_BASIC_MPG, true));
        }
        else {
            CrittercismUtils.leaveBreadCrumb(MPGRequestInterceptor.class, "intercept(Chain)",
                    "HTTP Request: " + original.url().toString());
        }

        return chain.proceed(requestBuilder.build());
    }
}
