package com.marriott.mrt.core.network.services.activate_account.online_account.model;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;

public class EnrollmentType implements Parcelable{

    @SerializedName("code")
    private String code;

    /**
     * No args constructor for use in serialization
     */
    public EnrollmentType() {
    }

    protected EnrollmentType(Parcel in) {
        code = in.readString();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(code);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<EnrollmentType> CREATOR = new Creator<EnrollmentType>() {
        @Override
        public EnrollmentType createFromParcel(Parcel in) {
            return new EnrollmentType(in);
        }

        @Override
        public EnrollmentType[] newArray(int size) {
            return new EnrollmentType[size];
        }
    };

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

}