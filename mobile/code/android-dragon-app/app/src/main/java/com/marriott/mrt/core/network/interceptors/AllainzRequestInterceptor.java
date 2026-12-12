package com.marriott.mrt.core.network.interceptors;

import android.content.Context;

import androidx.annotation.NonNull;

import java.io.IOException;

import javax.inject.Inject;

import dagger.hilt.android.qualifiers.ApplicationContext;
import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

/**
 * Request interceptor that attaches global headers for all 3rd party etravelprotection.com
 * endpoints. (Travel Insurance)
 *
 * this interceptor does not need to pass the authorization token
 */
public class AllainzRequestInterceptor implements Interceptor {
    private final Context mContext;

    @Inject
    public AllainzRequestInterceptor(@ApplicationContext Context context) {
        mContext = context;
    }

    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        Request original = chain.request();
        Request.Builder requestBuilder = original.newBuilder();

        // Add in static headers
        requestBuilder.addHeader(InterceptorUtils.HeaderKeys.ACCEPT, InterceptorUtils.HeaderValues.ACCEPT_APPLICATION_JSON)
                .addHeader(InterceptorUtils.HeaderKeys.CONTENT_TYPE, InterceptorUtils.HeaderValues.ACCEPT_APPLICATION_JSON)
                .addHeader(InterceptorUtils.HeaderKeys.X_DEVICE_ID, InterceptorUtils.HeaderValues.getXDeviceIdAndroid(mContext))
                .addHeader(InterceptorUtils.HeaderKeys.MESSAGE_ID, InterceptorUtils.HeaderValues.MESSAGE_ID_DEBUG)
                .addHeader(InterceptorUtils.HeaderKeys.USER_AGENT, InterceptorUtils.getAppUserAgent());

        // Add in dynamic headers
        requestBuilder.addHeader(InterceptorUtils.HeaderKeys.ACCEPT_LANGUAGE, InterceptorUtils.getLanguageLocale());

        return chain.proceed(requestBuilder.build());
    }
}
