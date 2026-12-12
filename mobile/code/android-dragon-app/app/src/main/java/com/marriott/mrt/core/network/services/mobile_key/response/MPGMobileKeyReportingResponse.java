package com.marriott.mrt.core.network.services.mobile_key.response;

import android.os.Parcel;
import android.os.Parcelable;

import com.marriott.mrt.core.network.response.NetworkResponse;

/**
 * @deprecated
 * Use ReportMobileKeyDownloadBuilder to report digital key download with DTT
 * Use ReportMobileKeyUsedBuilder to report digital key used with DTT
 */
@Deprecated
public class MPGMobileKeyReportingResponse extends NetworkResponse implements Parcelable {

    public MPGMobileKeyReportingResponse() {
    }

    private MPGMobileKeyReportingResponse(Parcel in) {
        super(in);
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
    }

    public static final Creator<MPGMobileKeyReportingResponse> CREATOR =
            new Creator<MPGMobileKeyReportingResponse>() {
                @Override
                public MPGMobileKeyReportingResponse createFromParcel(Parcel in) {
                    return new MPGMobileKeyReportingResponse(in);
                }

                @Override
                public MPGMobileKeyReportingResponse[] newArray(int size) {
                    return new MPGMobileKeyReportingResponse[size];
                }
            };
}