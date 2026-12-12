package com.marriott.mrt.features.book_stay.reservation.edit_guest_information.model;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;

/**
 * Created by jmcbride on 2/7/17.
 */

public class BaseType  implements Parcelable {

    @SerializedName("code")
    private String code;

    public BaseType(String code){
        this.code = code;
    }

    protected BaseType(Parcel in) {
        code = in.readString();
    }

    public static final Creator<BaseType> CREATOR = new Creator<BaseType>() {
        @Override
        public BaseType createFromParcel(Parcel in) {
            return new BaseType(in);
        }

        @Override
        public BaseType[] newArray(int size) {
            return new BaseType[size];
        }
    };

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(code);
    }
}
