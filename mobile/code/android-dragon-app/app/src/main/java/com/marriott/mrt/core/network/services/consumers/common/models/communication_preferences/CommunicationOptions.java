package com.marriott.mrt.core.network.services.consumers.common.models.communication_preferences;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.common.models.Type;

/**
 * Created by bkott174 on 5/24/2018.
 */

public class CommunicationOptions extends GsonObject implements Parcelable {

    public static final String COMMUNICATION_PREFERENCE_PUSH_CODE = "PUSH";
    public static final String COMMUNICATION_PREFERENCE_SURVEY_CODE = "SRVY";

    @SerializedName("type")
    private Type mType;

    @SerializedName("method")
    private Type mMethod;

    @SerializedName("subscribed")
    private boolean mSubscribed;

    public CommunicationOptions() {

    }

    public CommunicationOptions(Type type, Type method, boolean isSubscribed) {
        mType = type;
        mMethod = method;
        mSubscribed = isSubscribed;
    }

    protected CommunicationOptions(Parcel in) {
        mType = in.readParcelable(Type.class.getClassLoader());
        mMethod = in.readParcelable(Type.class.getClassLoader());
        mSubscribed = (in.readInt() == 1);
    }

    public static final Creator<CommunicationOptions> CREATOR = new Creator<CommunicationOptions>() {
        @Override
        public CommunicationOptions createFromParcel(Parcel in) {
            return new CommunicationOptions(in);
        }

        @Override
        public CommunicationOptions[] newArray(int size) {
            return new CommunicationOptions[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeParcelable(mType, flags);
        dest.writeParcelable(mMethod, flags);
        dest.writeInt(mSubscribed ? 1 : 0);
    }

    public Type getType() {
        return mType;
    }

    public void setType(Type type) {
        mType = type;
    }

    public Type getMethod() {
        return mMethod;
    }

    public void setMethod(Type method) {
        mMethod = method;
    }

    public boolean isSubscribed() {
        return mSubscribed;
    }

    public void setSubscribed(boolean subscribed) {
        mSubscribed = subscribed;
    }
}
