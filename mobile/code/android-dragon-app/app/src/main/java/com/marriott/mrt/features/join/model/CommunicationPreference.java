package com.marriott.mrt.features.join.model;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;

/**
 * Created by jmcbride on 2/7/17.
 */

public class CommunicationPreference implements Parcelable{

    @SerializedName("type")
    private Type type;

    @SerializedName("optIn")
    private boolean optIn;

    public CommunicationPreference(Type type, boolean optIn) {
        this.type = type;
        this.optIn = optIn;
    }

    protected CommunicationPreference(Parcel in) {
        type = in.readParcelable(Type.class.getClassLoader());
        optIn = in.readByte() != 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeParcelable(type, flags);
        dest.writeByte((byte) (optIn ? 1 : 0));
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<CommunicationPreference> CREATOR = new Creator<CommunicationPreference>() {
        @Override
        public CommunicationPreference createFromParcel(Parcel in) {
            return new CommunicationPreference(in);
        }

        @Override
        public CommunicationPreference[] newArray(int size) {
            return new CommunicationPreference[size];
        }
    };

    public Type getType() {
        return type;
    }

    public void setType(Type type) {
        this.type = type;
    }

    public boolean isOptIn() {
        return optIn;
    }

    public void setOptIn(boolean optIn) {
        this.optIn = optIn;
    }
}
