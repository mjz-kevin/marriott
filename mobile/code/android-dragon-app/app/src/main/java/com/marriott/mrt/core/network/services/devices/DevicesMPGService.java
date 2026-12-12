package com.marriott.mrt.core.network.services.devices;

import com.marriott.mrt.core.network.services.devices.response.MPGRegistrationResponse;
import com.marriott.mrt.core.network.services.mobile_key.request.MPGMobileKeyReportingBodyParams;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

/**
 * Created by jgarduno on 11/7/17.
 *
 * @deprecated
 * Use updateDigitalKeyDownload inside MobileKeyService to report digital key download with DTT
 * Use updateDigitalKeyUsed inside MobileKeyService to report digital key used with DTT
 * Use getDeviceRegistrationToken inside MobileKeyService to fetch device registration token with DTT
 */
@Deprecated
public interface DevicesMPGService {
    @GET("v1/devices_MPG/{id}/registrationDetails_MPG")
    Call<MPGRegistrationResponse> getVerificationToken(@Path("id") String id, @Query("vendors") String vendor);

    @POST("v1/reportMK_MPG")
    Call<Void> postMKReporting(@Body MPGMobileKeyReportingBodyParams mpgMobileKeyReportingBodyParams);
}
