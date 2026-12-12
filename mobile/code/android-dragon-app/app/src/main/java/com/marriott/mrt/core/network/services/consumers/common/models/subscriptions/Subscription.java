package com.marriott.mrt.core.network.services.consumers.common.models.subscriptions;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.common.models.Type;
import com.marriott.mrt.core.util.StringConstants;

/**
 * Created by jmcbride on 7/27/16.
 */
public class Subscription extends GsonObject implements Parcelable {

    @SerializedName("type")
    private Type type;

    @SerializedName("method")
    private Type method;

    @SerializedName("brand")
    private Type brand;

    @SerializedName("subscribed")
    private Boolean subscribed;

    @SerializedName("deviceId")
    private String deviceId = StringConstants.EMPTY_STRING;

    @SerializedName("guestServiceDeviceId")
    private String guestServiceDeviceId = StringConstants.EMPTY_STRING;

    @SerializedName("deviceInfo")
    private String deviceInfo = StringConstants.EMPTY_STRING;

    protected Subscription(Parcel in) {
        this.type = in.readParcelable(Type.class.getClassLoader());
        this.method = in.readParcelable(Type.class.getClassLoader());
        this.brand = in.readParcelable(Type.class.getClassLoader());
        this.subscribed = (Boolean) in.readValue(Boolean.class.getClassLoader());
        this.deviceId = in.readString();
        this.guestServiceDeviceId = in.readString();
        this.deviceInfo = in.readString();
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeParcelable(type, flags);
        dest.writeParcelable(method, flags);
        dest.writeParcelable(brand, flags);
        dest.writeValue(subscribed);
        dest.writeString(deviceId);
        dest.writeString(guestServiceDeviceId);
        dest.writeString(deviceInfo);
    }

    public static final Creator<Subscription> CREATOR = new Creator<Subscription>() {
        @Override
        public Subscription createFromParcel(Parcel in) {
            return new Subscription(in);
        }

        @Override
        public Subscription[] newArray(int size) {
            return new Subscription[size];
        }
    };

    public Type getType() {
        return type;
    }

    public Type getMethod() {
        return method;
    }

    public Type getBrand() {
        return brand;
    }

    public Boolean getSubscribed() {
        return subscribed;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public String getGuestServiceDeviceId() {
        return guestServiceDeviceId;
    }

    public String getDeviceInfo() {
        return deviceInfo;
    }
}
