package com.marriott.mrt.features.join.model;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;

/**
 * Created by jmcbride on 2/7/17.
 */

public class Type implements Parcelable {
    @SerializedName("account")
    private String mAccount;

    @SerializedName("code")
    private String mCode;

    @SerializedName("preferred")
    private Boolean mPreferred;

    @SerializedName("description")
    private String mDescription;

    public Type(String code) {
        mCode = code;
    }

    public Type(String code, String description) {
        mCode = code;
        mDescription = description;
    }

    public Type(String code, Boolean preferred) {
        mCode = code;
        mPreferred = preferred;
    }

    protected Type(Parcel in) {
        mCode = in.readString();
    }

    public static final Creator<Type> CREATOR = new Creator<Type>() {
        @Override
        public Type createFromParcel(Parcel in) {
            return new Type(in);
        }

        @Override
        public Type[] newArray(int size) {
            return new Type[size];
        }
    };

    public String getAccount() {
        return mAccount;
    }

    public void setAccount(String account) {
        mAccount = account;
    }

    public String getCode() {
        return mCode;
    }

    public void setCode(String code) {
        mCode = code;
    }

    public Boolean getPreferred() {
        return mPreferred;
    }

    public void setPreferred(Boolean preferred) {
        mPreferred = preferred;
    }

    public String getDescription() {
        return mDescription;
    }

    public void setDescription(String description) {
        mDescription = description;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(mCode);
    }
}
