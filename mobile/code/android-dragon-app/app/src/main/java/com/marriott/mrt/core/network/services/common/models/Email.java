package com.marriott.mrt.core.network.services.common.models;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

/**
 * Created by abarb345 on 7/26/16.
 */
public class Email extends GsonObject implements Parcelable {

    @SerializedName("address")
    private String address;

    @SerializedName("primary")
    private Boolean primary;

    @SerializedName("valid")
    private Boolean valid;

    public Email(String address) {
        this.address = address;
    }

    protected Email(Parcel in) {
        this.address = in.readString();
        this.primary = (Boolean) in.readValue(Boolean.class.getClassLoader());
        this.valid = (Boolean) in.readValue(Boolean.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(address);
        dest.writeValue(primary);
        dest.writeValue(valid);
    }

    public static final Creator<Email> CREATOR = new Creator<Email>() {
        @Override
        public Email createFromParcel(Parcel in) {
            return new Email(in);
        }

        @Override
        public Email[] newArray(int size) {
            return new Email[size];
        }
    };

    public void setAddress(String address) {
        this.address = address;
    }

    public String getAddress() {
        return address;
    }

    public Boolean getPrimary() {
        return primary;
    }

    public Boolean getValid() {
        return valid;
    }

}
