package com.marriott.mrt.core.network.services.mobile_key.request;

import android.content.Context;

import com.marriott.mrt.core.logging.TLogger;
import com.marriott.mrt.core.network.common.models.KeyValue;
import com.marriott.mrt.core.network.request.BaseNetworkRequestBuilder;
import com.marriott.mrt.core.network.request.MPGNetworkRequest;
import com.marriott.mrt.core.network.request.NetworkParams;
import com.marriott.mrt.core.network.request.NetworkRequestSender;
import com.marriott.mrt.core.network.response.HttpResponseStatus;
import com.marriott.mrt.core.network.services.devices.DevicesMPGService;
import com.marriott.mrt.core.network.services.mobile_key.response.MPGMobileKeyReportingResponse;

import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

/**
 * @deprecated
 * Use ReportMobileKeyDownloadBuilder to report digital key download with DTT
 * Use ReportMobileKeyUsedBuilder to report digital key used with DTT
 */
@Deprecated
public class MPGMobileKeyReportingRequest extends MPGNetworkRequest implements Callback<Void> {

    private static final String TAG = MPGMobileKeyReportingRequest.class.getSimpleName();

    protected MPGMobileKeyReportingRequest(String senderTag, Priority priority, Boolean isAsync,
            Boolean cacheResponse, long cacheExpiration,
            long updateCacheExpiration, NetworkParams networkParams) {
        super(senderTag, priority, isAsync, cacheResponse, cacheExpiration, updateCacheExpiration, networkParams);
    }

    private static class MobileKeyReportingRequestParams extends NetworkParams {

        private MPGMobileKeyReportingBodyParams bodyParams;

        public MobileKeyReportingRequestParams() {
            super();
            bodyParams = new MPGMobileKeyReportingBodyParams();
        }
    }

    public static class Builder extends BaseNetworkRequestBuilder<Builder> {

        private final MobileKeyReportingRequestParams mMobileKeyReportingRequestParams;

        public Builder(NetworkRequestSender networkRequestSender) {
            super(networkRequestSender);
            mMobileKeyReportingRequestParams = new MobileKeyReportingRequestParams();
        }

        @Override
        protected Builder getThis() {
            return this;
        }

        public Builder setDeviceID(String deviceID) {
            mMobileKeyReportingRequestParams.bodyParams.setDeviceId(deviceID);
            return this;
        }

        public Builder setHotelCode(String hotelCode) {
            mMobileKeyReportingRequestParams.bodyParams.setHotelCode(hotelCode);
            return this;
        }

        public Builder setConfirmationNumber(String confirmationNumber) {
            mMobileKeyReportingRequestParams.bodyParams.setConfirmationNumber(confirmationNumber);
            return this;
        }

        public Builder setAltCustID(String altCustID) {
            mMobileKeyReportingRequestParams.bodyParams.setAltCustID(altCustID);
            return this;
        }

        public Builder setLockVendor(String lockVendor) {
            mMobileKeyReportingRequestParams.bodyParams.setLockVendor(lockVendor);
            return this;
        }

        public Builder setArrivalDate(String arrivalDate) {
            mMobileKeyReportingRequestParams.bodyParams.setArrivalDate(arrivalDate);
            return this;
        }

        public Builder setDepartureDate(String departureDate) {
            mMobileKeyReportingRequestParams.bodyParams.setDepartureDate(departureDate);
            return this;
        }

        public Builder setTransactionType(String transactionType) {
            mMobileKeyReportingRequestParams.bodyParams.setTransactionType(transactionType);
            return this;
        }

        public Builder setTransactionStatus(String transactionStatus) {
            mMobileKeyReportingRequestParams.bodyParams.setTransactionStatus(transactionStatus);
            return this;
        }

        public Builder setTransactionDateTime(String transactionDateTime) {
            mMobileKeyReportingRequestParams.bodyParams.setTransactionDateTime(transactionDateTime);
            return this;
        }

        public Builder setTransactionDuration(String transactionDuration) {
            mMobileKeyReportingRequestParams.bodyParams.setTransactionDuration(transactionDuration);
            return this;
        }

        public Builder setAdditionalAttributes(List<KeyValue> additionalAttributes) {
            mMobileKeyReportingRequestParams.bodyParams.setAdditionalAttributes(additionalAttributes);
            return this;
        }

        @Override
        public MPGMobileKeyReportingRequest build() {
            return new MPGMobileKeyReportingRequest(senderTag, priority, isAsync, cacheResponse, cacheExpiration, updateCacheExpiration, mMobileKeyReportingRequestParams);
        }
    }

    @Override
    public Class getNetworkResponseClass() {
        return MPGMobileKeyReportingResponse.class;
    }

    @Override
    public void makeNetworkRequest(Retrofit restAdapter, Context context) {
        super.makeNetworkRequest(restAdapter, context);

        MobileKeyReportingRequestParams params = (MobileKeyReportingRequestParams) getNetworkParams();
        DevicesMPGService services = restAdapter.create(DevicesMPGService.class);

        Call<Void> call = services.postMKReporting(params.bodyParams);
        Boolean isAsync = getIsAsync();
        if (isAsync != null && isAsync) {
            call.enqueue(this);
        }
        else {
            try {
                Response<Void> results = call.execute();
                onResponse(call, results);
            }
            catch (IOException e) {
                TLogger.e(TAG, "makeNetworkRequest: error in MPG MK Reporting Response - ", e);
                onFailure(call, e);
            }
        }
    }

    @Override
    public void onResponse(Call<Void> call, Response<Void> response) {
        // A successful response returns no content in the body.
        try {
            String errorBodyString = null;
            if (response.errorBody() != null) {
                errorBodyString = response.errorBody().string();
            }
            if (StringUtils.isEmpty(errorBodyString)) {
                super.onResponse(Response.success(new MPGMobileKeyReportingResponse()));
            }
            else {
                super.onResponse(Response.error(response.code() < HttpResponseStatus.ERROR_BAD_REQUEST ? HttpResponseStatus.ERROR_INTERNAL_SERVER_ERROR : response.code(), ResponseBody.create(null, errorBodyString)));
            }
        }
        catch (Exception e) {
            super.onFailure(new MPGMobileKeyReportingResponse());
        }

    }

    @Override
    public void onFailure(Call<Void> call, Throwable t) {
        super.onFailure(new MPGMobileKeyReportingResponse());
    }
}