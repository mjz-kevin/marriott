package com.marriott.mrt.core.network.services.devices.response;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.response.NetworkResponse;
import com.marriott.mrt.core.network.services.devices.common.models.Vendor;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by jgarduno on 11/7/17.
 *
 * @deprecated - Use MobileKeyDeviceRegistrationTokenBuilder to fetch device registration token with DTT
 */

@Deprecated
public class MPGRegistrationResponse extends NetworkResponse implements Parcelable {

    @SerializedName("deviceId")
    private String deviceId;

    @SerializedName("count")
    private int count;

    @SerializedName("vendors")
    private List<Vendor> vendors;

    public MPGRegistrationResponse() {
    }

    private MPGRegistrationResponse(Parcel in) {
        super(in);
        vendors = new ArrayList<>();
        this.deviceId = in.readString();
        this.count = in.readInt();
        in.readList(vendors, Vendor.class.getClassLoader());
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        dest.writeString(deviceId);
        dest.writeInt(count);
        dest.writeList(vendors);
    }

    @Override
    public int describeContents() {
        super.describeContents();
        return 0;
    }

    public static final Creator<MPGRegistrationResponse> CREATOR =
            new Creator<MPGRegistrationResponse>() {
                @Override
                public MPGRegistrationResponse createFromParcel(Parcel in) {
                    return new MPGRegistrationResponse(in);
                }

                @Override
                public MPGRegistrationResponse[] newArray(int size) {
                    return new MPGRegistrationResponse[size];
                }
            };

    public String getDeviceId() {
        return deviceId;
    }

    public int getCount() {
        return count;
    }

    public List<Vendor> getVendors() {
        return vendors;
    }
}