package com.marriott.mrt.core.network.services.consumers.common.models.communications;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.common.models.Type;

/**
 * Created by Jeremy on 6/14/18.
 */

public class CommunicationOption extends GsonObject implements Parcelable {

    @SerializedName("type")
    private Type type;

    @SerializedName("method")
    private Type method;

    @SerializedName("subscribed")
    private boolean subscribed;

    public CommunicationOption() {
    }

    protected CommunicationOption(Parcel in) {
        this.type = in.readParcelable(Type.class.getClassLoader());
        this.method = in.readParcelable(Type.class.getClassLoader());
        this.subscribed = (in.readInt() == 1);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeParcelable(type, flags);
        dest.writeParcelable(method, flags);
        dest.writeInt(subscribed ? 1 : 0);
    }

    public static final Creator<CommunicationOption> CREATOR = new Creator<CommunicationOption>() {
        @Override
        public CommunicationOption createFromParcel(Parcel in) {
            return new CommunicationOption(in);
        }

        @Override
        public CommunicationOption[] newArray(int size) {
            return new CommunicationOption[size];
        }
    };

    public Type getType() {
        return type;
    }

    public Type getMethod() {
        return method;
    }

    public Boolean getSubscribed() {
        return subscribed;
    }

    public void setType(Type type) {
        this.type = type;
    }

    public void setMethod(Type method) {
        this.method = method;
    }

    public void setSubscribed(Boolean subscribed) {
        this.subscribed = subscribed;
    }
}
