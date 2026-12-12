package com.marriott.mrt.core.network.services.devices.common.models;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

/**
 * Created by jgarduno on 11/9/17.
 *
 * @deprecated - Use MobileKeyDeviceRegistrationTokenBuilder to fetch device registration token with DTT
 */
@Deprecated
public class Vendor extends GsonObject implements Parcelable {

    @SerializedName("name")
    private String name;

    @SerializedName("registrationCode")
    private String registrationCode;

    @SerializedName("codeIssueDate")
    private String codeIssueDate;

    private Vendor(Parcel in) {
        name = in.readString();
        registrationCode = in.readString();
        codeIssueDate = in.readString();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(name);
        dest.writeString(registrationCode);
        dest.writeString(codeIssueDate);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<Vendor> CREATOR = new Creator<Vendor>() {
        @Override
        public Vendor createFromParcel(Parcel in) {
            return new Vendor(in);
        }

        @Override
        public Vendor[] newArray(int size) {
            return new Vendor[size];
        }
    };

    public String getName() {
        return name;
    }

    public String getRegistrationCode() {
        return registrationCode;
    }

    public String getCodeIssueDate() {
        return codeIssueDate;
    }
}
